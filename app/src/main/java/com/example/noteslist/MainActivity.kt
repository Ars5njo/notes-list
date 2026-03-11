package com.example.noteslist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.di.NoteComponent
import com.example.noteslist.ui.view.list.DateSeparatorDelegate
import com.example.noteslist.ui.view.list.ImportantNoteDelegate
import com.example.noteslist.ui.view.list.NoteStackDelegate
import com.example.noteslist.ui.view.list.NotesAdapter

class MainActivity : AppCompatActivity() {
    private val component: NoteComponent = NoteComponent.provide()

    private val notesAdapter by lazy {
        NotesAdapter(
            delegates = listOf(
                ImportantNoteDelegate(),
                DateSeparatorDelegate(),
                NoteStackDelegate()
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.notesRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = notesAdapter

        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: android.graphics.Rect,
                view: android.view.View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                outRect.bottom = (12 * parent.resources.displayMetrics.density).toInt()
            }
        })

        val notes = component.repository.getNotes()
        val items = component.assembler.assemble(notes)

        notesAdapter.submitList(items)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}