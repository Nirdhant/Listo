package com.example.listo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.listo.domain.model.Note
import com.example.listo.domain.usecases.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NoteViewModel(
    private val getNotesUseCase: GetNotesUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val executeAgentCommandUseCase: ExecuteAgentCommandUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase
) : ViewModel() {

    // UI-State backing fields
    private val _notesState = MutableStateFlow<List<Note>>(emptyList())
    val notesState: StateFlow<List<Note>> = _notesState.asStateFlow()

    private val _agentState = MutableStateFlow("")
    val agentState: StateFlow<String> = _agentState.asStateFlow()

    private val _isAgentVisible = MutableStateFlow(false)
    val isAgentVisible: StateFlow<Boolean> = _isAgentVisible.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadAllNotes()
    }

    private fun loadAllNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            _notesState.value = getNotesUseCase()
            _isLoading.value = false
        }
    }

    // High-performance search: if query empty, restore full list; otherwise query vector engine
    fun searchNotesFast(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            if (query.isBlank()) {
                _notesState.value = getNotesUseCase()
            } else {
                _notesState.value = searchNotesUseCase(query)
            }
            _isLoading.value = false
        }
    }

    // Dispatches query to Gemini and updates list once agent responds
    fun executeAgentCommand(command: String) {
        if (command.isBlank()) return

        viewModelScope.launch {
            _isAgentVisible.value = true
            _agentState.value = "Thinking..."
            try {
                executeAgentCommandUseCase(command).collect { response ->
                    _agentState.value = response
                    // Refresh notes locally in case the agent saved/modified data
                    _notesState.value = getNotesUseCase()
                }
            } catch (e: Exception) {
                _agentState.value = "Error: ${e.message}"
            }
        }
    }

    fun toggleAgentSheet(visible: Boolean) {
        _isAgentVisible.value = visible
        if (!visible) {
            _agentState.value = ""
        }
    }

    fun saveNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                saveNoteUseCase(note)
                loadAllNotes()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun getNoteById(id: Long): Note? {
        return getNoteByIdUseCase(id)
    }
}
