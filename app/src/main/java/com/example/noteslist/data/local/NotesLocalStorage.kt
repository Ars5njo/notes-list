package com.example.noteslist.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.noteslist.domain.model.Note
import java.time.LocalDateTime
import org.json.JSONArray
import org.json.JSONObject

private const val NOTES_PREFS_NAME = "notes_storage"
private const val KEY_NOTES = "notes"
private const val KEY_DEMO_NOTES_ADDED = "demo_notes_added"

class NotesLocalStorage(context: Context) {

    private val preferences = context.getSharedPreferences(NOTES_PREFS_NAME, Context.MODE_PRIVATE)

    fun shouldSeedDemoNotes(): Boolean =
        !preferences.getBoolean(KEY_DEMO_NOTES_ADDED, false)

    fun readNotes(): List<Note> {
        val rawNotes = preferences.getString(KEY_NOTES, null) ?: return emptyList()
        val notesJson = JSONArray(rawNotes)

        return buildList {
            for (index in 0 until notesJson.length()) {
                add(notesJson.getJSONObject(index).toNote())
            }
        }
    }

    fun saveNotes(notes: List<Note>) {
        preferences.edit(commit = true) {
            putString(KEY_NOTES, notes.toJsonArray().toString())
            putBoolean(KEY_DEMO_NOTES_ADDED, true)
        }
    }

    private fun List<Note>.toJsonArray(): JSONArray =
        JSONArray().also { notesJson ->
            forEach { note ->
                notesJson.put(note.toJson())
            }
        }

    private fun Note.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("title", title)
            .put("text", text)
            .put("createdAt", createdAt.toString())
            .put("isRead", isRead)
            .put("isImportant", isImportant)

    private fun JSONObject.toNote(): Note =
        Note(
            id = getLong("id"),
            title = getString("title"),
            text = getString("text"),
            createdAt = LocalDateTime.parse(getString("createdAt")),
            isRead = getBoolean("isRead"),
            isImportant = getBoolean("isImportant")
        )
}
