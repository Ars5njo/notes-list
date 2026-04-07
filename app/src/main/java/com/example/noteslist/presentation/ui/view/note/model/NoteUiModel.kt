package com.example.noteslist.presentation.ui.view.note.model

import java.time.LocalDateTime

data class NoteUiModel(
    val id: Long,
    val title: String,
    val body: String,
    val time: String,
    val createdAt: LocalDateTime,
    val isRead: Boolean,
    val isImportant: Boolean
)
