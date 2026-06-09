package com.example.noteslist.domain.validation

const val MAX_NOTE_TITLE_LENGTH = 50

class NoteTitleValidator(
    private val maxLength: Int = MAX_NOTE_TITLE_LENGTH
) {

    fun isTooLong(title: String): Boolean =
        title.length > maxLength
}
