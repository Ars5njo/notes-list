package com.example.noteslist.presentation

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.noteslist.R
import com.example.noteslist.di.appComponent
import com.example.noteslist.presentation.viewmodel.NotesScreenState
import com.example.noteslist.presentation.viewmodel.NotesViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val component by lazy(LazyThreadSafetyMode.NONE) {
        appComponent.activityComponent()
    }

    private val viewModel by lazy(LazyThreadSafetyMode.NONE) {
        ViewModelProvider(this, component.notesViewModelFactory)[NotesViewModel::class.java]
    }

    private var exitDialog: AlertDialog? = null
    private var discardDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    viewModel.onBackPressed()
                }
            }
        )

        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.screenState.collect(::render)
            }
        }
    }

    override fun onDestroy() {
        exitDialog?.dismiss()
        discardDialog?.dismiss()
        exitDialog = null
        discardDialog = null
        super.onDestroy()
    }

    private fun render(state: NotesScreenState) {
        findViewById<View>(R.id.editorPaneContainer)?.isVisible = isLandscape() || state.editorPaneState.isOpen()
        renderExitDialog(state.showExitDialog)
        renderDiscardDialog(state.showDiscardChangesDialog)
    }

    private fun renderExitDialog(showDialog: Boolean) {
        if (showDialog) {
            if (exitDialog == null) {
                exitDialog = MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.notes_exit_dialog_title)
                    .setMessage(R.string.notes_exit_dialog_message)
                    .setNegativeButton(R.string.notes_exit_dialog_negative_action, null)
                    .setPositiveButton(R.string.notes_exit_dialog_positive_action) { _, _ ->
                        viewModel.onExitDialogDismissed()
                        finish()
                    }
                    .setOnDismissListener {
                        exitDialog = null
                        viewModel.onExitDialogDismissed()
                    }
                    .show()
            }
            return
        }

        exitDialog?.dismiss()
        exitDialog = null
    }

    private fun renderDiscardDialog(showDialog: Boolean) {
        if (showDialog) {
            if (discardDialog == null) {
                discardDialog = MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.notes_discard_changes_dialog_title)
                    .setMessage(R.string.notes_discard_changes_dialog_message)
                    .setNegativeButton(R.string.notes_discard_changes_dialog_negative_action, null)
                    .setPositiveButton(R.string.notes_discard_changes_dialog_positive_action) { _, _ ->
                        viewModel.onDiscardChangesConfirmed()
                    }
                    .setOnDismissListener {
                        discardDialog = null
                        viewModel.onDiscardChangesDialogDismissed()
                    }
                    .show()
            }
            return
        }

        discardDialog?.dismiss()
        discardDialog = null
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun com.example.noteslist.presentation.viewmodel.EditorPaneState.isOpen(): Boolean =
        this != com.example.noteslist.presentation.viewmodel.EditorPaneState.Closed
}
