package com.example.ui.screens.onboarding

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToSignup: () -> Unit,
    onContinueGuest: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthScaffold(
        headline = "Welcome back",
        subtitle = "Sign in to continue your saved recipes and cooking diary.",
        primaryButtonLabel = "Sign In",
        footerQuestion = "New to Cuisine? ",
        footerAction = "Create account",
        onFooterAction = onNavigateToSignup,
        onPrimaryClick = { onLoginSuccess(email) },
        onGuestClick = onContinueGuest,
        primaryTag = "login_submit_button"
    ) {
        CalmInputField(
            label = "Email",
            placeholder = "you@example.com",
            value = email,
            onValueChange = { email = it },
            icon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            testTag = "login_email_input"
        )
        Spacer(Modifier.height(14.dp))
        CalmInputField(
            label = "Password",
            placeholder = "Required",
            value = password,
            onValueChange = { password = it },
            icon = Icons.Outlined.Lock,
            isPassword = true,
            testTag = "login_password_input"
        )
    }
}

@Composable
fun SignupScreen(
    onSignupSuccess: (name: String, email: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onContinueGuest: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthScaffold(
        headline = "Create your kitchen",
        subtitle = "A calmer, smarter space for everything you love to cook.",
        primaryButtonLabel = "Create Account",
        footerQuestion = "Already have an account? ",
        footerAction = "Sign in",
        onFooterAction = onNavigateToLogin,
        onPrimaryClick = { onSignupSuccess(name, email) },
        onGuestClick = onContinueGuest,
        primaryTag = "signup_submit_button"
    ) {
        CalmInputField(
            label = "Full Name",
            placeholder = "Your name",
            value = name,
            onValueChange = { name = it },
            icon = Icons.Outlined.Person,
            testTag = "signup_name_input"
        )
        Spacer(Modifier.height(14.dp))
        CalmInputField(
            label = "Email",
            placeholder = "you@example.com",
            value = email,
            onValueChange = { email = it },
            icon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            testTag = "signup_email_input"
        )
        Spacer(Modifier.height(14.dp))
        CalmInputField(
            label = "Password",
            placeholder = "Choose a password",
            value = password,
            onValueChange = { password = it },
            icon = Icons.Outlined.Lock,
            isPassword = true,
            testTag = "signup_password_input"
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Stored securely on your device for instant offline access.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
private fun AuthScaffold(
    headline: String,
    subtitle: String,
    primaryButtonLabel: String,
    footerQuestion: String,
    footerAction: String,
    primaryTag: String,
    onFooterAction: () -> Unit,
    onPrimaryClick: () -> Unit,
    onGuestClick: () -> Unit,
    formContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(28.dp))
        BrandLogoMark(size = 72.dp)
        Spacer(Modifier.height(24.dp))

        Text(
            text = headline,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 30.sp,
                letterSpacing = (-0.5).sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            formContent()
        }

        Spacer(Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                .background(AccentAmber)
                .bouncyClickable(pressedScale = 0.97f, onClick = onPrimaryClick)
                .testTag(primaryTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = primaryButtonLabel,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = OnAccent
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 0.5.dp,
                color = SeparatorWarm
            )
            Text(
                text = "  or  ",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = TextSecondary
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 0.5.dp,
                color = SeparatorWarm
            )
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                .background(CardSurface)
                .bouncyClickable(pressedScale = 0.97f, onClick = onGuestClick)
                .testTag("continue_guest_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Continue to Kitchen",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary
            )
        }

        Spacer(Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = footerQuestion,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = TextSecondary
            )
            TextButton(
                onClick = onFooterAction,
                modifier = Modifier.heightIn(min = CuisineTokens.TouchTargetMin)
            ) {
                Text(
                    text = footerAction,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = AccentAmber
                )
            }
        }
    }
}

@Composable
private fun CalmInputField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = TextSecondary,
            modifier = Modifier.padding(start = 6.dp, bottom = 7.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                .background(SheetSurface)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = TextSecondary.copy(alpha = 0.7f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = TextPrimary,
                        fontSize = 16.sp
                    ),
                    cursorBrush = SolidColor(AccentAmber),
                    visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
        }
    }
}
