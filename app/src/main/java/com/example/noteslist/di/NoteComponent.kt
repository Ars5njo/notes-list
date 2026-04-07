package com.example.noteslist.di

import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.data.repository.TempNotesRepository
import com.example.noteslist.domain.repository.NotesRepository
import com.example.noteslist.domain.usecase.CreateNoteUseCase
import com.example.noteslist.domain.usecase.GetNotesUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.editor.NoteEditorViewModelFactory
import com.example.noteslist.presentation.navigation.NoteNavArg
import com.example.noteslist.presentation.navigation.NoteNavArgMapper
import com.example.noteslist.presentation.ui.mapper.NoteUiMapper
import com.example.noteslist.presentation.ui.mapper.NotesListAssembler
import com.example.noteslist.presentation.viewmodel.NotesViewModelFactory

interface NoteComponent {

    val notesViewModelFactory: ViewModelProvider.Factory
    val noteNavArgMapper: NoteNavArgMapper

    fun noteEditorViewModelFactory(noteNavArg: NoteNavArg?): ViewModelProvider.Factory

    companion object {
        fun provide(): NoteComponent = Holder.instance
    }
}

private object Holder {
    val instance: NoteComponent = createNoteComponent()
}

private fun createNoteComponent(): NoteComponent {
    val repository: NotesRepository = TempNotesRepository()
    val noteUiMapper = NoteUiMapper()
    val noteNavArgMapper = NoteNavArgMapper()
    val notesListAssembler = NotesListAssembler(noteUiMapper)
    val getNotesUseCase = GetNotesUseCase(repository)
    val createNoteUseCase = CreateNoteUseCase(repository)
    val updateNoteUseCase = UpdateNoteUseCase(repository)

    return object : NoteComponent {
        override val notesViewModelFactory: ViewModelProvider.Factory =
            NotesViewModelFactory(
                getNotesUseCase = getNotesUseCase,
                createNoteUseCase = createNoteUseCase,
                updateNoteUseCase = updateNoteUseCase,
                notesListAssembler = notesListAssembler
            )

        override val noteNavArgMapper: NoteNavArgMapper = noteNavArgMapper

        override fun noteEditorViewModelFactory(noteNavArg: NoteNavArg?): ViewModelProvider.Factory =
            NoteEditorViewModelFactory(
                createNoteUseCase = createNoteUseCase,
                updateNoteUseCase = updateNoteUseCase,
                initialNote = noteNavArg
            )
    }
}
