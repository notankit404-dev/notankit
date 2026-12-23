package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PortfolioSection
import com.example.data.SocialLinkItem
import com.example.ui.components.FullScreenMenuOverlay
import com.example.ui.components.PreloaderOverlay
import com.example.ui.components.StudioTopBar
import com.example.ui.components.rememberReducedMotion
import com.example.ui.sections.AboutScrollFillSection
import com.example.ui.sections.ContactAndFooterSection
import com.example.ui.sections.GitHubSection
import com.example.ui.sections.HeroSection
import com.example.ui.sections.MarqueeSection
import com.example.ui.sections.ServicesSection
import com.example.ui.sections.StatsSection
import com.example.ui.sections.WorkSection
import com.example.ui.sheets.CustomizePortfolioSheet
import com.example.ui.sheets.ProjectDetailSheet
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.PortfolioUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun PortfolioScreen(
    uiState: PortfolioUiState,
    onPreloaderFinish: () -> Unit,
    onMenuToggle: (Boolean) -> Unit,
    onSelectProject: (com.example.data.ProjectItem?) -> Unit,
    onCustomizeOpen: (Boolean) -> Unit,
    onSelectContribution: (com.example.data.ContributionDay?) -> Unit,
    onToggleService: (String) -> Unit,
    onSaveCustomization: (
        brandWord: String,
        fullName: String,
        role: String,
        location: String,
        availability: String,
        email: String,
        githubHandle: String,
        bio: String,
        accentPreset: com.example.ui.theme.AccentPreset,
    ) -> Unit,
    onResetCustomization: () -> Unit,
) {
    val colors = StudioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val reducedMotion = rememberReducedMotion()
    val density = LocalDensity.current

    val sectionOffsets = remember { mutableStateMapOf<PortfolioSection, Int>() }
    var aboutHeightPx by remember { mutableIntStateOf(600) }
    var statsTriggered by remember { mutableStateOf(reducedMotion) }
    var graphTriggered by remember { mutableStateOf(reducedMotion) }
    var navVisible by remember { mutableStateOf(true) }

    // Close menu overlay on system Back press
    BackHandler(enabled = uiState.isMenuOpen) {
        onMenuToggle(false)
    }

    // Hide nav while scrolling down, reveal on scroll up or near top
    LaunchedEffect(scrollState) {
        var previous = 0
        snapshotFlow { scrollState.value }
            .distinctUntilChanged()
            .collect { current ->
                if (current <= 96) {
                    navVisible = true
                } else if (current - previous > 10) {
                    navVisible = false
                } else if (previous - current > 6) {
                    navVisible = true
                }
                previous = current
            }
    }

    val scrollProgress by remember {
        derivedStateOf {
            val max = scrollState.maxValue
            if (max <= 0) 0f else (scrollState.value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        }
    }

    fun showToast(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun copyEmail() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("email", uiState.profile.email))
        showToast(context.getString(R.string.email_copied))
    }

    fun openExternalUrl(url: String) {
        if (url.isBlank()) return
        if (url.contains("example.com") || url.contains("yourusername") || url.contains("yourdomain.com")) {
            showToast("Placeholder link: $url — update it in Customize or PortfolioModels.kt")
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("No app found to open $url")
        }
    }

    fun openEmailClient() {
        val email = uiState.profile.email
        if (email.contains("yourdomain.com")) {
            copyEmail()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
            context.startActivity(intent)
        } catch (_: Exception) {
            copyEmail()
        }
    }

    fun handleSocialClick(link: SocialLinkItem) {
        if (link.copyOnly) {
            copyEmail()
        } else {
            openExternalUrl(link.url)
        }
    }

    fun scrollToSection(section: PortfolioSection) {
        val target = when (section) {
            PortfolioSection.TOP -> 0
            else -> (sectionOffsets[section] ?: 0) - with(density) { 24.dp.roundToPx() }
        }.coerceAtLeast(0)
        scope.launch {
            scrollState.animateScrollTo(target)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ink),
    ) {
        val isExpanded = maxWidth >= 768.dp
        val viewportHeightPx = with(density) { maxHeight.roundToPx() }

        // Compute scroll-fill word illumination for the About statement
        val aboutRevealFraction by remember(viewportHeightPx, aboutHeightPx) {
            derivedStateOf {
                if (reducedMotion) {
                    1f
                } else {
                    val aboutTop = sectionOffsets[PortfolioSection.ABOUT] ?: 0
                    val start = (aboutTop - viewportHeightPx * 0.78f)
                    val end = (aboutTop + aboutHeightPx * 0.42f - viewportHeightPx * 0.40f)
                    val span = (end - start).coerceAtLeast(180f)
                    ((scrollState.value.toFloat() - start) / span).coerceIn(0f, 1f)
                }
            }
        }

        // Trigger stats count-up & contribution wave graph when scrolled into view
        LaunchedEffect(scrollState, viewportHeightPx) {
            snapshotFlow { scrollState.value }.collect { scrollY ->
                val statsY = sectionOffsets[PortfolioSection.WORK]
                if (!statsTriggered && statsY != null && scrollY + viewportHeightPx * 0.9f > statsY + 420) {
                    statsTriggered = true
                }
                val ghY = sectionOffsets[PortfolioSection.GITHUB]
                if (!graphTriggered && ghY != null && scrollY + viewportHeightPx * 0.85f > ghY) {
                    graphTriggered = true
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeroSection(
                profile = uiState.profile,
                ready = uiState.isPreloaderDone,
                reducedMotion = reducedMotion,
                isExpanded = isExpanded,
                onViewWorkClick = { scrollToSection(PortfolioSection.WORK) },
                onContactClick = { scrollToSection(PortfolioSection.CONTACT) },
                onExploreClick = { scrollToSection(PortfolioSection.ABOUT) },
            )

            MarqueeSection(
                rowOne = uiState.profile.marqueeRowOne,
                rowTwo = uiState.profile.marqueeRowTwo,
                reducedMotion = reducedMotion,
                isExpanded = isExpanded,
            )

            AboutScrollFillSection(
                profile = uiState.profile,
                revealFraction = aboutRevealFraction,
                reducedMotion = reducedMotion,
                isExpanded = isExpanded,
                modifier = Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[PortfolioSection.ABOUT] = coords.positionInParent().y.toInt()
                    aboutHeightPx = coords.size.height
                },
            )

            ServicesSection(
                services = uiState.profile.services,
                expandedIndex = uiState.expandedServiceIndex,
                onToggleService = onToggleService,
                isExpanded = isExpanded,
                modifier = Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[PortfolioSection.SERVICES] = coords.positionInParent().y.toInt()
                },
            )

            WorkSection(
                projects = uiState.profile.projects,
                isExpanded = isExpanded,
                onProjectClick = { onSelectProject(it) },
                onGhostClick = { scrollToSection(PortfolioSection.CONTACT) },
                modifier = Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[PortfolioSection.WORK] = coords.positionInParent().y.toInt()
                },
            )

            StatsSection(
                stats = uiState.profile.stats,
                isVisible = statsTriggered || uiState.isPreloaderDone && scrollProgress > 0.38f,
                reducedMotion = reducedMotion,
                isExpanded = isExpanded,
            )

            GitHubSection(
                profile = uiState.profile,
                selectedContribution = uiState.selectedContribution,
                graphVisible = graphTriggered || scrollProgress > 0.56f,
                reducedMotion = reducedMotion,
                isExpanded = isExpanded,
                onSelectContribution = { onSelectContribution(it) },
                onSocialClick = ::handleSocialClick,
                modifier = Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[PortfolioSection.GITHUB] = coords.positionInParent().y.toInt()
                },
            )

            ContactAndFooterSection(
                profile = uiState.profile,
                isExpanded = isExpanded,
                onSendEmailClick = ::openEmailClient,
                onCopyEmailClick = ::copyEmail,
                onCustomizeClick = { onCustomizeOpen(true) },
                onBackToTopClick = { scrollToSection(PortfolioSection.TOP) },
                modifier = Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[PortfolioSection.CONTACT] = coords.positionInParent().y.toInt()
                },
            )
        }

        // Full-screen clip-reveal menu overlay on compact viewports
        FullScreenMenuOverlay(
            visible = uiState.isMenuOpen,
            location = uiState.profile.location,
            accentHex = uiState.profile.accentPreset.hexLabel,
            onNavigate = ::scrollToSection,
            onCustomizeClick = { onCustomizeOpen(true) },
            onClose = { onMenuToggle(false) },
        )

        // Sticky top header with scroll-hide behavior and hairline green progress indicator
        StudioTopBar(
            brandWord = uiState.profile.brandWord,
            scrollProgress = scrollProgress,
            visible = navVisible,
            isExpanded = isExpanded,
            isMenuOpen = uiState.isMenuOpen,
            onLogoClick = {
                onMenuToggle(false)
                scrollToSection(PortfolioSection.TOP)
            },
            onMenuToggle = { onMenuToggle(!uiState.isMenuOpen) },
            onNavigate = ::scrollToSection,
            onCustomizeClick = { onCustomizeOpen(true) },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        )

        // Snackbar feedback for copy / placeholder link actions
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 28.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colors.ink3,
                contentColor = colors.text,
                shape = RoundedCornerShape(14.dp),
            )
        }

        // 0–100% Preloader overlay that slides upward to reveal the hero
        PreloaderOverlay(
            brandWord = uiState.profile.brandWord,
            reducedMotion = reducedMotion,
            visible = !uiState.isPreloaderDone,
            onComplete = onPreloaderFinish,
        )

        uiState.selectedProject?.let { project ->
            ProjectDetailSheet(
                project = project,
                onDismiss = { onSelectProject(null) },
                onOpenUrl = ::openExternalUrl,
            )
        }

        if (uiState.isCustomizeOpen) {
            CustomizePortfolioSheet(
                profile = uiState.profile,
                onDismiss = { onCustomizeOpen(false) },
                onSave = { brand, name, role, location, avail, email, gh, bio, preset ->
                    onSaveCustomization(brand, name, role, location, avail, email, gh, bio, preset)
                    showToast("Portfolio updated")
                },
                onReset = {
                    onResetCustomization()
                    showToast("Restored default placeholders")
                },
            )
        }
    }
}
