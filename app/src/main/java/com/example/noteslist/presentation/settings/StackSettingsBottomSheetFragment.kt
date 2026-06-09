package com.example.noteslist.presentation.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import com.example.noteslist.R
import com.example.noteslist.di.appComponent
import com.example.noteslist.domain.model.MAX_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MAX_STACK_SPACING_DP
import com.example.noteslist.domain.model.MIN_STACK_MAX_VISIBLE
import com.example.noteslist.domain.model.MIN_STACK_SPACING_DP
import com.example.noteslist.domain.model.StackSettings
import com.example.noteslist.presentation.viewmodel.NotesViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlin.math.roundToInt

class StackSettingsBottomSheetFragment : BottomSheetDialogFragment() {

    private val component by lazy(LazyThreadSafetyMode.NONE) {
        requireContext().appComponent.stackSettingsComponent()
    }

    private val viewModel by activityViewModels<NotesViewModel> {
        component.notesViewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    val screenState by viewModel.screenState.collectAsState()
                    StackSettingsScreen(
                        stackSettings = screenState.stackSettings,
                        onStackSpacingChanged = viewModel::onStackSpacingChanged,
                        onStackMaxVisibleChanged = viewModel::onStackMaxVisibleChanged,
                        onCloseClick = ::dismiss
                    )
                }
            }
        }

    companion object {
        private const val TAG = "StackSettingsBottomSheetFragment"

        fun show(fragmentManager: FragmentManager) {
            if (fragmentManager.findFragmentByTag(TAG) != null) {
                return
            }

            StackSettingsBottomSheetFragment().show(fragmentManager, TAG)
        }
    }
}

@Composable
private fun StackSettingsScreen(
    stackSettings: StackSettings,
    onStackSpacingChanged: (Int) -> Unit,
    onStackMaxVisibleChanged: (Int) -> Unit,
    onCloseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = stringResource(R.string.stack_settings_title),
            style = MaterialTheme.typography.titleLarge
        )

        StackSettingsSlider(
            title = stringResource(
                R.string.stack_settings_spacing_value,
                stackSettings.stackSpacingDp
            ),
            value = stackSettings.stackSpacingDp,
            valueRange = MIN_STACK_SPACING_DP..MAX_STACK_SPACING_DP,
            onValueChanged = onStackSpacingChanged
        )

        StackSettingsSlider(
            title = stringResource(
                R.string.stack_settings_max_visible_value,
                stackSettings.stackMaxVisible
            ),
            value = stackSettings.stackMaxVisible,
            valueRange = MIN_STACK_MAX_VISIBLE..MAX_STACK_MAX_VISIBLE,
            onValueChanged = onStackMaxVisibleChanged
        )

        TextButton(
            onClick = onCloseClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.stack_settings_done))
        }
    }
}

@Composable
private fun StackSettingsSlider(
    title: String,
    value: Int,
    valueRange: IntRange,
    onValueChanged: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { newValue ->
                onValueChanged(newValue.roundToInt())
            },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = (valueRange.last - valueRange.first - 1).coerceAtLeast(0)
        )
    }
}
