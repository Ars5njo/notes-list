package com.example.noteslist.presentation.list

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.di.appComponent
import com.example.noteslist.presentation.settings.StackSettingsBottomSheetFragment
import com.example.noteslist.presentation.ui.view.list.ShimmerNotesView
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import com.example.noteslist.presentation.viewmodel.NotesViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    private val component by lazy(LazyThreadSafetyMode.NONE) {
        requireContext().appComponent.notesListComponent()
    }

    private val viewModel by activityViewModels<NotesViewModel> {
        component.notesViewModelFactory
    }

    private val notesAdapter by lazy(LazyThreadSafetyMode.NONE) {
        component.notesAdapterFactory.create(
            onNoteClick = ::openEditNoteScreen,
            onNoteChanged = viewModel::onNoteChanged
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.notesRecyclerView)
        val createNoteFab = view.findViewById<FloatingActionButton>(R.id.createNoteFab)
        val searchEditText = view.findViewById<TextInputEditText>(R.id.searchEditText)
        val settingsButton = view.findViewById<ImageButton>(R.id.settingsButton)
        val shimmerView = view.findViewById<ShimmerNotesView>(R.id.notesShimmerView)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = notesAdapter
        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                childView: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                outRect.bottom = (12 * parent.resources.displayMetrics.density).toInt()
            }
        })

        createNoteFab.setOnClickListener {
            viewModel.onCreateNoteClick()
        }

        searchEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onSearchQueryChanged(text?.toString().orEmpty())
        }

        settingsButton.setOnClickListener {
            StackSettingsBottomSheetFragment.show(childFragmentManager)
        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                when {
                    dy > 0 -> viewModel.onListScrolledDown()
                    dy < 0 -> viewModel.onListScrolledUp()
                }
            }
        })

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.screenState.collect { screenState ->
                    val currentSearchQuery = searchEditText.text?.toString().orEmpty()
                    if (currentSearchQuery != screenState.searchQuery) {
                        searchEditText.setText(screenState.searchQuery)
                        searchEditText.setSelection(screenState.searchQuery.length)
                    }

                    notesAdapter.submitList(screenState.items)
                    recyclerView.isVisible = !screenState.isInitialLoading
                    shimmerView.isVisible = screenState.isInitialLoading

                    if (screenState.isFabVisible) {
                        createNoteFab.show()
                    } else {
                        createNoteFab.hide()
                    }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(view) { fragmentView, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            fragmentView.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    private fun openEditNoteScreen(note: NoteUiModel) {
        viewModel.onNoteClick(component.noteNavArgMapper.mapToNavArg(note))
    }
}
