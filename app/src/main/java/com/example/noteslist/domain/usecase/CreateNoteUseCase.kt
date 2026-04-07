package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NotesRepository

class CreateNoteUseCase(
    private val repository: NotesRepository
) {

    operator fun invoke(note: Note): Note = repository.create(note)
}
