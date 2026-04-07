package com.example.noteslist.presentation.ui.mapper

import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import java.time.format.DateTimeFormatter

private const val DATE_FORMAT_DD_MM_YY_TIME = "dd.MM.yy HH:mm"

class NoteUiMapper(
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT_DD_MM_YY_TIME)
) {

    fun mapToUi(note: Note): NoteUiModel =
        NoteUiModel(
            id = note.id,
            title = note.title,
            body = note.text,
            time = note.createdAt.format(timeFormatter),
            createdAt = note.createdAt,
            isRead = note.isRead,
            isImportant = note.isImportant
        )

    fun mapToDomain(note: NoteUiModel): Note =
        Note(
            id = note.id,
            title = note.title,
            text = note.body,
            createdAt = note.createdAt,
            isRead = note.isRead,
            isImportant = note.isImportant
        )
}
