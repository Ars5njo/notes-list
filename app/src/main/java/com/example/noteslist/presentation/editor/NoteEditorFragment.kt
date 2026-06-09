package com.example.noteslist.presentation.editor

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.noteslist.R
import com.example.noteslist.di.appComponent
import com.example.noteslist.presentation.viewmodel.EditorPaneState
import com.example.noteslist.presentation.viewmodel.NotesViewModel

class NoteEditorFragment : Fragment() {

    private val component by lazy(LazyThreadSafetyMode.NONE) {
        requireContext().appComponent.noteEditorComponent()
    }

    private val viewModel by activityViewModels<NotesViewModel> {
        component.notesViewModelFactory
    }

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    when (val editorState = viewModel.screenState.collectAsState().value.editorPaneState) {
                        EditorPaneState.Closed -> EditorPlaceholder(
                            isLandscape = resources.configuration.orientation ==
                                Configuration.ORIENTATION_LANDSCAPE
                        )

                        is EditorPaneState.Create -> {
                            NoteEditorScreen(
                                uiState = editorState.uiState,
                                onTitleChanged = viewModel::onTitleChanged,
                                onContentChanged = viewModel::onContentChanged,
                                onImportantChanged = viewModel::onImportantChanged,
                                onReadChanged = viewModel::onReadChanged,
                                onSaveClick = viewModel::onSaveClick,
                                onNavigateBack = viewModel::onEditorBackClick
                            )
                        }

                        is EditorPaneState.Edit -> {
                            NoteEditorScreen(
                                uiState = editorState.uiState,
                                onTitleChanged = viewModel::onTitleChanged,
                                onContentChanged = viewModel::onContentChanged,
                                onImportantChanged = viewModel::onImportantChanged,
                                onReadChanged = viewModel::onReadChanged,
                                onSaveClick = viewModel::onSaveClick,
                                onNavigateBack = viewModel::onEditorBackClick
                            )
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val ARG_NOTE = "note"
    }
}

@androidx.compose.runtime.Composable
private fun EditorPlaceholder(isLandscape: Boolean) {
    if (!isLandscape) {
        return
    }

    Box(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.note_editor_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}
