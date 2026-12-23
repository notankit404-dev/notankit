package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PortfolioProfile
import com.example.data.ProjectItem
import com.example.ui.components.PillButton
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailSheet(
    project: ProjectItem,
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = StudioTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.ink2,
        contentColor = colors.text,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.line),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${project.index} / ${project.category} · ${project.year}",
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.accent),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("project_sheet_close"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.sheet_close),
                        tint = colors.muted,
                    )
                }
            }

            Text(
                text = project.title,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 40.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-2.0).sp,
                    color = colors.text,
                ),
            )

            Text(
                text = project.overview,
                style = MaterialTheme.typography.bodyLarge.copy(color = colors.textSecondary),
            )

            HorizontalDivider(color = colors.line)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ROLE",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                    )
                    Text(
                        text = project.role,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "YEAR",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                    )
                    Text(
                        text = project.year,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "DELIVERABLES",
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    project.deliverables.forEach { item ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, colors.line, RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "STACK",
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    project.stack.forEach { tech ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.ink3)
                                .border(1.dp, colors.line, RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = tech,
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.accent),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (project.liveUrl.isNotBlank()) {
                    PillButton(
                        text = "Live preview",
                        onClick = { onOpenUrl(project.liveUrl) },
                        filled = true,
                        modifier = Modifier.weight(1f),
                        testTag = "project_sheet_live_button",
                    )
                }
                if (project.repoUrl.isNotBlank()) {
                    PillButton(
                        text = "Source",
                        onClick = { onOpenUrl(project.repoUrl) },
                        modifier = Modifier.weight(1f),
                        testTag = "project_sheet_repo_button",
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizePortfolioSheet(
    profile: PortfolioProfile,
    onDismiss: () -> Unit,
    onSave: (
        brandWord: String,
        fullName: String,
        role: String,
        location: String,
        availability: String,
        email: String,
        githubHandle: String,
        bio: String,
        accentPreset: AccentPreset,
    ) -> Unit,
    onReset: () -> Unit,
) {
    val colors = StudioTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var brandWord by remember(profile) { mutableStateOf(profile.brandWord) }
    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var role by remember(profile) { mutableStateOf(profile.role) }
    var location by remember(profile) { mutableStateOf(profile.location) }
    var availability by remember(profile) { mutableStateOf(profile.availability) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var githubHandle by remember(profile) { mutableStateOf(profile.githubHandle) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var accentPreset by remember(profile) { mutableStateOf(profile.accentPreset) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.line,
        focusedTextColor = colors.text,
        unfocusedTextColor = colors.text,
        focusedLabelColor = colors.accent,
        unfocusedLabelColor = colors.muted,
        cursorColor = colors.accent,
        focusedContainerColor = colors.ink,
        unfocusedContainerColor = colors.ink,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.ink2,
        contentColor = colors.text,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.line),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.customize_title),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            color = colors.text,
                        ),
                    )
                    Text(
                        text = stringResource(R.string.customize_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("customize_sheet_close"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.sheet_close),
                        tint = colors.muted,
                    )
                }
            }

            // Accent theme selector: Signal Green (#2EE57A) vs optional Lime (#B9FF3C)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACCENT PALETTE",
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = accentPreset == preset
                        val swatch = if (preset == AccentPreset.SIGNAL_GREEN) SignalGreen else LimeAccent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.ink,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) swatch else colors.line,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { accentPreset = preset }
                                .testTag("accent_preset_${preset.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch),
                                )
                                Column {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.text,
                                        ),
                                    )
                                    Text(
                                        text = preset.hexLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = brandWord,
                onValueChange = { brandWord = it },
                label = { Text("Logo word") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("customize_brand_input"),
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Display name") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("customize_name_input"),
            )
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text("Role") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = availability,
                onValueChange = { availability = it },
                label = { Text("Status line") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = githubHandle,
                onValueChange = { githubHandle = it },
                label = { Text("GitHub handle") },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Short bio") },
                minLines = 3,
                maxLines = 4,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PillButton(
                    text = stringResource(R.string.customize_reset),
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    testTag = "customize_reset_button",
                )
                PillButton(
                    text = stringResource(R.string.customize_save),
                    onClick = {
                        onSave(
                            brandWord,
                            fullName,
                            role,
                            location,
                            availability,
                            email,
                            githubHandle,
                            bio,
                            accentPreset,
                        )
                    },
                    filled = true,
                    modifier = Modifier.weight(1f),
                    testTag = "customize_save_button",
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
