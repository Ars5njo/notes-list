package com.example.noteslist.presentation.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.usecase.CreateNoteUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.navigation.NoteNavArg
import java.time.LocalDateTime

private const val EMPTY_NOTE_ID = 0L

class NoteEditorViewModel(
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    initialNote: NoteNavArg?
) : ViewModel() {

    var uiState by mutableStateOf(initialNote.toUiState())
        private set

    fun onTitleChanged(title: String) {
        uiState = uiState.copy(
            title = title,
            titleError = false
        )
    }

    fun onContentChanged(content: String) {
        uiState = uiState.copy(content = content)
    }

    fun onImportantChanged(isImportant: Boolean) {
        uiState = uiState.copy(isImportant = isImportant)
    }

    fun onReadChanged(isRead: Boolean) {
        uiState = uiState.copy(isRead = isRead)
    }

    fun saveNote(): Boolean {
        val trimmedTitle = uiState.title.trim()

        if (trimmedTitle.isBlank()) {
            uiState = uiState.copy(titleError = true)
            return false
        }

        when (uiState.mode) {
            NoteEditorMode.CREATE -> {
                createNoteUseCase(
                    Note(
                        id = EMPTY_NOTE_ID,
                        title = trimmedTitle,
                        text = uiState.content,
                        createdAt = LocalDateTime.now(),
                        isRead = false,
                        isImportant = uiState.isImportant
                    )
                )
            }

            NoteEditorMode.EDIT -> {
                updateNoteUseCase(
                    Note(
                        id = requireNotNull(uiState.noteId),
                        title = trimmedTitle,
                        text = uiState.content,
                        createdAt = requireNotNull(uiState.createdAt),
                        isRead = uiState.isRead,
                        isImportant = uiState.isImportant
                    )
                )
            }
        }

        uiState = uiState.copy(
            title = trimmedTitle,
            titleError = false
        )

        return true
    }

    private fun NoteNavArg?.toUiState(): NoteEditorUiState {
        if (this == null) {
            return NoteEditorUiState()
        }

        return NoteEditorUiState(
            noteId = id,
            title = title,
            content = text,
            isImportant = isImportant,
            isRead = isRead,
            createdAt = LocalDateTime.parse(createdAt),
            mode = NoteEditorMode.EDIT
        )
    }
}

class NoteEditorViewModelFactory(
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val initialNote: NoteNavArg?
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteEditorViewModel::class.java)) {
            return NoteEditorViewModel(
                createNoteUseCase = createNoteUseCase,
                updateNoteUseCase = updateNoteUseCase,
                initialNote = initialNote
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
