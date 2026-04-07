package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NotesRepository

class GetNotesUseCase(
    private val repository: NotesRepository
) {

    operator fun invoke(): List<Note> = repository.getNotes()
}
