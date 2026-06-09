package com.example.noteslist.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.data.local.DemoNotesFactory
import com.example.noteslist.data.local.NotesLocalStorage
import com.example.noteslist.data.local.StackSettingsLocalStorage
import com.example.noteslist.data.repository.PersistentNotesRepository
import com.example.noteslist.data.repository.PersistentStackSettingsRepository
import com.example.noteslist.domain.repository.NotesRepository
import com.example.noteslist.domain.repository.StackSettingsRepository
import com.example.noteslist.domain.usecase.CreateNoteUseCase
import com.example.noteslist.domain.usecase.GetNotesUseCase
import com.example.noteslist.domain.usecase.ObserveStackSettingsUseCase
import com.example.noteslist.domain.usecase.SearchNotesUseCase
import com.example.noteslist.domain.usecase.UpdateStackSettingsUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.domain.validation.NoteTitleValidator
import com.example.noteslist.presentation.navigation.NoteNavArgMapper
import com.example.noteslist.presentation.ui.mapper.NoteUiMapper
import com.example.noteslist.presentation.ui.mapper.NotesListAssembler
import com.example.noteslist.presentation.ui.view.list.NotesAdapterFactory
import com.example.noteslist.presentation.viewmodel.NotesViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

interface AppComponent {
    fun activityComponent(): ActivityComponent
    fun notesListComponent(): NotesListComponent
    fun noteEditorComponent(): NoteEditorComponent
    fun stackSettingsComponent(): StackSettingsComponent
}

interface ActivityComponent {
    val notesViewModelFactory: ViewModelProvider.Factory
}

interface NotesListComponent {
    val notesViewModelFactory: ViewModelProvider.Factory
    val noteNavArgMapper: NoteNavArgMapper
    val notesAdapterFactory: NotesAdapterFactory
}

interface NoteEditorComponent {
    val notesViewModelFactory: ViewModelProvider.Factory
}

interface StackSettingsComponent {
    val notesViewModelFactory: ViewModelProvider.Factory
}

fun createAppComponent(context: Context): AppComponent {
    val appContext = context.applicationContext
    val dispatchers = AppDispatchers()
    val appScope = CoroutineScope(SupervisorJob() + dispatchers.main)

    val notesRepository: NotesRepository = PersistentNotesRepository(
        localStorage = NotesLocalStorage(appContext),
        demoNotesFactory = DemoNotesFactory(),
        appScope = appScope,
        dispatchers = dispatchers
    )
    val stackSettingsRepository: StackSettingsRepository = PersistentStackSettingsRepository(
        localStorage = StackSettingsLocalStorage(appContext),
        appScope = appScope,
        dispatchers = dispatchers
    )

    val noteUiMapper = NoteUiMapper()
    val noteNavArgMapper = NoteNavArgMapper()
    val notesListAssembler = NotesListAssembler(noteUiMapper)
    val getNotesUseCase = GetNotesUseCase(notesRepository)
    val createNoteUseCase = CreateNoteUseCase(notesRepository)
    val updateNoteUseCase = UpdateNoteUseCase(notesRepository)
    val searchNotesUseCase = SearchNotesUseCase()
    val observeStackSettingsUseCase = ObserveStackSettingsUseCase(stackSettingsRepository)
    val updateStackSettingsUseCase = UpdateStackSettingsUseCase(stackSettingsRepository)
    val noteTitleValidator = NoteTitleValidator()
    val notesAdapterFactory = NotesAdapterFactory()

    val notesViewModelFactory: ViewModelProvider.Factory = NotesViewModelFactory(
        getNotesUseCase = getNotesUseCase,
        createNoteUseCase = createNoteUseCase,
        updateNoteUseCase = updateNoteUseCase,
        searchNotesUseCase = searchNotesUseCase,
        observeStackSettingsUseCase = observeStackSettingsUseCase,
        updateStackSettingsUseCase = updateStackSettingsUseCase,
        notesListAssembler = notesListAssembler,
        noteTitleValidator = noteTitleValidator,
        dispatchers = dispatchers
    )

    return object : AppComponent {
        override fun activityComponent(): ActivityComponent =
            object : ActivityComponent {
                override val notesViewModelFactory: ViewModelProvider.Factory = notesViewModelFactory
            }

        override fun notesListComponent(): NotesListComponent =
            object : NotesListComponent {
                override val notesViewModelFactory: ViewModelProvider.Factory = notesViewModelFactory
                override val noteNavArgMapper: NoteNavArgMapper = noteNavArgMapper
                override val notesAdapterFactory: NotesAdapterFactory = notesAdapterFactory
            }

        override fun noteEditorComponent(): NoteEditorComponent =
            object : NoteEditorComponent {
                override val notesViewModelFactory: ViewModelProvider.Factory = notesViewModelFactory
            }

        override fun stackSettingsComponent(): StackSettingsComponent =
            object : StackSettingsComponent {
                override val notesViewModelFactory: ViewModelProvider.Factory = notesViewModelFactory
            }
    }
}
