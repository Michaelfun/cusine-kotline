package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.UserProfile
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateDietary: (Set<String>) -> Unit,
    onSignOut: () -> Unit
) {
    var showProfileSheet by remember { mutableStateOf(false) }
    var showDietSheet by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .obsidianCard(cornerRadius = 21.dp, fillColor = SmokedCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Go back",
                        tint = IvoryInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text("Settings", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp), color = PureWhite)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrandLogoMark(size = 56.dp)
                    Text("Cuisine", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Text("Refine your culinary experience", style = MaterialTheme.typography.bodySmall, color = StoneMuted)
                }
            }

            item {
                StaggeredEntrance(0) {
                    SettingRowCard(
                        icon = Icons.Rounded.Person,
                        title = "Profile Settings",
                        subtitle = "Update your name & kitchen bio",
                        onClick = { showProfileSheet = true }
                    )
                }
            }
            item {
                StaggeredEntrance(1) {
                    SettingRowCard(
                        icon = Icons.Rounded.Eco,
                        title = "Dietary Preferences",
                        subtitle = userProfile.dietaryPreferences.joinToString(", ").ifBlank { "Tap to customize" },
                        onClick = { showDietSheet = true }
                    )
                }
            }
            item {
                StaggeredEntrance(2) {
                    SettingRowCard(
                        icon = Icons.Rounded.CreditCard,
                        title = "Cuisine Plan",
                        subtitle = "Free · Offline recipes & Chef AI",
                        onClick = { activeDialog = "plan" }
                    )
                }
            }
            item {
                StaggeredEntrance(3) {
                    SettingRowCard(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help & Support",
                        subtitle = "Cooking tips & troubleshooting",
                        onClick = { activeDialog = "help" }
                    )
                }
            }
            item {
                StaggeredEntrance(4) {
                    SettingRowCard(
                        icon = Icons.Rounded.Info,
                        title = "About",
                        subtitle = "Version 2.4.0 — Obsidian & Ember",
                        onClick = { activeDialog = "about" }
                    )
                }
            }

            item {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .obsidianCard(cornerRadius = 50.dp, fillColor = SmokedCard, borderColor = ErrorCrimson.copy(alpha = 0.4f))
                        .bouncyClickable(pressedScale = 0.96f, onClick = onSignOut)
                        .testTag("settings_signout_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = ErrorCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Sign Out", style = MaterialTheme.typography.titleSmall, color = ErrorCrimson)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showProfileSheet) {
        var name by remember { mutableStateOf(userProfile.name) }
        var bio by remember { mutableStateOf(userProfile.bio) }
        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = PureWhite,
            unfocusedTextColor = IvoryInk,
            focusedBorderColor = Ember,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = Ember,
            unfocusedLabelColor = StoneMuted,
            cursorColor = Ember
        )
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            containerColor = SmokedCard,
            contentColor = IvoryInk,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Edit Profile", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Chef Name") },
                    singleLine = true,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Kitchen Bio") },
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Ember)
                        .bouncyClickable {
                            onUpdateProfile(name, bio)
                            showProfileSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (showDietSheet) {
        var tempTags by remember { mutableStateOf(userProfile.dietaryPreferences) }
        ModalBottomSheet(
            onDismissRequest = { showDietSheet = false },
            containerColor = SmokedCard,
            contentColor = IvoryInk,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Dietary Preferences", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuisineCatalogMeta.dietaryOptions.forEach { option ->
                        val active = option in tempTags
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) Ember else GraphiteInset)
                                .border(1.dp, if (active) Ember else HairlineBorder, RoundedCornerShape(50))
                                .bouncyClickable {
                                    tempTags = if (active) tempTags - option else tempTags + option
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = if (active) PureWhite else IvoryInk
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Ember)
                        .bouncyClickable {
                            onUpdateDietary(tempTags)
                            showDietSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Save Preferences", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (activeDialog != null) {
        val (title, body) = when (activeDialog) {
            "plan" -> "Cuisine Free Plan" to "Includes full offline recipe access, weighted pantry ingredient search, step-by-step live timers, and Chef AI."
            "help" -> "Help & Support" to "Use Pantry Search to match dishes with ingredients you have on hand. Need a quick substitution while cooking? Tap Chef AI on any recipe."
            else -> "About Cuisine" to "Cuisine v2.4.0 — Crafted natively in Kotlin & Jetpack Compose with Material 3 Expressive and the Obsidian & Ember design system."
        }
        AlertDialog(
            onDismissRequest = { activeDialog = null },
            containerColor = SmokedCard,
            title = { Text(title, color = PureWhite) },
            text = { Text(body, color = StoneMuted) },
            confirmButton = {
                TextButton(onClick = { activeDialog = null }) {
                    Text("Got it", color = Ember, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianCard(cornerRadius = 20.dp, fillColor = SmokedCard)
            .bouncyClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(EmberSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Ember, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = PureWhite)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StoneMuted, maxLines = 1)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(22.dp))
    }
}
