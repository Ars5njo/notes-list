package com.example.noteslist.presentation.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem

class DateSeparatorDelegate : NotesAdapterDelegate {

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.DateSeparatorItem
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val view = DateSeparatorView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return DateSeparatorViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, item: NotesListItem) {
        holder as DateSeparatorViewHolder
        item as NotesListItem.DateSeparatorItem
        holder.bind(item)
    }

    class DateSeparatorViewHolder(
        private val dateSeparatorView: DateSeparatorView
    ) : RecyclerView.ViewHolder(dateSeparatorView) {

        fun bind(item: NotesListItem.DateSeparatorItem) {
            dateSeparatorView.setText(item.title)
        }
    }
}
