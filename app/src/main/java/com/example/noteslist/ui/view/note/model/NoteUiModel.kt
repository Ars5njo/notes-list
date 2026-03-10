package com.example.noteslist.ui.view.note.model

data class NoteUiModel(
    val title: String,
    val body: String,
    val time: String,
    val isRead: Boolean,
    val isImportant: Boolean
)