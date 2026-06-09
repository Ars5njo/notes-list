package com.example.noteslist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.di.AppDispatchers
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.domain.usecase.CreateNoteUseCase
import com.example.noteslist.domain.usecase.GetNotesUseCase
import com.example.noteslist.domain.usecase.ObserveStackSettingsUseCase
import com.example.noteslist.domain.usecase.SearchNotesUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.domain.usecase.UpdateStackSettingsUseCase
import com.example.noteslist.domain.validation.NoteTitleValidator
import com.example.noteslist.presentation.editor.NoteEditorMode
import com.example.noteslist.presentation.editor.NoteEditorUiState
import com.example.noteslist.presentation.navigation.NoteNavArg
import com.example.noteslist.presentation.ui.mapper.NotesListAssembler
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val EMPTY_NOTE_ID = 0L
private const val SEARCH_DEBOUNCE_MS = 350L
private const val MIN_SHIMMER_DURATION_MS = 500L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val getNotesUseCase: GetNotesUseCase,
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val updateStackSettingsUseCase: UpdateStackSettingsUseCase,
    private val notesListAssembler: NotesListAssembler,
    private val noteTitleValidator: NoteTitleValidator,
    private val dispatchers: AppDispatchers
) : ViewModel() {

    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(dispatchers.main + viewModelJob)

    private val mutableScreenState = MutableStateFlow(NotesScreenState())
    val screenState: StateFlow<NotesScreenState> = mutableScreenState.asStateFlow()

    private val searchQuery = MutableStateFlow("")
    private val titleValidationRequests = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val minInitialLoadingDone = MutableStateFlow(!getNotesUseCase.shouldShowInitialShimmer)

    private var pendingEditorAction: PendingEditorAction? = null

    init {
        observeNotesScreen()
        observeTitleValidation()
        startInitialShimmerTimer()
    }

    fun onCreateNoteClick() {
        requestEditorAction(PendingEditorAction.OpenCreate)
    }

    fun onNoteClick(note: NoteNavArg) {
        requestEditorAction(PendingEditorAction.OpenEdit(note))
    }

    fun onNoteChanged(note: NoteUiModel) {
        viewModelScope.launch {
            updateNoteUseCase(note.toDomain())
        }
    }

    fun onSearchQueryChanged(query: String) {
        if (searchQuery.value == query) {
            return
        }

        searchQuery.value = query
        mutableScreenState.update { currentState ->
            currentState.copy(searchQuery = query)
        }
    }

    fun onStackSpacingChanged(stackSpacingDp: Int) {
        viewModelScope.launch {
            updateStackSettingsUseCase.updateStackSpacing(stackSpacingDp)
        }
    }

    fun onStackMaxVisibleChanged(stackMaxVisible: Int) {
        viewModelScope.launch {
            updateStackSettingsUseCase.updateStackMaxVisible(stackMaxVisible)
        }
    }

    fun onTitleChanged(title: String) {
        updateEditorUiState { currentState ->
            currentState.copy(
                title = title,
                titleError = false
            )
        }
        titleValidationRequests.tryEmit(title)
    }

    fun onContentChanged(content: String) {
        updateEditorUiState { currentState ->
            currentState.copy(content = content)
        }
    }

    fun onImportantChanged(isImportant: Boolean) {
        updateEditorUiState { currentState ->
            currentState.copy(isImportant = isImportant)
        }
    }

    fun onReadChanged(isRead: Boolean) {
        updateEditorUiState { currentState ->
            currentState.copy(isRead = isRead)
        }
    }

    fun onSaveClick() {
        val currentEditorState = mutableScreenState.value.editorPaneState
        val uiState = currentEditorState.uiStateOrNull() ?: return
        val trimmedTitle = uiState.title.trim()

        when {
            trimmedTitle.isBlank() -> {
                updateEditorUiState { currentState ->
                    currentState.copy(titleError = true)
                }
                return
            }

            noteTitleValidator.isTooLong(uiState.title) -> {
                updateEditorUiState { currentState ->
                    currentState.copy(titleLengthError = true)
                }
                return
            }
        }

        updateEditorUiState { currentState ->
            currentState.copy(isSaving = true)
        }

        viewModelScope.launch {
            when (uiState.mode) {
                NoteEditorMode.CREATE -> {
                    createNoteUseCase(
                        Note(
                            id = EMPTY_NOTE_ID,
                            title = trimmedTitle,
                            text = uiState.content,
                            createdAt = LocalDateTime.now(),
                            isRead = false,
                            isImportant = uiState.isImportant
                        )
                    )
                }

                NoteEditorMode.EDIT -> {
                    updateNoteUseCase(
                        Note(
                            id = requireNotNull(uiState.noteId),
                            title = trimmedTitle,
                            text = uiState.content,
                            createdAt = requireNotNull(uiState.createdAt),
                            isRead = uiState.isRead,
                            isImportant = uiState.isImportant
                        )
                    )
                }
            }

            closeEditor()
        }
    }

    fun onEditorBackClick() {
        requestCloseEditor()
    }

    fun onBackPressed() {
        if (mutableScreenState.value.editorPaneState.isOpen()) {
            requestCloseEditor()
            return
        }

        mutableScreenState.update { currentState ->
            currentState.copy(showExitDialog = true)
        }
    }

    fun onExitDialogDismissed() {
        mutableScreenState.update { currentState ->
            currentState.copy(showExitDialog = false)
        }
    }

    fun onDiscardChangesDialogDismissed() {
        pendingEditorAction = null
        mutableScreenState.update { currentState ->
            currentState.copy(showDiscardChangesDialog = false)
        }
    }

    fun onDiscardChangesConfirmed() {
        val action = pendingEditorAction
        pendingEditorAction = null
        mutableScreenState.update { currentState ->
            currentState.copy(showDiscardChangesDialog = false)
        }
        applyPendingEditorAction(action)
    }

    fun onListScrolledDown() {
        if (!mutableScreenState.value.isFabVisible) {
            return
        }

        mutableScreenState.update { currentState ->
            currentState.copy(isFabVisible = false)
        }
    }

    fun onListScrolledUp() {
        if (mutableScreenState.value.isFabVisible) {
            return
        }

        mutableScreenState.update { currentState ->
            currentState.copy(isFabVisible = true)
        }
    }

    override fun onCleared() {
        viewModelScope.cancel()
        super.onCleared()
    }

    private fun observeNotesScreen() {
        val debouncedSearchQuery = searchQuery
            .debounce(SEARCH_DEBOUNCE_MS)
            .map { query -> query.trim() }
            .distinctUntilChanged()
            .onStart { emit(searchQuery.value.trim()) }

        viewModelScope.launch {
            combine(
                getNotesUseCase(),
                debouncedSearchQuery,
                observeStackSettingsUseCase(),
                getNotesUseCase.isInitialLoading,
                minInitialLoadingDone
            ) { notes, query, stackSettings, isInitialLoading, isMinInitialLoadingDone ->
                val filteredNotes = searchNotesUseCase(notes, query)
                NotesContent(
                    items = notesListAssembler.assemble(filteredNotes, stackSettings),
                    stackSettings = stackSettings,
                    isInitialLoading = getNotesUseCase.shouldShowInitialShimmer &&
                        (isInitialLoading || !isMinInitialLoadingDone)
                )
            }.collect { content ->
                mutableScreenState.update { currentState ->
                    currentState.copy(
                        items = content.items,
                        stackSettings = content.stackSettings,
                        isInitialLoading = content.isInitialLoading
                    )
                }
            }
        }
    }

    private fun observeTitleValidation() {
        viewModelScope.launch {
            titleValidationRequests
                .mapLatest { title ->
                    withContext(dispatchers.default) {
                        noteTitleValidator.isTooLong(title)
                    }
                }
                .distinctUntilChanged()
                .collect { isTitleTooLong ->
                    updateEditorUiState { currentState ->
                        currentState.copy(titleLengthError = isTitleTooLong)
                    }
                }
        }
    }

    private fun startInitialShimmerTimer() {
        if (!getNotesUseCase.shouldShowInitialShimmer) {
            return
        }

        viewModelScope.launch {
            delay(MIN_SHIMMER_DURATION_MS)
            minInitialLoadingDone.value = true
        }
    }

    private fun requestCloseEditor() {
        if (hasUnsavedChanges()) {
            pendingEditorAction = PendingEditorAction.Close
            mutableScreenState.update { currentState ->
                currentState.copy(
                    showDiscardChangesDialog = true,
                    showExitDialog = false
                )
            }
            return
        }

        closeEditor()
    }

    private fun requestEditorAction(action: PendingEditorAction) {
        if (shouldSkipAction(action)) {
            return
        }

        if (hasUnsavedChanges()) {
            pendingEditorAction = action
            mutableScreenState.update { currentState ->
                currentState.copy(
                    showDiscardChangesDialog = true,
                    showExitDialog = false
                )
            }
            return
        }

        applyPendingEditorAction(action)
    }

    private fun shouldSkipAction(action: PendingEditorAction): Boolean {
        val currentEditorState = mutableScreenState.value.editorPaneState

        return when {
            action is PendingEditorAction.OpenCreate && currentEditorState is EditorPaneState.Create -> true
            action is PendingEditorAction.OpenEdit && currentEditorState is EditorPaneState.Edit ->
                currentEditorState.noteId == action.note.id && !hasUnsavedChanges()
            else -> false
        }
    }

    private fun applyPendingEditorAction(action: PendingEditorAction?) {
        when (action) {
            PendingEditorAction.Close -> closeEditor()
            PendingEditorAction.OpenCreate -> openCreateEditor()
            is PendingEditorAction.OpenEdit -> openEditEditor(action.note)
            null -> Unit
        }
    }

    private fun openCreateEditor() {
        mutableScreenState.update { currentState ->
            currentState.copy(
                editorPaneState = EditorPaneState.Create(),
                showExitDialog = false,
                showDiscardChangesDialog = false
            )
        }
        titleValidationRequests.tryEmit("")
    }

    private fun openEditEditor(note: NoteNavArg) {
        val uiState = note.toEditorUiState()
        mutableScreenState.update { currentState ->
            currentState.copy(
                editorPaneState = EditorPaneState.Edit(
                    noteId = note.id,
                    uiState = uiState,
                    initialState = uiState.toSnapshot()
                ),
                showExitDialog = false,
                showDiscardChangesDialog = false
            )
        }
        titleValidationRequests.tryEmit(uiState.title)
    }

    private fun closeEditor() {
        pendingEditorAction = null
        mutableScreenState.update { currentState ->
            currentState.copy(
                editorPaneState = EditorPaneState.Closed,
                showExitDialog = false,
                showDiscardChangesDialog = false
            )
        }
    }

    private fun hasUnsavedChanges(): Boolean {
        val currentEditorState = mutableScreenState.value.editorPaneState
        val currentUiState = currentEditorState.uiStateOrNull() ?: return false
        val initialState = currentEditorState.initialStateOrNull() ?: return false

        return currentUiState.toSnapshot() != initialState
    }

    private fun updateEditorUiState(transform: (NoteEditorUiState) -> NoteEditorUiState) {
        mutableScreenState.update { currentState ->
            val editorState = currentState.editorPaneState
            val currentUiState = editorState.uiStateOrNull() ?: return@update currentState
            val updatedUiState = transform(currentUiState)

            val updatedEditorState = when (editorState) {
                EditorPaneState.Closed -> EditorPaneState.Closed
                is EditorPaneState.Create -> editorState.copy(uiState = updatedUiState)
                is EditorPaneState.Edit -> editorState.copy(uiState = updatedUiState)
            }

            currentState.copy(editorPaneState = updatedEditorState)
        }
    }

    private fun NoteNavArg.toEditorUiState(): NoteEditorUiState =
        NoteEditorUiState(
            noteId = id,
            title = title,
            content = text,
            isImportant = isImportant,
            isRead = isRead,
            createdAt = LocalDateTime.parse(createdAt),
            mode = NoteEditorMode.EDIT
        )

    private fun NoteEditorUiState.toSnapshot(): NoteEditorSnapshot =
        NoteEditorSnapshot(
            noteId = noteId,
            title = title,
            content = content,
            isImportant = isImportant,
            isRead = isRead,
            createdAt = createdAt,
            mode = mode
        )

    private fun NoteUiModel.toDomain(): Note =
        Note(
            id = id,
            title = title,
            text = body,
            createdAt = createdAt,
            isRead = isRead,
            isImportant = isImportant
        )

    private fun EditorPaneState.uiStateOrNull(): NoteEditorUiState? =
        when (this) {
            EditorPaneState.Closed -> null
            is EditorPaneState.Create -> uiState
            is EditorPaneState.Edit -> uiState
        }

    private fun EditorPaneState.initialStateOrNull(): NoteEditorSnapshot? =
        when (this) {
            EditorPaneState.Closed -> null
            is EditorPaneState.Create -> initialState
            is EditorPaneState.Edit -> initialState
        }

    private fun EditorPaneState.isOpen(): Boolean =
        this != EditorPaneState.Closed

    private data class NotesContent(
        val items: List<NotesListItem>,
        val stackSettings: StackSettings,
        val isInitialLoading: Boolean
    )

    private sealed interface PendingEditorAction {
        data object Close : PendingEditorAction
        data object OpenCreate : PendingEditorAction
        data class OpenEdit(val note: NoteNavArg) : PendingEditorAction
    }
}

class NotesViewModelFactory(
    private val getNotesUseCase: GetNotesUseCase,
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val updateStackSettingsUseCase: UpdateStackSettingsUseCase,
    private val notesListAssembler: NotesListAssembler,
    private val noteTitleValidator: NoteTitleValidator,
    private val dispatchers: AppDispatchers
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            return NotesViewModel(
                getNotesUseCase = getNotesUseCase,
                createNoteUseCase = createNoteUseCase,
                updateNoteUseCase = updateNoteUseCase,
                searchNotesUseCase = searchNotesUseCase,
                observeStackSettingsUseCase = observeStackSettingsUseCase,
                updateStackSettingsUseCase = updateStackSettingsUseCase,
                notesListAssembler = notesListAssembler,
                noteTitleValidator = noteTitleValidator,
                dispatchers = dispatchers
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
