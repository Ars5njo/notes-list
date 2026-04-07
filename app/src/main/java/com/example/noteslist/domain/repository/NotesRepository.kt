package com.example.noteslist.domain.repository

import com.example.noteslist.domain.model.Note

interface NotesRepository {
    fun getNotes(): List<Note>
    fun create(note: Note): Note
    fun update(note: Note)
}
