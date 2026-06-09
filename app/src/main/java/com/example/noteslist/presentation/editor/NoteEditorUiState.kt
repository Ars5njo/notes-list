package com.example.noteslist.presentation.editor

import java.time.LocalDateTime

data class NoteEditorUiState(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val createdAt: LocalDateTime? = null,
    val mode: NoteEditorMode = NoteEditorMode.CREATE,
    val titleError: Boolean = false,
    val titleLengthError: Boolean = false,
    val isSaving: Boolean = false
)
