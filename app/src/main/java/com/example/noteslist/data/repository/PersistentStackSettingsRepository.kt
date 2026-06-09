package com.example.noteslist.data.repository

import com.example.noteslist.data.local.StackSettingsLocalStorage
import com.example.noteslist.di.AppDispatchers
import com.example.noteslist.domain.model.MAX_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MAX_STACK_SPACING_DP
import com.example.noteslist.domain.model.MIN_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MIN_STACK_SPACING_DP
import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.domain.repository.StackSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PersistentStackSettingsRepository(
    private val localStorage: StackSettingsLocalStorage,
    private val appScope: CoroutineScope,
    private val dispatchers: AppDispatchers
) : StackSettingsRepository {

    private val settings = MutableStateFlow(localStorage.readSettings())
    private val persistMutex = Mutex()

    override fun observeSettings(): Flow<StackSettings> =
        settings.asStateFlow()

    override suspend fun updateStackSpacing(stackSpacingDp: Int) {
        updateSettings {
            copy(
                stackSpacingDp = stackSpacingDp.coerceIn(
                    MIN_STACK_SPACING_DP,
                    MAX_STACK_SPACING_DP
                )
            )
        }
    }

    override suspend fun updateStackMaxVisible(stackMaxVisible: Int) {
        updateSettings {
            copy(
                stackMaxVisible = stackMaxVisible.coerceIn(
                    MIN_STACK_MAX_VISIBLE,
                    MAX_STACK_MAX_VISIBLE
                )
            )
        }
    }

    private suspend fun updateSettings(transform: StackSettings.() -> StackSettings) {
        persistMutex.withLock {
            val updatedSettings = settings.value.transform()
            if (updatedSettings == settings.value) {
                return@withLock
            }

            settings.value = updatedSettings
            appScope.launch(dispatchers.io) {
                localStorage.saveSettings(settings.value)
            }
        }
    }
}
