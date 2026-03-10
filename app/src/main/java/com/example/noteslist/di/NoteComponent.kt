package com.example.noteslist.di

import com.example.noteslist.data.repository.TempNotesRepository
import com.example.noteslist.ui.mapper.NoteUiMapper

interface NoteComponent {

    val repository: TempNotesRepository
    val mapper: NoteUiMapper

    companion object {
        fun provide(): NoteComponent = object : NoteComponent {
            override val repository: TempNotesRepository = TempNotesRepository()
            override val mapper: NoteUiMapper = NoteUiMapper()
        }
    }
}