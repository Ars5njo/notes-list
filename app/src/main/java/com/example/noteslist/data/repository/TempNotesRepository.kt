package com.example.noteslist.data.repository

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NotesRepository
import java.time.LocalDateTime

class TempNotesRepository : NotesRepository {

    private companion object {
        const val NOTE_NOT_FOUND_INDEX = -1
        const val EMPTY_ID = 0L
    }

    private val notes = mutableListOf(
        // ===== 12.02.2026 =====
        Note(
            id = 1,
            title = "Важная встреча",
            text = "Подготовить отчёт к 15:00",
            createdAt = LocalDateTime.of(2026, 2, 12, 15, 0),
            isRead = false,
            isImportant = true
        ),
        Note(
            id = 2,
            title = "Проверить документы",
            text = "Отправить договор клиенту",
            createdAt = LocalDateTime.of(2026, 2, 12, 14, 30),
            isRead = false,
            isImportant = true
        ),
        Note(
            id = 3,
            title = "Купить продукты",
            text = "Молоко, хлеб, сыр",
            createdAt = LocalDateTime.of(2026, 2, 12, 13, 0),
            isRead = false,
            isImportant = false
        ),
        Note(
            id = 4,
            title = "Позвонить маме",
            text = "Обсудить планы на выходные",
            createdAt = LocalDateTime.of(2026, 2, 12, 11, 15),
            isRead = false,
            isImportant = false
        ),
        Note(
            id = 5,
            title = "Сделать тренировку",
            text = "30 минут кардио",
            createdAt = LocalDateTime.of(2026, 2, 12, 9, 45),
            isRead = false,
            isImportant = false
        ),

        // ===== 11.02.2026 =====
        Note(
            id = 6,
            title = "Оплатить интернет",
            text = "Проверить автоплатёж",
            createdAt = LocalDateTime.of(2026, 2, 11, 18, 0),
            isRead = false,
            isImportant = true
        ),
        Note(
            id = 7,
            title = "Прочитать статью",
            text = "Про кастомные View",
            createdAt = LocalDateTime.of(2026, 2, 11, 16, 20),
            isRead = false,
            isImportant = false
        ),
        Note(
            id = 8,
            title = "Убраться дома",
            text = "Пропылесосить и вытереть пыль",
            createdAt = LocalDateTime.of(2026, 2, 11, 14, 10),
            isRead = false,
            isImportant = false
        ),

        // ===== 10.02.2026 =====
        Note(
            id = 9,
            title = "Записаться к врачу",
            text = "Позвонить в клинику",
            createdAt = LocalDateTime.of(2026, 2, 10, 12, 0),
            isRead = false,
            isImportant = true
        ),
        Note(
            id = 10,
            title = "Почитать книгу",
            text = "Минимум 20 страниц",
            createdAt = LocalDateTime.of(2026, 2, 10, 10, 30),
            isRead = false,
            isImportant = false
        )
    )

    override fun getNotes(): List<Note> =
        notes.sortedByDescending { it.createdAt }

    override fun create(note: Note): Note {
        val newNote = note.copy(
            id = generateNextId().takeIf { note.id == EMPTY_ID } ?: note.id
        )
        notes.add(newNote)
        return newNote
    }

    override fun update(note: Note) {
        val noteIndex = notes.indexOfFirst { it.id == note.id }
        if (noteIndex != NOTE_NOT_FOUND_INDEX) {
            notes[noteIndex] = note
        }
    }

    private fun generateNextId(): Long =
        (notes.maxOfOrNull { it.id } ?: 0L) + 1L
}
