package com.example.noteslist.presentation.navigation

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class NoteNavArg(
    val id: Long,
    val title: String,
    val text: String,
    val createdAt: String,
    val isRead: Boolean,
    val isImportant: Boolean
) : Parcelable
