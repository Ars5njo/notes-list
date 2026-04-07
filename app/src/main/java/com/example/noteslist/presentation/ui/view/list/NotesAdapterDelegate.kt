package com.example.noteslist.presentation.ui.view.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ui.view.list.model.NotesListItem

interface NotesAdapterDelegate {

    fun isForViewType(item: NotesListItem): Boolean

    fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder

    fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        item: NotesListItem
    )
}
