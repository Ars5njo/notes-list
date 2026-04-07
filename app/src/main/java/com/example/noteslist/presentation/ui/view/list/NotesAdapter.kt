package com.example.noteslist.presentation.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem

class NotesAdapter(
    private val delegates: List<NotesAdapterDelegate>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<NotesListItem>()

    fun submitList(newItems: List<NotesListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        val item = items[position]
        return delegates.indexOfFirst { delegate ->
            delegate.isForViewType(item)
        }.takeIf { it != -1 }
            ?: throw IllegalArgumentException("No delegate found for item at position $position")
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return delegates[viewType].onCreateViewHolder(parent)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        delegates[getItemViewType(position)].onBindViewHolder(holder, item)
    }
}
