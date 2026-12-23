package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ContributionDay
import com.example.data.PortfolioDefaults
import com.example.data.PortfolioOverrides
import com.example.data.PortfolioPreferencesRepository
import com.example.data.PortfolioProfile
import com.example.data.ProjectItem
import com.example.ui.theme.AccentPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PortfolioUiState(
    val profile: PortfolioProfile = PortfolioDefaults.defaultProfile,
    val isPreloaderDone: Boolean = false,
    val isMenuOpen: Boolean = false,
    val selectedProject: ProjectItem? = null,
    val isCustomizeOpen: Boolean = false,
    val selectedContribution: ContributionDay? = null,
    val expandedServiceIndex: String? = null,
)

class PortfolioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PortfolioPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PortfolioUiState())
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.overridesFlow.collect { overrides ->
                _uiState.update { current ->
                    current.copy(profile = applyOverrides(PortfolioDefaults.defaultProfile, overrides))
                }
            }
        }
    }

    private fun applyOverrides(base: PortfolioProfile, overrides: PortfolioOverrides): PortfolioProfile {
        val brand = overrides.brandWord?.takeIf { it.isNotBlank() } ?: base.brandWord
        val name = overrides.fullName?.takeIf { it.isNotBlank() } ?: base.fullName
        val role = overrides.role?.takeIf { it.isNotBlank() } ?: base.role
        val location = overrides.location?.takeIf { it.isNotBlank() } ?: base.location
        val availability = overrides.availability?.takeIf { it.isNotBlank() } ?: base.availability
        val email = overrides.email?.takeIf { it.isNotBlank() } ?: base.email
        val githubHandle = overrides.githubHandle?.takeIf { it.isNotBlank() } ?: base.githubHandle
        val bio = overrides.bio?.takeIf { it.isNotBlank() } ?: base.bio
        val accent = overrides.accentPreset ?: base.accentPreset
        val updatedSocials = base.socialLinks.map { link ->
            when (link.label) {
                "Email" -> link.copy(handle = email, url = "mailto:$email")
                "GitHub" -> {
                    val cleanHandle = githubHandle.removePrefix("@")
                    link.copy(handle = "@$cleanHandle", url = "https://github.com/$cleanHandle")
                }
                else -> link
            }
        }
        return base.copy(
            brandWord = brand,
            fullName = name,
            role = role,
            location = location,
            availability = availability,
            email = email,
            githubHandle = githubHandle,
            githubUrl = "https://github.com/${githubHandle.removePrefix("@")}",
            bio = bio,
            accentPreset = accent,
            socialLinks = updatedSocials,
        )
    }

    fun finishPreloader() {
        _uiState.update { it.copy(isPreloaderDone = true) }
    }

    fun setMenuOpen(open: Boolean) {
        _uiState.update { it.copy(isMenuOpen = open) }
    }

    fun selectProject(project: ProjectItem?) {
        _uiState.update { it.copy(selectedProject = project) }
    }

    fun setCustomizeOpen(open: Boolean) {
        _uiState.update { it.copy(isCustomizeOpen = open, isMenuOpen = false) }
    }

    fun selectContribution(day: ContributionDay?) {
        _uiState.update { it.copy(selectedContribution = day) }
    }

    fun toggleServiceExpanded(index: String) {
        _uiState.update { current ->
            current.copy(expandedServiceIndex = if (current.expandedServiceIndex == index) null else index)
        }
    }

    fun saveCustomization(
        brandWord: String,
        fullName: String,
        role: String,
        location: String,
        availability: String,
        email: String,
        githubHandle: String,
        bio: String,
        accentPreset: AccentPreset,
    ) {
        viewModelScope.launch {
            repository.saveOverrides(
                PortfolioOverrides(
                    brandWord = brandWord,
                    fullName = fullName,
                    role = role,
                    location = location,
                    availability = availability,
                    email = email,
                    githubHandle = githubHandle,
                    bio = bio,
                    accentPreset = accentPreset,
                ),
            )
            _uiState.update { it.copy(isCustomizeOpen = false) }
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            repository.clearOverrides()
            _uiState.update { it.copy(isCustomizeOpen = false) }
        }
    }
}
