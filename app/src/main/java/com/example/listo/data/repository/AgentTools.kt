package com.example.listo.data.repository

import com.google.ai.client.generativeai.type.FunctionDeclaration
import com.google.ai.client.generativeai.type.Schema
import com.google.ai.client.generativeai.type.Tool

object AgentTools {
    const val FUNCTION_ADD_OR_UPDATE_NOTE = "addOrUpdateNote"
    const val FUNCTION_SEARCH_NOTES = "searchNotes"
    const val FUNCTION_CREATE_SYSTEM_EVENT = "createSystemEvent"

    // Tool: Allows Gemini to save notes to our local Room DB
    val addOrUpdateNote = FunctionDeclaration(
        name = FUNCTION_ADD_OR_UPDATE_NOTE,
        description = "Use this when the user asks you to remember, save, or note down something.",
        parameters = listOf(
            Schema.str("title", "A short title for the note."),
            Schema.str("content", "The exact text content to save."),
            Schema.int("color", "Hex color code integer for the note background."),
            Schema.str("tags", "A comma-separated list of relevant tags (e.g. 'work, urgent').")
        ),
        requiredParameters = listOf("title", "content", "color", "tags")
    )

    // Tool: Allows Gemini to read local notes for context
    val searchNotesFunction = FunctionDeclaration(
        name = FUNCTION_SEARCH_NOTES,
        description = "Searches the user's private notes database for context to answer their questions.",
        parameters = listOf(
            Schema.str("searchQuery", "The semantic search query to look up in the database.")
        ),
        requiredParameters = listOf("searchQuery")
    )

    // Tool: Allows Gemini to schedule alarms or calendar events on the phone
    val createEventFunction = FunctionDeclaration(
        name = FUNCTION_CREATE_SYSTEM_EVENT,
        description = "Creates a system event in the Calendar or sets an Alarm.",
        parameters = listOf(
            Schema.str("type", "Type of event: must be exactly 'CALENDAR' or 'ALARM'."),
            Schema.str("title", "The title or message for the event/alarm."),
            Schema.str("isoDateTime", "The time for the alarm (HH:mm) or date/time for calendar event in ISO format.")
        ),
        requiredParameters = listOf("type", "title", "isoDateTime")
    )

    val toolSet = Tool(
        functionDeclarations = listOf(addOrUpdateNote, searchNotesFunction, createEventFunction)
    )
}
