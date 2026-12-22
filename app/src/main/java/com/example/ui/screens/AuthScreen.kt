package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.components.ShreyankLogoMark
import com.example.ui.components.TvActionButton
import com.example.ui.components.TvLiveDot
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.OnEmeraldPrimary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvSurfaceFocused
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun AuthScreen(
    savedProfiles: List<UserProfile>,
    errorMessage: String?,
    isBusy: Boolean,
    onSignIn: (username: String, password: String) -> Unit,
    onRegister: (displayName: String, username: String, password: String) -> Unit,
    onContinueGuest: () -> Unit,
    onClearError: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian)
    ) {
        // Full-bleed broadcast lightwave backdrop
        Image(
            painter = painterResource(id = R.drawable.img_tv_hero_bg_1797965216647),
            contentDescription = stringResource(R.string.cd_hero_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            TvObsidian.copy(alpha = 0.94f),
                            TvObsidian.copy(alpha = 0.78f),
                            TvObsidian.copy(alpha = 0.52f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            TvObsidian.copy(alpha = 0.45f),
                            Color.Transparent,
                            TvObsidian.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            val isWideTv = maxWidth >= 800.dp

            if (isWideTv) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 48.dp, vertical = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(48.dp)
                ) {
                    // Left Hero Branding Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        BrandPitchHeader(isWide = true)

                        if (savedProfiles.isNotEmpty()) {
                            Spacer(Modifier.height(28.dp))
                            Text(
                                text = "SAVED PROFILES",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                letterSpacing = 1.4.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                savedProfiles.take(3).forEach { profile ->
                                    SavedProfileChip(
                                        profile = profile,
                                        onClick = {
                                            isRegisterMode = false
                                            username = profile.username
                                            onClearError()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Right Auth Card
                    AuthFormCard(
                        isRegisterMode = isRegisterMode,
                        displayName = displayName,
                        username = username,
                        password = password,
                        passwordVisible = passwordVisible,
                        errorMessage = errorMessage,
                        isBusy = isBusy,
                        onToggleMode = {
                            isRegisterMode = it
                            onClearError()
                        },
                        onDisplayNameChange = { displayName = it },
                        onUsernameChange = { username = it },
                        onPasswordChange = { password = it },
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        onSubmit = {
                            if (isRegisterMode) onRegister(displayName, username, password)
                            else onSignIn(username, password)
                        },
                        onContinueGuest = onContinueGuest,
                        modifier = Modifier
                            .widthIn(max = 430.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BrandPitchHeader(isWide = false)
                    Spacer(Modifier.height(22.dp))
                    AuthFormCard(
                        isRegisterMode = isRegisterMode,
                        displayName = displayName,
                        username = username,
                        password = password,
                        passwordVisible = passwordVisible,
                        errorMessage = errorMessage,
                        isBusy = isBusy,
                        onToggleMode = {
                            isRegisterMode = it
                            onClearError()
                        },
                        onDisplayNameChange = { displayName = it },
                        onUsernameChange = { username = it },
                        onPasswordChange = { password = it },
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        onSubmit = {
                            if (isRegisterMode) onRegister(displayName, username, password)
                            else onSignIn(username, password)
                        },
                        onContinueGuest = onContinueGuest,
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                    )
                    if (savedProfiles.isNotEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "Tap a saved profile to prefill username",
                            style = MaterialTheme.typography.labelMedium,
                            color = TvTextMuted
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            savedProfiles.take(3).forEach { profile ->
                                SavedProfileChip(
                                    profile = profile,
                                    onClick = {
                                        isRegisterMode = false
                                        username = profile.username
                                        onClearError()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandPitchHeader(isWide: Boolean) {
    Column(
        horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally
    ) {
        ShreyankLogoMark(iconSize = if (isWide) 64.dp else 52.dp)
        Spacer(Modifier.height(if (isWide) 24.dp else 14.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(EmeraldContainer.copy(alpha = 0.85f))
                .border(1.dp, EmeraldPrimary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvLiveDot()
            Text(
                text = "TCL Smart TV • iptv-org Live",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldBright
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isWide) "Global Live TV.\nBuilt for Your Remote." else "Live TV for Your Remote",
            style = if (isWide) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displaySmall,
            color = TvTextPrimary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Stream thousands of free public channels from iptv-org with smooth D-pad navigation, adaptive grids, and personal favorites.",
            style = MaterialTheme.typography.bodyLarge,
            color = TvTextSecondary
        )
    }
}

@Composable
private fun AuthFormCard(
    isRegisterMode: Boolean,
    displayName: String,
    username: String,
    password: String,
    passwordVisible: Boolean,
    errorMessage: String?,
    isBusy: Boolean,
    onToggleMode: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
    onContinueGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = TvSurfaceCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
        shadowElevation = 24.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Sign In / Create Account segmented toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TvObsidian)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModePill(
                    text = stringResource(R.string.sign_in),
                    selected = !isRegisterMode,
                    onClick = { onToggleMode(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_signin")
                )
                ModePill(
                    text = stringResource(R.string.create_account),
                    selected = isRegisterMode,
                    onClick = { onToggleMode(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_register")
                )
            }

            Spacer(Modifier.height(20.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = TvSurfaceBorder,
                focusedTextColor = TvTextPrimary,
                unfocusedTextColor = TvTextPrimary,
                cursorColor = EmeraldPrimary,
                focusedLabelColor = EmeraldPrimary,
                unfocusedLabelColor = TvTextSecondary,
                focusedLeadingIconColor = EmeraldPrimary,
                unfocusedLeadingIconColor = TvTextMuted,
                focusedContainerColor = TvObsidian.copy(alpha = 0.6f),
                unfocusedContainerColor = TvObsidian.copy(alpha = 0.45f)
            )

            AnimatedVisibility(visible = isRegisterMode) {
                Column {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = onDisplayNameChange,
                        label = { Text("Display Name") },
                        leadingIcon = { Icon(Icons.Filled.Tv, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_display_name_input")
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }

            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                label = { Text("Username") },
                leadingIcon = { Icon(Icons.Filled.PersonOutline, contentDescription = null) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_username_input")
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password or TV PIN (4+ chars)") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisible) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password visibility",
                            tint = TvTextSecondary
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_password_input")
            )

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = ErrorContainerDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRose,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (isBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = EmeraldPrimary,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                }
            } else {
                TvActionButton(
                    text = if (isRegisterMode) stringResource(R.string.create_account) else stringResource(R.string.sign_in),
                    icon = Icons.Filled.PlayCircle,
                    filled = true,
                    onClick = onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_submit_button")
                )
            }

            Spacer(Modifier.height(10.dp))

            TvActionButton(
                text = stringResource(R.string.continue_as_guest),
                icon = Icons.Filled.Person,
                filled = false,
                onClick = onContinueGuest,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_guest_button")
            )

            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.auth_local_notice),
                style = MaterialTheme.typography.bodySmall,
                color = TvTextMuted
            )
        }
    }
}

@Composable
private fun ModePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(48.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = when {
            selected -> EmeraldPrimary
            focused -> TvSurfaceFocused
            else -> Color.Transparent
        },
        border = if (focused && !selected) BorderStroke(1.5.dp, EmeraldPrimary) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) OnEmeraldPrimary else TvTextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SavedProfileChip(
    profile: UserProfile,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (focused) EmeraldContainer else TvSurfaceElevated.copy(alpha = 0.85f),
        border = BorderStroke(if (focused) 2.dp else 1.dp, if (focused) EmeraldPrimary else TvSurfaceBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.displayName.take(1).uppercase(),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = OnEmeraldPrimary,
                    fontSize = 14.sp
                )
            }
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = TvTextPrimary
            )
        }
    }
}
