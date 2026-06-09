package com.example.noteslist.presentation.ui.view.list

import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel

class NotesAdapterFactory {

    fun create(
        onNoteClick: (NoteUiModel) -> Unit,
        onNoteChanged: (NoteUiModel) -> Unit
    ): NotesAdapter =
        NotesAdapter(
            delegates = listOf(
                ImportantNoteDelegate(onNoteClick),
                DateSeparatorDelegate(),
                NoteStackDelegate(
                    onNoteClick = onNoteClick,
                    onNoteChanged = onNoteChanged
                )
            )
        )
}
