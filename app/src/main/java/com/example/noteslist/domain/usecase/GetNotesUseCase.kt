package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class GetNotesUseCase(
    private val repository: NotesRepository
) {

    val isInitialLoading: StateFlow<Boolean>
        get() = repository.isInitialLoading

    val shouldShowInitialShimmer: Boolean
        get() = repository.shouldShowInitialShimmer

    operator fun invoke(): Flow<List<Note>> = repository.observeNotes()
}
