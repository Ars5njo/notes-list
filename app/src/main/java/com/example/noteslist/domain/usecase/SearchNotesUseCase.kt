package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.Note

class SearchNotesUseCase {

    operator fun invoke(
        notes: List<Note>,
        query: String
    ): List<Note> {
        val preparedQuery = query.trim()

        if (preparedQuery.isBlank()) {
            return notes
        }

        return notes.filter { note ->
            note.title.contains(preparedQuery, ignoreCase = true)
        }
    }
}
