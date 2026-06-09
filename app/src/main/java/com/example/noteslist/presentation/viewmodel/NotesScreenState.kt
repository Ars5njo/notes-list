package com.example.noteslist.presentation.viewmodel

import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.presentation.editor.NoteEditorMode
import com.example.noteslist.presentation.editor.NoteEditorUiState
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem
import java.time.LocalDateTime

data class NotesScreenState(
    val items: List<NotesListItem> = emptyList(),
    val searchQuery: String = "",
    val isInitialLoading: Boolean = false,
    val stackSettings: StackSettings = StackSettings(),
    val isFabVisible: Boolean = true,
    val editorPaneState: EditorPaneState = EditorPaneState.Closed,
    val showExitDialog: Boolean = false,
    val showDiscardChangesDialog: Boolean = false
)

sealed interface EditorPaneState {
    data object Closed : EditorPaneState

    data class Create(
        val uiState: NoteEditorUiState = NoteEditorUiState(),
        val initialState: NoteEditorSnapshot = NoteEditorSnapshot()
    ) : EditorPaneState

    data class Edit(
        val noteId: Long,
        val uiState: NoteEditorUiState,
        val initialState: NoteEditorSnapshot
    ) : EditorPaneState
}

data class NoteEditorSnapshot(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val createdAt: LocalDateTime? = null,
    val mode: NoteEditorMode = NoteEditorMode.CREATE
)
