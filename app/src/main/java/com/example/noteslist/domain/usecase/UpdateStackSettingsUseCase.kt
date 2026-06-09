package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.repository.StackSettingsRepository

class UpdateStackSettingsUseCase(
    private val repository: StackSettingsRepository
) {

    suspend fun updateStackSpacing(stackSpacingDp: Int) {
        repository.updateStackSpacing(stackSpacingDp)
    }

    suspend fun updateStackMaxVisible(stackMaxVisible: Int) {
        repository.updateStackMaxVisible(stackMaxVisible)
    }
}
