package com.example.noteslist.data.repository

import com.example.noteslist.domain.model.Note

interface NotesRepository {
    fun getNotes(): List<Note>
    fun update(note: Note)
}