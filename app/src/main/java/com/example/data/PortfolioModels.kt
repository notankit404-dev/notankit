package com.example.data

import androidx.compose.runtime.Immutable
import com.example.ui.theme.AccentPreset
import kotlin.math.abs

enum class PortfolioSection(val label: String) {
    TOP("Top"),
    ABOUT("About"),
    SERVICES("Services"),
    WORK("Work"),
    GITHUB("GitHub"),
    CONTACT("Contact"),
}

@Immutable
data class ServiceItem(
    val index: String,
    val title: String,
    val summary: String,
    val details: String,
    val tags: List<String>,
)

@Immutable
data class ProjectItem(
    val id: String,
    val index: String,
    val title: String,
    val category: String,
    val year: String,
    val summary: String,
    val overview: String,
    val role: String,
    val stack: List<String>,
    val deliverables: List<String>,
    val liveUrl: String,
    val repoUrl: String,
    val isGhostPlaceholder: Boolean = false,
)

@Immutable
data class StatItem(
    val value: Int,
    val suffix: String,
    val label: String,
    val note: String,
)

@Immutable
data class SocialLinkItem(
    val label: String,
    val handle: String,
    val url: String,
    val copyOnly: Boolean = false,
)

@Immutable
data class ContributionDay(
    val week: Int,
    val day: Int,
    val level: Int,
    val count: Int,
    val label: String,
)

@Immutable
data class PortfolioProfile(
    val brandWord: String,
    val fullName: String,
    val role: String,
    val location: String,
    val availability: String,
    val headlineLine1: String,
    val headlineLine2: String,
    val headlineLine3: String,
    val leadCopy: String,
    val aboutWords: List<String>,
    val aboutHighlightIndices: Set<Int>,
    val email: String,
    val githubHandle: String,
    val githubUrl: String,
    val bio: String,
    val accentPreset: AccentPreset,
    val marqueeRowOne: List<String>,
    val marqueeRowTwo: List<String>,
    val services: List<ServiceItem>,
    val projects: List<ProjectItem>,
    val stats: List<StatItem>,
    val socialLinks: List<SocialLinkItem>,
    val stackChips: List<String>,
    val contributions: List<ContributionDay>,
)

object PortfolioDefaults {
    private val defaultAboutRaw =
        "I craft fast, restrained digital products where typography, motion, and clean engineering move together. No bloat, no noise — just sharp interfaces built for real people."

    private val defaultAboutWords = defaultAboutRaw.split(" ")

    // Highlight key words in the scroll-fill statement with the single accent color
    private val defaultHighlights = defaultAboutWords.mapIndexedNotNull { index, word ->
        val clean = word.lowercase().trim(',', '.', '—')
        if (clean in setOf("fast,", "fast", "typography,", "motion,", "sharp", "real")) index else null
    }.toSet()

    val contributionGrid: List<ContributionDay> = buildContributionGrid()

    private fun buildContributionGrid(): List<ContributionDay> {
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val weeks = 28 // Compact, crisp horizontal wave tailored for handheld screens & tablets
        val list = ArrayList<ContributionDay>(weeks * 7)
        for (w in 0 until weeks) {
            for (d in 0 until 7) {
                val seed = abs((w * 37 + d * 19 + (w * d * 7)) % 17)
                val waveBias = if ((w in 4..8) || (w in 14..19) || (w in 22..26)) 2 else 0
                val raw = (seed + waveBias)
                val level = when {
                    raw < 5 -> 0
                    raw < 9 -> 1
                    raw < 13 -> 2
                    raw < 16 -> 3
                    else -> 4
                }
                val count = when (level) {
                    0 -> 0
                    1 -> 2 + (d % 2)
                    2 -> 4 + (w % 3)
                    3 -> 7 + (d % 4)
                    else -> 12 + (w % 5)
                }
                val month = months[(w * 12 / weeks).coerceIn(0, 11)]
                val dayNum = ((w * 7 + d) % 28) + 1
                list.add(
                    ContributionDay(
                        week = w,
                        day = d,
                        level = level,
                        count = count,
                        label = "$month $dayNum · $count commits (sample)",
                    ),
                )
            }
        }
        return list
    }

