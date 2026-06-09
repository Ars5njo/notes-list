package com.example.noteslist.domain.repository

import com.example.noteslist.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface NotesRepository {
    val isInitialLoading: StateFlow<Boolean>
    val shouldShowInitialShimmer: Boolean

    fun observeNotes(): Flow<List<Note>>
    suspend fun create(note: Note): Note
    suspend fun update(note: Note)
}
