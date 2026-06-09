package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.domain.repository.StackSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveStackSettingsUseCase(
    private val repository: StackSettingsRepository
) {

    operator fun invoke(): Flow<StackSettings> =
        repository.observeSettings()
}
