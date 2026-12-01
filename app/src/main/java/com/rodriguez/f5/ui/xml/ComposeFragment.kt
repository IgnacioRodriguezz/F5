package com.rodriguez.f5.ui.xml

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.rodriguez.f5.F5Application
import com.rodriguez.f5.di.AppContainer
import com.rodriguez.f5.ui.theme.F5Theme

abstract class ComposeFragment : Fragment() {
    val container: AppContainer
        get() = (requireActivity().application as F5Application).container

    @Composable
    protected abstract fun Content()

    override fun onCreateView(
        inflater: LayoutInflater,
        parent: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            F5Theme { this@ComposeFragment.Content() }
        }
    }
}
