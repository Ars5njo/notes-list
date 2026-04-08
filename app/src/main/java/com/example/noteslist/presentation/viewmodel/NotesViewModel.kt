package com.example.noteslist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.usecase.CreateNoteUseCase
import com.example.noteslist.domain.usecase.GetNotesUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.editor.NoteEditorMode
import com.example.noteslist.presentation.editor.NoteEditorUiState
import com.example.noteslist.presentation.navigation.NoteNavArg
import com.example.noteslist.presentation.ui.mapper.NotesListAssembler
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val EMPTY_NOTE_ID = 0L

class NotesViewModel(
    private val getNotesUseCase: GetNotesUseCase,
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val notesListAssembler: NotesListAssembler
) : ViewModel() {

    private val mutableScreenState = MutableStateFlow(NotesScreenState())
    val screenState: StateFlow<NotesScreenState> = mutableScreenState.asStateFlow()

    private var pendingEditorAction: PendingEditorAction? = null

    init {
        loadNotes()
    }

    fun loadNotes() {
        val notes = getNotesUseCase()
        mutableScreenState.value = mutableScreenState.value.copy(
            items = notesListAssembler.assemble(notes)
        )
    }

    fun onCreateNoteClick() {
        requestEditorAction(PendingEditorAction.OpenCreate)
    }

    fun onNoteClick(note: NoteNavArg) {
        requestEditorAction(PendingEditorAction.OpenEdit(note))
    }

    fun onNoteChanged(note: NoteUiModel) {
        updateNoteUseCase(note.toDomain())
        loadNotes()
    }

    fun onTitleChanged(title: String) {
        updateEditorUiState { currentState ->
            currentState.copy(
                title = title,
                titleError = false
            )
        }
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

        if (trimmedTitle.isBlank()) {
            updateEditorUiState { currentState ->
                currentState.copy(titleError = true)
            }
            return
        }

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

        loadNotes()
        closeEditor()
    }

    fun onEditorBackClick() {
        requestCloseEditor()
    }

    fun onBackPressed() {
        if (mutableScreenState.value.editorPaneState.isOpen()) {
            requestCloseEditor()
            return
        }

        mutableScreenState.value = mutableScreenState.value.copy(
            showExitDialog = true
        )
    }

    fun onExitDialogDismissed() {
        mutableScreenState.value = mutableScreenState.value.copy(
            showExitDialog = false
        )
    }

    fun onDiscardChangesDialogDismissed() {
        pendingEditorAction = null
        mutableScreenState.value = mutableScreenState.value.copy(
            showDiscardChangesDialog = false
        )
    }

    fun onDiscardChangesConfirmed() {
        val action = pendingEditorAction
        pendingEditorAction = null
        mutableScreenState.value = mutableScreenState.value.copy(
            showDiscardChangesDialog = false
        )
        applyPendingEditorAction(action)
    }

    fun onListScrolledDown() {
        if (!mutableScreenState.value.isFabVisible) {
            return
        }

        mutableScreenState.value = mutableScreenState.value.copy(
            isFabVisible = false
        )
    }

    fun onListScrolledUp() {
        if (mutableScreenState.value.isFabVisible) {
            return
        }

        mutableScreenState.value = mutableScreenState.value.copy(
            isFabVisible = true
        )
    }

    private fun requestCloseEditor() {
        if (hasUnsavedChanges()) {
            pendingEditorAction = PendingEditorAction.Close
            mutableScreenState.value = mutableScreenState.value.copy(
                showDiscardChangesDialog = true,
                showExitDialog = false
            )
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
            mutableScreenState.value = mutableScreenState.value.copy(
                showDiscardChangesDialog = true,
                showExitDialog = false
            )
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
        mutableScreenState.value = mutableScreenState.value.copy(
            editorPaneState = EditorPaneState.Create(),
            showExitDialog = false,
            showDiscardChangesDialog = false
        )
    }

    private fun openEditEditor(note: NoteNavArg) {
        val uiState = note.toEditorUiState()
        mutableScreenState.value = mutableScreenState.value.copy(
            editorPaneState = EditorPaneState.Edit(
                noteId = note.id,
                uiState = uiState,
                initialState = uiState.toSnapshot()
            ),
            showExitDialog = false,
            showDiscardChangesDialog = false
        )
    }

    private fun closeEditor() {
        pendingEditorAction = null
        mutableScreenState.value = mutableScreenState.value.copy(
            editorPaneState = EditorPaneState.Closed,
            showExitDialog = false,
            showDiscardChangesDialog = false
        )
    }

    private fun hasUnsavedChanges(): Boolean {
        val currentEditorState = mutableScreenState.value.editorPaneState
        val currentUiState = currentEditorState.uiStateOrNull() ?: return false
        val initialState = currentEditorState.initialStateOrNull() ?: return false

        return currentUiState.toSnapshot() != initialState
    }

    private fun updateEditorUiState(transform: (NoteEditorUiState) -> NoteEditorUiState) {
        val currentState = mutableScreenState.value
        val editorState = currentState.editorPaneState
        val currentUiState = editorState.uiStateOrNull() ?: return
        val updatedUiState = transform(currentUiState)

        val updatedEditorState = when (editorState) {
            EditorPaneState.Closed -> EditorPaneState.Closed
            is EditorPaneState.Create -> editorState.copy(uiState = updatedUiState)
            is EditorPaneState.Edit -> editorState.copy(uiState = updatedUiState)
        }

        mutableScreenState.value = currentState.copy(
            editorPaneState = updatedEditorState
        )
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
    private val notesListAssembler: NotesListAssembler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            return NotesViewModel(
                getNotesUseCase = getNotesUseCase,
                createNoteUseCase = createNoteUseCase,
                updateNoteUseCase = updateNoteUseCase,
                notesListAssembler = notesListAssembler
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
