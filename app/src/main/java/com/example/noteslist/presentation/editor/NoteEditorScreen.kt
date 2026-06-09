package com.example.noteslist.presentation.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.noteslist.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val createdAtFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    uiState: NoteEditorUiState,
    onTitleChanged: (String) -> Unit,
    onContentChanged: (String) -> Unit,
    onImportantChanged: (Boolean) -> Unit,
    onReadChanged: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (uiState.mode == NoteEditorMode.CREATE) {
                                R.string.note_editor_create_screen_title
                            } else {
                                R.string.note_editor_edit_screen_title
                            }
                        )
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text(text = stringResource(R.string.note_editor_back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uiState.titleError || uiState.titleLengthError,
                label = {
                    Text(text = stringResource(R.string.note_editor_title_label))
                },
                supportingText = {
                    if (uiState.titleLengthError) {
                        Text(
                            text = stringResource(R.string.note_editor_title_length_error),
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (uiState.titleError) {
                        Text(
                            text = stringResource(R.string.note_editor_title_error),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            OutlinedTextField(
                value = uiState.content,
                onValueChange = onContentChanged,
                modifier = Modifier.fillMaxWidth(),
                minLines = 6,
                label = {
                    Text(text = stringResource(R.string.note_editor_content_label))
                }
            )

            LabeledSwitch(
                title = stringResource(R.string.note_editor_important_label),
                checked = uiState.isImportant,
                onCheckedChange = onImportantChanged
            )

            if (uiState.mode == NoteEditorMode.EDIT) {
                LabeledSwitch(
                    title = stringResource(R.string.note_editor_read_label),
                    checked = uiState.isRead,
                    onCheckedChange = onReadChanged
                )

                Text(
                    text = stringResource(
                        R.string.note_editor_created_at_value,
                        uiState.createdAt.formatForDisplay()
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving
            ) {
                Text(
                    text = stringResource(
                        if (uiState.mode == NoteEditorMode.CREATE) {
                            R.string.note_editor_add_action
                        } else {
                            R.string.note_editor_save_action
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun LabeledSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun LocalDateTime?.formatForDisplay(): String =
    this?.format(createdAtFormatter).orEmpty()
