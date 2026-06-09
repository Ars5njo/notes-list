package com.example.noteslist.presentation.ui.view.list.model

import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel

sealed interface NotesListItem {

    data class ImportantNoteItem(
        val note: NoteUiModel
    ) : NotesListItem

    data class DateSeparatorItem(
        val title: String
    ) : NotesListItem

    data class NoteStackItem(
        val notes: List<NoteUiModel>,
        val stackSpacingDp: Int,
        val stackMaxVisible: Int
    ) : NotesListItem
}
