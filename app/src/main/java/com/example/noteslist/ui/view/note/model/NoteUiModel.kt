package com.example.noteslist.ui.view.note.model

import java.time.LocalDateTime
data class NoteUiModel(
    val title: String,
    val body: String,
    val time: String,
    val createdAt: LocalDateTime,
    val isRead: Boolean,
    val isImportant: Boolean
)