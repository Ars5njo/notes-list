package com.example.noteslist.di

import android.content.Context
import com.example.noteslist.NotesApplication

val Context.appComponent: AppComponent
    get() = applicationContext.let { context ->
        (context as NotesApplication).appComponent
    }
