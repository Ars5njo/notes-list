package com.example.noteslist.domain.repository

import com.example.noteslist.domain.model.StackSettings
import kotlinx.coroutines.flow.Flow

interface StackSettingsRepository {
    fun observeSettings(): Flow<StackSettings>
    suspend fun updateStackSpacing(stackSpacingDp: Int)
    suspend fun updateStackMaxVisible(stackMaxVisible: Int)
}
