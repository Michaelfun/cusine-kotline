package com.example.ui.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Warm light Welcome screen featuring background3:
 * - Light #F5EDE4 top fade keeps dark status bar icons and wordmark readable
 * - Clear middle reveals the rising steam and skillet from background3
 * - Warm espresso #241C18 bottom fade keeps headline, subtitle, dots, and Skip crisp
 * - Single terracotta accent CTA (#C2461F) with white text
 */
@Composable
fun WelcomeScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_welcome_bg3),
            contentDescription = "Simmering tomato skillet with fresh herbs",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to AppBackground.copy(alpha = 0.94f),
                            0.14f to AppBackground.copy(alpha = 0.72f),
                            0.28f to Color.Transparent,
                            0.60f to Color.Transparent,
                            0.76f to Color(0xCC241C18),
                            0.90f to Color(0xF0241C18),
                            1.0f to Color(0xFF241C18)
                        )
                    )
                )
        )

        // Minimal top wordmark
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BrandLogoMark(size = 34.dp)
            Text(
                text = "Cuisine",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                ),
                color = TextPrimary
            )
        }

        // Bottom content
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.Start
        ) {
            StaggeredEntrance(index = 0, onceKey = "welcome_kicker") {
                Text(
                    text = "Savor every moment",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = AppBackground.copy(alpha = 0.88f)
                )
            }

            Spacer(Modifier.height(8.dp))

            StaggeredEntrance(index = 1, onceKey = "welcome_title") {
                Text(
                    text = "Your personal\ncooking studio.",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        letterSpacing = (-0.6).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnAccent
                )
            }

            Spacer(Modifier.height(10.dp))

            StaggeredEntrance(index = 2, onceKey = "welcome_subtitle") {
                Text(
                    text = "Curated recipes, effortless pantry matching, and thoughtful kitchen guidance.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 23.sp
                    ),
                    color = AppBackground.copy(alpha = 0.82f)
                )
            }

            Spacer(Modifier.height(28.dp))

            StaggeredEntrance(index = 3, onceKey = "welcome_cta") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(AccentAmber)
                        .bouncyClickable(pressedScale = 0.97f, onClick = onNext)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .testTag("welcome_next_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Get Started",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = OnAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Step 1 of 5"
                    },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(AccentAmber)
                    )
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(AppBackground.copy(alpha = 0.45f))
                        )
                    }
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = CuisineTokens.TouchTargetMin)
                        .testTag("welcome_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = AppBackground.copy(alpha = 0.86f)
                    )
                }
            }
        }
    }
}
