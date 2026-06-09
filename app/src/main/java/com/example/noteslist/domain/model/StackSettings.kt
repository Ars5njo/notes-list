package com.example.noteslist.domain.model

data class StackSettings(
    val stackSpacingDp: Int = DEFAULT_STACK_SPACING_DP,
    val stackMaxVisible: Int = DEFAULT_STACK_MAX_VISIBLE
)

const val DEFAULT_STACK_SPACING_DP = 20
const val DEFAULT_STACK_MAX_VISIBLE = 3
const val MIN_STACK_SPACING_DP = 8
const val MAX_STACK_SPACING_DP = 40
const val MIN_STACK_MAX_VISIBLE = 1
const val MAX_STACK_MAX_VISIBLE = 6
