package com.example.noteslist.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.ui.view.list.model.NotesListItem
import com.example.noteslist.ui.view.note.NoteStackView

class NoteStackDelegate : NotesAdapterDelegate {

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
        return NoteStackViewHolder(stackView)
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
        private val noteStackView: NoteStackView
    ) : RecyclerView.ViewHolder(noteStackView) {

        fun bind(item: NotesListItem.NoteStackItem) {
            noteStackView.setNotes(item.notes)
        }
    }
}