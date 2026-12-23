package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PortfolioScreen
import com.example.ui.theme.AnkitStudioTheme
import com.example.viewmodel.PortfolioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val viewModel: PortfolioViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AnkitStudioTheme(accentPreset = uiState.profile.accentPreset) {
                PortfolioScreen(
                    uiState = uiState,
                    onPreloaderFinish = viewModel::finishPreloader,
                    onMenuToggle = viewModel::setMenuOpen,
                    onSelectProject = viewModel::selectProject,
                    onCustomizeOpen = viewModel::setCustomizeOpen,
                    onSelectContribution = viewModel::selectContribution,
                    onToggleService = viewModel::toggleServiceExpanded,
                    onSaveCustomization = viewModel::saveCustomization,
                    onResetCustomization = viewModel::resetDefaults,
                )
            }
        }
    }
}
