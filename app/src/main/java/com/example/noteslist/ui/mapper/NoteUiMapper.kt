package com.example.noteslist.ui.mapper
import com.example.noteslist.domain.model.Note
import com.example.noteslist.ui.view.note.model.NoteUiModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val DATE_FORMAT_DD_MM_YY_TIME = "dd.MM.yy H:mm"

class NoteUiMapper(
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT_DD_MM_YY_TIME)
) {
    fun mapToUi(note: Note): NoteUiModel {
        return NoteUiModel(
            title = note.title,
            body = note.text,
            time = formatTime(note.createdAt),
            createdAt = note.createdAt,
            isRead = note.isRead,
            isImportant = note.isImportant
        )
    }
    private fun formatTime(dateTime: LocalDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm")
        return dateTime.format(formatter)
    }
}