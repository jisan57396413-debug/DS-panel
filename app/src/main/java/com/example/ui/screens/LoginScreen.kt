package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AutoFixHigh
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SimDemoBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    initialCallsign: String,
    loginError: String?,
    onSignIn: (callsign: String, accessKey: String, asGuest: Boolean) -> Unit
) {
    var callsign by rememberSaveable { mutableStateOf("") }
    var accessKey by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.launcher_icon_emblem_1797395657584),
                contentDescription = "Crimson HUD Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(2.dp, CrimsonNeon, CircleShape)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "CRIMSON HUD ACCESS",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            SimDemoBadge(
                label = "CREATOR STUDIO • VISUAL DEMO LOGIN",
                accentColor = CyberAmber
            )

            Spacer(modifier = Modifier.height(20.dp))

            NeonPanelCard(
                isActive = true,
                glowEnabled = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "OPERATOR AUTHENTICATION",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Text(
                    text = "Enter panel credentials (Username: DS / Password: DS) to launch the simulated gaming control deck.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = callsign,
                    onValueChange = { callsign = it },
                    label = { Text("Username") },
                    placeholder = { Text("DS") },
                    leadingIcon = {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = CrimsonBright)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonNeon,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = CrimsonBright,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianBlack.copy(alpha = 0.65f),
                        unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_callsign_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = accessKey,
                    onValueChange = { accessKey = it },
                    label = { Text("Password") },
                    placeholder = { Text("DS") },
                    leadingIcon = {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = CrimsonBright)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.testTag("toggle_password_visibility_button")
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonNeon,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = CrimsonBright,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianBlack.copy(alpha = 0.65f),
                        unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_key_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            callsign = "DS"
                            accessKey = "DS"
                        },
                        modifier = Modifier.testTag("fill_demo_key_button")
                    ) {
                        Icon(
                            Icons.Outlined.AutoFixHigh,
                            contentDescription = null,
                            tint = CyberAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Auto-Fill (DS / DS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberAmber
                        )
                    }
                }

                if (!loginError.isNullOrEmpty()) {
                    Text(
                        text = loginError,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonBright,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                CrimsonActionButton(
                    text = "Launch Control Panel",
                    icon = Icons.Filled.LockOpen,
                    onClick = { onSignIn(callsign, accessKey, false) },
                    testTag = "login_submit_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = "Quick Guest Creator Entry",
                    icon = Icons.Filled.PlayArrow,
                    isSecondary = true,
                    onClick = { onSignIn(callsign, accessKey, true) },
                    testTag = "login_guest_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "DISCLAIMER: Fictional entertainment & YouTube showcase UI only. Does not connect to Free Fire, read game memory, or alter gameplay.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
