package com.example.noteslist

import android.app.Application
import com.example.noteslist.di.AppComponent
import com.example.noteslist.di.createAppComponent

class NotesApplication : Application() {

    val appComponent: AppComponent by lazy(LazyThreadSafetyMode.NONE) {
        createAppComponent(this)
    }
}
