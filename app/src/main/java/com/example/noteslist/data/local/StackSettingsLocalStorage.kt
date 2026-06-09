package com.example.noteslist.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.noteslist.domain.model.DEFAULT_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.DEFAULT_STACK_SPACING_DP
import com.example.noteslist.domain.model.MAX_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MAX_STACK_SPACING_DP
import com.example.noteslist.domain.model.MIN_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MIN_STACK_SPACING_DP
import com.example.noteslist.domain.model.StackSettings

private const val STACK_SETTINGS_PREFS_NAME = "stack_settings"
private const val KEY_STACK_SPACING_DP = "stack_spacing_dp"
private const val KEY_STACK_MAX_VISIBLE = "stack_max_visible"

class StackSettingsLocalStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        STACK_SETTINGS_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun readSettings(): StackSettings =
        StackSettings(
            stackSpacingDp = preferences
                .getInt(KEY_STACK_SPACING_DP, DEFAULT_STACK_SPACING_DP)
                .coerceIn(MIN_STACK_SPACING_DP, MAX_STACK_SPACING_DP),
            stackMaxVisible = preferences
                .getInt(KEY_STACK_MAX_VISIBLE, DEFAULT_STACK_MAX_VISIBLE)
                .coerceIn(MIN_STACK_MAX_VISIBLE, MAX_STACK_MAX_VISIBLE)
        )

    fun saveSettings(settings: StackSettings) {
        preferences.edit(commit = true) {
            putInt(KEY_STACK_SPACING_DP, settings.stackSpacingDp)
            putInt(KEY_STACK_MAX_VISIBLE, settings.stackMaxVisible)
        }
    }
}
