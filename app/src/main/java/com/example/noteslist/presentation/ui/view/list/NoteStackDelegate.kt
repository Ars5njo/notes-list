package com.example.noteslist.presentation.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem
import com.example.noteslist.presentation.ui.view.note.NoteStackView
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel

class NoteStackDelegate(
    private val onNoteClick: (NoteUiModel) -> Unit,
    private val onNoteChanged: (NoteUiModel) -> Unit
) : NotesAdapterDelegate {

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.NoteStackItem
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val stackView = NoteStackView(parent.context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return NoteStackViewHolder(stackView, onNoteClick, onNoteChanged)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        item: NotesListItem
    ) {
        val stackItem = item as NotesListItem.NoteStackItem
        val stackHolder = holder as NoteStackViewHolder
        stackHolder.bind(stackItem)
    }

    private class NoteStackViewHolder(
        private val noteStackView: NoteStackView,
        private val onNoteClick: (NoteUiModel) -> Unit,
        private val onNoteChanged: (NoteUiModel) -> Unit
    ) : RecyclerView.ViewHolder(noteStackView) {

        fun bind(item: NotesListItem.NoteStackItem) {
            noteStackView.onNoteClick = onNoteClick
            noteStackView.onNoteChanged = onNoteChanged
            noteStackView.setStackSettings(
                stackSpacingDp = item.stackSpacingDp,
                stackMaxVisible = item.stackMaxVisible
            )
            noteStackView.setNotes(item.notes)
        }
    }
}
