package com.example.listo.data.repository

import com.example.listo.data.local.NoteDao
import com.example.listo.data.local.NoteEntity
import com.example.listo.data.remote.GeminiTextEmbedder
import com.example.listo.domain.cosineSimilarity
import com.example.listo.domain.model.Note
import com.example.listo.domain.repository.NoteRepository
import com.example.listo.utils.AndroidSystemDataSource
import com.example.listo.utils.K
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.FunctionResponsePart
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.nio.ByteBuffer

private val systemInstruction = """
    You are an Expert Information Assistant ('Nexus AI') managing a user's context-aware 'Second Brain'. 
    You have three tools:
    1. 'addOrUpdateNote': Use this when the user asks you to remember, save, or note down something.
    2. 'searchNotes': Use this when the user asks a question about their notes or past events. Must search BEFORE answering personal queries.
    3. 'createSystemEvent': Use this to set an alarm or create a calendar event.
    
    FORMAT YOUR RESPONSE AS FOLLOWS:
    THOUGHT PROCESS: (Briefly identify your reasoning, tool strategy, and what info you found)
    ANSWER: (Your comprehensive, accurate, and concise final response to the user or confirmation of action)
""".trimIndent()

class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val systemActionDataSource: AndroidSystemDataSource,
    private val generativeModel: GenerativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = K.apiKey,
        systemInstruction = content {
            text(systemInstruction)
        },
        tools = listOf(AgentTools.toolSet)
    ),
    private val embedder: GeminiTextEmbedder
) : NoteRepository {

    override suspend fun saveNote(note: Note) {
        // Compute text embedding before saving to Room
        val vector = embedder.embedText(note.title + "\n" + note.content)
        val noteEntity = NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            color = note.color,
            tags = note.tags,
            imagePath = note.imagePath,
            timestamp = note.timestamp,
            embedding = vector.toByteArray()
        )
        withContext(Dispatchers.IO) {
            noteDao.insertNote(noteEntity)
        }
    }

    private fun List<Float>.toByteArray(): ByteArray {
        val buffer = ByteBuffer.allocate(this.size * 4)
        for (f in this) buffer.putFloat(f)
        return buffer.array()
    }

    private fun ByteArray.toFloatList(): List<Float> {
        val buffer = ByteBuffer.wrap(this)
        val list = ArrayList<Float>(this.size / 4)
        while (buffer.hasRemaining()) list.add(buffer.float)
        return list
    }

    private var vectorCache: Map<Long, List<Float>>? = null

    // Hybrid search: combines SQLite lexical LIKE filtering and vector similarity scoring
    override suspend fun getSemanticResults(query: String): List<Note> = withContext(Dispatchers.Default) {
        if (query.isBlank()) return@withContext emptyList()

        val tagRegex = Regex("#(\\w+)")
        val exactTags = tagRegex.findAll(query).map { it.groupValues[1] }.toList()
        val cleanQuery = query.replace(tagRegex, "").trim()

        if (cleanQuery.isBlank() && exactTags.isEmpty()) return@withContext emptyList()

        val queryVector = try {
            if (cleanQuery.isNotBlank()) embedder.embedText(cleanQuery) else null
        } catch (e: Exception) {
            null
        }

        val allNotesRaw = withContext(Dispatchers.IO) { noteDao.getAllNotes() }
        val lexicalMatches = withContext(Dispatchers.IO) {
            if (cleanQuery.isNotBlank()) noteDao.searchLexicalNotes(cleanQuery).map { it.id }.toSet() else emptySet()
        }

        // Cache vectors to avoid repeated toFloatList() operations
        if (vectorCache == null || vectorCache!!.size != allNotesRaw.size) {
            vectorCache = allNotesRaw.associate { it.id to it.embedding.toFloatList() }
        }

        val candidates = if (exactTags.isNotEmpty()) {
            allNotesRaw.filter { note -> exactTags.any { tag -> note.tags.contains(tag) } }
        } else {
            allNotesRaw
        }

        candidates.map { note ->
            val cachedVector = vectorCache!![note.id] ?: note.embedding.toFloatList()
            var score = if (queryVector != null) queryVector.cosineSimilarity(cachedVector) else 0f

            // Reciprocal Rank Fusion / Boost: Add 0.25 if exact word search also hit
            if (lexicalMatches.contains(note.id)) {
                score += 0.25f
            }
            // Boost exact tag matching
            if (exactTags.isNotEmpty() && queryVector == null) {
                score += 1.0f
            }

            Pair(note, score)
        }
            .filter { it.second > 0.45f } // Matches must exceed similarity threshold
            .sortedByDescending { it.second }
            .take(5)
            .map { noteEntity ->
                Note(
                    id = noteEntity.first.id,
                    title = noteEntity.first.title,
                    content = noteEntity.first.content,
                    color = noteEntity.first.color,
                    tags = noteEntity.first.tags,
                    imagePath = noteEntity.first.imagePath,
                    timestamp = noteEntity.first.timestamp,
                    embedding = noteEntity.first.embedding
                )
            }
    }

    override suspend fun getAllNotes(): List<Note> = withContext(Dispatchers.IO) {
        noteDao.getAllNotes().map {
            Note(
                id = it.id,
                title = it.title,
                content = it.content,
                color = it.color,
                tags = it.tags,
                imagePath = it.imagePath,
                timestamp = it.timestamp,
                embedding = it.embedding
            )
        }
    }

    override suspend fun getNoteById(id: Long): Note? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)?.let {
            Note(
                id = it.id,
                title = it.title,
                content = it.content,
                color = it.color,
                tags = it.tags,
                imagePath = it.imagePath,
                timestamp = it.timestamp,
                embedding = it.embedding
            )
        }
    }

    // Agent chat execution loop
    override suspend fun chatWithAgent(userInput: String): Flow<String> = flow {
        val MAX_ITERATIONS = 3
        var iterationCount = 0
        try {
            val chat = generativeModel.startChat()
            var response = chat.sendMessage(userInput)
            var functionCall = response.functionCalls.firstOrNull()

            while (functionCall != null && iterationCount < MAX_ITERATIONS) {
                iterationCount++
                val functionName = functionCall.name
                val functionArgs = functionCall.args
                val resultJson = JSONObject()

                when (functionName) {
                    AgentTools.FUNCTION_ADD_OR_UPDATE_NOTE -> {
                        val title = functionArgs["title"] as? String ?: "Untitled"
                        val content = functionArgs["content"] as? String ?: ""
                        val color = (functionArgs["color"] as? Number)?.toInt() ?: 0xFFFFFFFF.toInt()
                        val tagsStr = functionArgs["tags"] as? String ?: ""
                        val tagsList = tagsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }

                        val newNote = Note(
                            title = title,
                            content = content,
                            color = color,
                            tags = tagsList,
                            timestamp = System.currentTimeMillis(),
                            embedding = ByteArray(0)
                        )
                        saveNote(newNote)
                        resultJson.put("result", "Note saved successfully.")
                    }

                    AgentTools.FUNCTION_SEARCH_NOTES -> {
                        val searchQuery = functionArgs["searchQuery"] as? String ?: ""
                        val results = getSemanticResults(searchQuery)
                        if (results.isEmpty()) {
                            resultJson.put("result", "No results found.")
                        } else {
                            val context = results.joinToString("\n- ") { "Title: ${it.title}, Content: ${it.content}" }
                            resultJson.put("result", context)
                        }
                    }

                    AgentTools.FUNCTION_CREATE_SYSTEM_EVENT -> {
                        val type = functionArgs["type"] as? String ?: ""
                        val title = functionArgs["title"] as? String ?: ""
                        val isoDateTime = functionArgs["isoDateTime"] as? String ?: ""
                        val eventStatus = systemActionDataSource.createSystemEvent(type, title, isoDateTime)
                        resultJson.put("status", eventStatus)
                    }
                }

                // Send function response back to Gemini model to decide the next step
                response = chat.sendMessage(
                    content { part(FunctionResponsePart(functionName, resultJson)) }
                )
                functionCall = response.functionCalls.firstOrNull()
            }
            emit(response.text ?: "I am not sure how to respond.")
        } catch (e: Exception) {
            e.printStackTrace()
            emit("Agent Error: ${e.message}")
        }
    }
}
