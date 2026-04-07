package com.example.noteslist.presentation.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem
import com.example.noteslist.presentation.ui.view.note.NoteView
import com.example.noteslist.presentation.ui.view.note.NoteViewMode
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel

class ImportantNoteDelegate(
    private val onNoteClick: (NoteUiModel) -> Unit
) : NotesAdapterDelegate {

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.ImportantNoteItem
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val noteView = NoteView(parent.context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setMode(NoteViewMode.FULL)
        }
        return ImportantNoteViewHolder(noteView, onNoteClick)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        item: NotesListItem
    ) {
        val noteItem = item as NotesListItem.ImportantNoteItem
        val noteHolder = holder as ImportantNoteViewHolder
        noteHolder.bind(noteItem)
    }

    private class ImportantNoteViewHolder(
        private val noteView: NoteView,
        private val onNoteClick: (NoteUiModel) -> Unit
    ) : RecyclerView.ViewHolder(noteView) {

        fun bind(item: NotesListItem.ImportantNoteItem) {
            noteView.onNoteClick = onNoteClick
            noteView.setNote(item.note)
        }
    }
}