    val defaultProfile = PortfolioProfile(
        brandWord = "ankit",
        fullName = "Ankit",
        role = "Developer & Designer",
        location = "Assam, India",
        availability = "Available for projects",
        headlineLine1 = "Building",
        headlineLine2 = "fast, sharp",
        headlineLine3 = "web craft.",
        leadCopy = "Developer & designer from Assam, India. Turning rough ideas into fast, minimal digital experiences with crisp motion and zero clutter.",
        aboutWords = defaultAboutWords,
        aboutHighlightIndices = defaultHighlights,
        email = "hello@yourdomain.com",
        githubHandle = "@ankit-dev",
        githubUrl = "https://github.com/yourusername",
        bio = "Focused on design systems, interactive front-end engineering, and lightweight mobile experiences. Replace this placeholder bio with your own story.",
        accentPreset = AccentPreset.SIGNAL_GREEN,
        marqueeRowOne = listOf(
            "DESIGN SYSTEMS",
            "WEB ENGINEERING",
            "MOTION CRAFT",
            "UI ARCHITECTURE",
        ),
        marqueeRowTwo = listOf(
            "FAST INTERFACES",
            "CLEAN CODE",
            "MOBILE FIRST",
            "TYPOGRAPHY",
        ),
        services = listOf(
            ServiceItem(
                index = "01",
                title = "Interface Design",
                summary = "Editorial layouts, tight typographic hierarchy, and component systems designed for clarity across phone and desktop.",
                details = "Wireframes, high-fidelity UI systems, accessible contrast rules, responsive grids, and interactive handoff specs.",
                tags = listOf("Figma", "Design Systems", "Typography"),
            ),
            ServiceItem(
                index = "02",
                title = "Front-end Builds",
                summary = "Production interfaces engineered for instant load times, smooth scrolling, and responsive precision without bloat.",
                details = "Semantic markup, fluid clamp-scaled typography, zero horizontal overflow, clean state handling, and keyboard accessibility.",
                tags = listOf("HTML/CSS", "TypeScript", "React", "Compose"),
            ),
            ServiceItem(
                index = "03",
                title = "Interaction & Motion",
                summary = "Restrained kinetic feedback: masked headlines, scroll-linked reveals, tactile buttons, and reduced-motion fallbacks.",
                details = "Custom easing curves, staggered wave reveals, press-state wipes, and graceful degradation when reduced motion is preferred.",
                tags = listOf("Motion", "60fps", "Reduced Motion"),
            ),
            ServiceItem(
                index = "04",
                title = "Performance Audits",
                summary = "Trimming heavy assets, fixing layout shifts, and tightening typography and spacing across real mobile viewports.",
                details = "Core Web Vitals tuning, bundle cleanup, responsive testing at 390px / 768px / 1440px, and accessibility checks.",
                tags = listOf("Audits", "Accessibility", "Speed"),
            ),
        ),
        projects = listOf(
            ProjectItem(
                id = "project-01",
                index = "01",
                title = "Project One",
                category = "Web App · Placeholder",
                year = "2026",
                summary = "Replace with your flagship case study — what problem you solved and why it matters.",
                overview = "This is an editable placeholder case study card. Swap in your real project title, short narrative, tech stack, and links using your actual launch metrics.",
                role = "Design & Development",
                stack = listOf("TypeScript", "CSS", "Design System"),
                deliverables = listOf("UI Architecture", "Responsive Build", "Motion Polish"),
                liveUrl = "https://example.com/project-one",
                repoUrl = "https://github.com/yourusername/project-one",
            ),
            ProjectItem(
                id = "project-02",
                index = "02",
                title = "Project Two",
                category = "Design System · Placeholder",
                year = "2026",
                summary = "Modular token library and dark-mode UI kit built for speed and consistency.",
                overview = "Describe how you unified spacing, typography, and component states across web or Android. Replace the placeholder links below with your repository or live demo.",
                role = "Lead Designer",
                stack = listOf("Figma", "JetBrains Mono", "Inter Tight"),
                deliverables = listOf("Color Tokens", "Type Scale", "Component Docs"),
                liveUrl = "https://example.com/project-two",
                repoUrl = "https://github.com/yourusername/project-two",
            ),
            ProjectItem(
                id = "project-03",
                index = "03",
                title = "Project Three",
                category = "Mobile · Placeholder",
                year = "2025",
                summary = "Lightweight native experience with edge-to-edge layout and tactile controls.",
                overview = "Highlight your mobile architecture, offline-first polish, or performance wins. Remember to keep every claim honest and verifiable.",
                role = "Android & UI Engineer",
                stack = listOf("Kotlin", "Jetpack Compose", "Material 3"),
                deliverables = listOf("Edge-to-Edge UI", "Local Storage", "Custom Motion"),
                liveUrl = "https://example.com/project-three",
                repoUrl = "https://github.com/yourusername/project-three",
            ),
            ProjectItem(
                id = "project-ghost",
                index = "04",
                title = "Your project",
                category = "Open slot",
                year = "Next",
                summary = "Have a sharp idea in mind? Let's design and ship it together.",
                overview = "Use this slot to invite collaborators, clients, or showcase an upcoming experiment. Tap Get in touch to open the contact section.",
                role = "Collaboration",
                stack = listOf("Concept", "Prototype", "Launch"),
                deliverables = listOf("Discovery", "Execution", "Support"),
                liveUrl = "",
                repoUrl = "",
                isGhostPlaceholder = true,
            ),
        ),
        stats = listOf(
            StatItem(value = 12, suffix = "+", label = "PROJECTS", note = "Placeholder count"),
            StatItem(value = 3, suffix = "+", label = "YEARS", note = "Placeholder count"),
            StatItem(value = 100, suffix = "%", label = "RESPONSIVE", note = "Phone to desktop"),
            StatItem(value = 24, suffix = "h", label = "REPLY GOAL", note = "Editable metric"),
        ),
        socialLinks = listOf(
            SocialLinkItem(
                label = "GitHub",
                handle = "@yourusername",
                url = "https://github.com/yourusername",
            ),
            SocialLinkItem(
                label = "X / Twitter",
                handle = "@yourusername",
                url = "https://x.com/yourusername",
            ),
            SocialLinkItem(
                label = "LinkedIn",
                handle = "in/yourusername",
                url = "https://linkedin.com/in/yourusername",
            ),
            SocialLinkItem(
                label = "Email",
                handle = "hello@yourdomain.com",
                url = "mailto:hello@yourdomain.com",
                copyOnly = true,
            ),
        ),
        stackChips = listOf(
            "Inter Tight",
            "JetBrains Mono",
            "HTML & CSS",
            "TypeScript",
            "React",
            "Kotlin",
            "Jetpack Compose",
            "Figma",
            "Git",
        ),
        contributions = contributionGrid,
    )
}
