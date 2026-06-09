package com.example.noteslist.data.repository

import com.example.noteslist.data.local.DemoNotesFactory
import com.example.noteslist.data.local.NotesLocalStorage
import com.example.noteslist.di.AppDispatchers
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NotesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val EMPTY_NOTE_ID = 0L

class PersistentNotesRepository(
    private val localStorage: NotesLocalStorage,
    private val demoNotesFactory: DemoNotesFactory,
    private val appScope: CoroutineScope,
    private val dispatchers: AppDispatchers
) : NotesRepository {

    private val notes = MutableStateFlow<List<Note>>(emptyList())
    private val mutableIsInitialLoading = MutableStateFlow(localStorage.shouldSeedDemoNotes())
    private val mutationMutex = Mutex()
    private val persistMutex = Mutex()
    private val initialLoadJob: Job

    override val isInitialLoading: StateFlow<Boolean> = mutableIsInitialLoading.asStateFlow()
    override val shouldShowInitialShimmer: Boolean = localStorage.shouldSeedDemoNotes()

    init {
        initialLoadJob = appScope.launch(dispatchers.io) {
            loadInitialNotes()
        }
    }

    override fun observeNotes(): Flow<List<Note>> =
        notes.asStateFlow()

    override suspend fun create(note: Note): Note {
        initialLoadJob.join()

        return mutationMutex.withLock {
            val newNote = note.copy(
                id = note.id.takeIf { it != EMPTY_NOTE_ID } ?: generateNextId(notes.value)
            )
            val updatedNotes = (notes.value + newNote).sortedByDescending { it.createdAt }
            notes.value = updatedNotes
            schedulePersist()
            newNote
        }
    }

    override suspend fun update(note: Note) {
        initialLoadJob.join()

        mutationMutex.withLock {
            val updatedNotes = notes.value
                .map { currentNote ->
                    if (currentNote.id == note.id) note else currentNote
                }
                .sortedByDescending { it.createdAt }

            notes.value = updatedNotes
            schedulePersist()
        }
    }

    private suspend fun loadInitialNotes() {
        val shouldSeedDemoNotes = localStorage.shouldSeedDemoNotes()
        val storedNotes = withContext(dispatchers.io) {
            localStorage.readNotes()
        }

        val initialNotes = if (shouldSeedDemoNotes && storedNotes.isEmpty()) {
            demoNotesFactory.createDemoNotes()
        } else {
            storedNotes
        }.sortedByDescending { it.createdAt }

        notes.value = initialNotes

        if (shouldSeedDemoNotes) {
            localStorage.saveNotes(initialNotes)
        }

        mutableIsInitialLoading.value = false
    }

    private fun schedulePersist() {
        appScope.launch(dispatchers.io) {
            persistMutex.withLock {
                localStorage.saveNotes(notes.value)
            }
        }
    }

    private fun generateNextId(notes: List<Note>): Long =
        (notes.maxOfOrNull { it.id } ?: 0L) + 1L
}
