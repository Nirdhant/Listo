package com.example.listo.domain.repository

import com.example.listo.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    suspend fun saveNote(note: Note)
    suspend fun getSemanticResults(query: String): List<Note>
    suspend fun getAllNotes(): List<Note>
    suspend fun getNoteById(id: Long): Note?
    suspend fun chatWithAgent(userInput: String): Flow<String>
}
