package com.example.noteslist.presentation.navigation

import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel

class NoteNavArgMapper {

    fun mapToNavArg(note: NoteUiModel): NoteNavArg =
        NoteNavArg(
            id = note.id,
            title = note.title,
            text = note.body,
            createdAt = note.createdAt.toString(),
            isRead = note.isRead,
            isImportant = note.isImportant
        )
}
