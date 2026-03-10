package com.example.noteslist.ui.utils

import android.view.View

fun View.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()

fun View.sp(value: Int): Float =
    value * resources.displayMetrics.scaledDensity