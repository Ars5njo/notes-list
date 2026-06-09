package com.example.noteslist.presentation.ui.mapper

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem
import java.time.format.DateTimeFormatter

class NotesListAssembler(
    private val noteUiMapper: NoteUiMapper
) {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun assemble(
        notes: List<Note>,
        stackSettings: StackSettings
    ): List<NotesListItem> {
        val sortedNotes = notes.sortedByDescending { it.createdAt }

        val notesByDate = sortedNotes
            .groupBy { it.createdAt.toLocalDate() }
            .toSortedMap(compareByDescending { it })

        return buildList {
            notesByDate.forEach { (date, notesForDate) ->
                add(
                    NotesListItem.DateSeparatorItem(
                        title = date.format(dateFormatter)
                    )
                )

                val importantNotes = notesForDate
                    .filter { it.isImportant }
                    .map { note ->
                        NotesListItem.ImportantNoteItem(
                            note = noteUiMapper.mapToUi(note)
                        )
                    }

                addAll(importantNotes)

                val regularNotes = notesForDate
                    .filterNot { it.isImportant }
                    .map { note ->
                        noteUiMapper.mapToUi(note)
                    }

                if (regularNotes.isNotEmpty()) {
                    add(
                        NotesListItem.NoteStackItem(
                            notes = regularNotes,
                            stackSpacingDp = stackSettings.stackSpacingDp,
                            stackMaxVisible = stackSettings.stackMaxVisible
                        )
                    )
                }
            }
        }
    }
}
