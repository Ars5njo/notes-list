package com.example.noteslist.presentation.editor

import android.os.Bundle
import androidx.core.os.BundleCompat
import androidx.navigation.NavArgs
import com.example.noteslist.presentation.navigation.NoteNavArg

data class NoteEditorNavArgs(
    val note: NoteNavArg?
) : NavArgs {

    companion object {
        @JvmStatic
        fun fromBundle(bundle: Bundle): NoteEditorNavArgs {
            bundle.classLoader = NoteEditorNavArgs::class.java.classLoader

            return NoteEditorNavArgs(
                note = BundleCompat.getParcelable(
                    bundle,
                    NoteEditorFragment.ARG_NOTE,
                    NoteNavArg::class.java
                )
            )
        }
    }
}
