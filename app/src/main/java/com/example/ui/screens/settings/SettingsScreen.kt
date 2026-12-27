package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.UserProfile
import com.example.ui.components.CuisineModalSheet
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Warm light Settings screen on #F5EDE4:
 * - Soft back button and large bold title
 * - Grouped inset cards (#FBF7EE) with subtle hairline separators
 * - Slide-up sheets on #EFE6DA honoring Reduce Motion
 * - Single terracotta accent (#C2461F with white text)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateDietary: (Set<String>) -> Unit,
    onReplaySetup: () -> Unit
) {
    var showProfileSheet by remember { mutableStateOf(false) }
    var showDietSheet by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .softCard(
                            cornerRadius = 22.dp,
                            fillColor = CardSurface,
                            elevation = 2.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Go back",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = CuisineTokens.ScreenMargin,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(CuisineTokens.SectionGap)
        ) {
            // Group 1: Preferences
            item {
                StaggeredEntrance(index = 0, onceKey = "settings_group_account") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Account",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .softCard(
                                    cornerRadius = CuisineTokens.RadiusCard,
                                    fillColor = CardSurface,
                                    elevation = CuisineTokens.ShadowCard
                                )
                        ) {
                            SettingsGroupRow(
                                icon = Icons.Outlined.Person,
                                title = "Profile",
                                subtitle = userProfile.name.ifBlank { "Guest Chef · Tap to add your name" },
                                onClick = { showProfileSheet = true }
                            )
                            SettingsInsetDivider()
                            SettingsGroupRow(
                                icon = Icons.Outlined.Eco,
                                title = "Dietary Preferences",
                                subtitle = userProfile.dietaryPreferences.joinToString(", ").ifBlank { "None selected" },
                                onClick = { showDietSheet = true }
                            )
                            SettingsInsetDivider()
                            SettingsGroupRow(
                                icon = Icons.Outlined.CreditCard,
                                title = "Plan",
                                subtitle = "Free · Guest mode (stored on device)",
                                onClick = { activeDialog = "plan" }
                            )
                        }
                    }
                }
            }

            // Group 2: Support & Info
            item {
                StaggeredEntrance(index = 1, onceKey = "settings_group_about") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Support",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .softCard(
                                    cornerRadius = CuisineTokens.RadiusCard,
                                    fillColor = CardSurface,
                                    elevation = CuisineTokens.ShadowCard
                                )
                        ) {
                            SettingsGroupRow(
                                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                title = "Help & Support",
                                subtitle = "Tips & troubleshooting",
                                onClick = { activeDialog = "help" }
                            )
                            SettingsInsetDivider()
                            SettingsGroupRow(
                                icon = Icons.Outlined.Info,
                                title = "About",
                                subtitle = "Cuisine v2.4.0",
                                onClick = { activeDialog = "about" }
                            )
                        }
                    }
                }
            }

            // Replay Onboarding Setup (Guest Mode)
            item {
                StaggeredEntrance(index = 2, onceKey = "settings_replay_setup") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .softCard(
                                cornerRadius = CuisineTokens.RadiusCard,
                                fillColor = CardSurface,
                                elevation = CuisineTokens.ShadowCard
                            )
                            .bouncyClickable(pressedScale = 0.97f, onClick = onReplaySetup)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("settings_replay_setup_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = AccentText,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Replay Setup",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = AccentText
                        )
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        var name by remember { mutableStateOf(userProfile.name) }
        var bio by remember { mutableStateOf(userProfile.bio) }
        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedBorderColor = AccentAmber,
            unfocusedBorderColor = SeparatorWarm,
            focusedLabelColor = AccentAmber,
            unfocusedLabelColor = TextSecondary,
            cursorColor = AccentAmber
        )

        CuisineModalSheet(
            visible = true,
            onDismiss = { showProfileSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(CuisineTokens.RadiusInner),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    colors = textFieldColors,
                    shape = RoundedCornerShape(CuisineTokens.RadiusInner),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(AccentAmber)
                        .bouncyClickable(pressedScale = 0.96f) {
                            onUpdateProfile(name, bio)
                            showProfileSheet = false
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Changes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                }
            }
        }
    }

    if (showDietSheet) {
        var tempTags by remember { mutableStateOf(userProfile.dietaryPreferences) }

        CuisineModalSheet(
            visible = true,
            onDismiss = { showDietSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Dietary Preferences",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuisineCatalogMeta.dietaryOptions.forEach { option ->
                        val active = option in tempTags
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(if (active) AccentAmber else CardSurface)
                                .bouncyClickable(pressedScale = 0.95f) {
                                    tempTags = if (active) tempTags - option else tempTags + option
                                }
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) OnAccent else TextPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(AccentAmber)
                        .bouncyClickable(pressedScale = 0.96f) {
                            onUpdateDietary(tempTags)
                            showDietSheet = false
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                }
            }
        }
    }

    if (activeDialog != null) {
        val (title, body) = when (activeDialog) {
            "plan" -> "Guest Mode (Free)" to "Your recipes, pantry, cooking diary, and preferences are stored on this device with no account required. When you use Chef AI or generate an AI recipe from Pantry, your prompt and relevant preferences are sent to Google Gemini via Firebase AI Logic."
            "help" -> "Help & Support" to "Use Pantry to match dishes with ingredients you have on hand. Need a quick substitution while cooking? Tap Chef AI on any recipe."
            else -> "About Cuisine" to "Cuisine v2.4.0 — Native Kotlin & Jetpack Compose."
        }
        AlertDialog(
            onDismissRequest = { activeDialog = null },
            containerColor = SheetSurface,
            title = { Text(title, color = TextPrimary) },
            text = { Text(body, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { activeDialog = null }) {
                    Text("Done", color = AccentText, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .bouncyClickable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AccentAmber,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsInsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp),
        thickness = 0.5.dp,
        color = SeparatorWarm
    )
}
