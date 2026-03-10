package com.example.noteslist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.noteslist.di.NoteComponent
import com.example.noteslist.ui.view.note.NoteStackView

class MainActivity : AppCompatActivity() {
    private val component = NoteComponent.provide()
    private val repository by lazy { component.repository }
    private val mapper by lazy { component.mapper }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val noteStackView = findViewById<NoteStackView>(R.id.noteStackView)

        renderNotes(noteStackView)

        noteStackView.onNoteChanged = noteChanged@ { updatedUi ->
            val current = repository.getNotes().find { note ->
                note.createdAt == updatedUi.createdAt
            } ?: return@noteChanged

            val updatedDomain = current.copy(isRead = updatedUi.isRead)
            repository.update(note = updatedDomain)

            renderNotes(noteStackView)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun renderNotes(noteStackView: NoteStackView) {
        val notesUi = repository.getNotes().map(mapper::mapToUi)
        noteStackView.setNotes(notesUi)
    }
}