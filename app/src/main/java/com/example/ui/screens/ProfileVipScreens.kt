package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PanelUiState
import com.example.model.ProfileSubTab
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.CrimsonChip
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimDemoBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PanelViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ProfileVipHubScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileSubTab.entries.forEach { tab ->
                CrimsonChip(
                    label = tab.title,
                    selected = state.profileSubTab == tab,
                    onClick = { viewModel.openProfileFeature(tab) },
                    testTag = "profile_tab_${tab.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (state.profileSubTab) {
            ProfileSubTab.PLAYER_INFO -> PlayerInfoScreen(state, viewModel)
            ProfileSubTab.PREMIUM -> PremiumFeaturesScreen(state, viewModel)
        }
    }
}

@Composable
fun PlayerInfoScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var draftName by rememberSaveable { mutableStateOf(state.operatorCallsign) }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CarbonSurface,
            title = {
                Text("Edit Demo Callsign", color = TextPrimary)
            },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Operative Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonNeon,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_callsign_field")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateCallsign(draftName)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("confirm_callsign_button")
                ) {
                    Text("SAVE", color = CrimsonBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Player Information",
                subtitle = "Fictional operative dossier & weapon telemetry",
                badgeText = "DEMO PROFILE"
            )
        }

        // Identity Card
        item {
            NeonPanelCard(isActive = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.player_avatar_crimson_1797395659080),
                        contentDescription = "Operative Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .border(2.dp, CrimsonNeon, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.operatorCallsign,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            IconButton(
                                onClick = {
                                    draftName = state.operatorCallsign
                                    showEditDialog = true
                                },
                                modifier = Modifier.testTag("edit_callsign_button")
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Edit Callsign",
                                    tint = CrimsonBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "${state.operatorUid} • GUILD: ${state.playerGuild}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SimDemoBadge(label = state.playerRank, accentColor = CyberAmber)
                            SimDemoBadge(label = "STREAK ${state.playerBooyahStreak}W", accentColor = NeonGreen)
                        }
                    }
                }
            }
        }

        // Combat Stats Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlayerStatBox(
                    label = "K/D RATIO",
                    value = state.playerKd,
                    accent = CrimsonBright,
                    modifier = Modifier.weight(1f)
                )
                PlayerStatBox(
                    label = "HEADSHOT",
                    value = state.playerHeadshotRate,
                    accent = CyberAmber,
                    modifier = Modifier.weight(1f)
                )
                PlayerStatBox(
                    label = "WIN RATE",
                    value = state.playerWinRate,
                    accent = NeonGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Skill Pentagon Radar Canvas + Favorite Loadout Bars
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "OPERATIVE COMBAT MATRIX (SIMULATED)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(170.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.44f
                        val sides = 5

                        // Spider web levels
                        listOf(0.4f, 0.7f, 1f).forEach { scale ->
                            val web = Path()
                            for (i in 0 until sides) {
                                val angle = -PI / 2 + i * (2 * PI / sides)
                                val p = Offset(
                                    center.x + cos(angle).toFloat() * r * scale,
                                    center.y + sin(angle).toFloat() * r * scale
                                )
                                if (i == 0) web.moveTo(p.x, p.y) else web.lineTo(p.x, p.y)
                            }
                            web.close()
                            drawPath(web, BorderSubtle, style = Stroke(1.2.dp.toPx()))
                        }

                        // Stat polygon
                        val statValues = listOf(0.92f, 0.85f, 0.78f, 0.88f, 0.82f)
                        val poly = Path()
                        statValues.forEachIndexed { idx, v ->
                            val angle = -PI / 2 + idx * (2 * PI / sides)
                            val p = Offset(
                                center.x + cos(angle).toFloat() * r * v,
                                center.y + sin(angle).toFloat() * r * v
                            )
                            if (idx == 0) poly.moveTo(p.x, p.y) else poly.lineTo(p.x, p.y)
                        }
                        poly.close()
                        drawPath(poly, CrimsonNeon.copy(alpha = 0.28f))
                        drawPath(poly, CrimsonNeon, style = Stroke(2.2.dp.toPx()))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                WeaponMasteryBar("MP40 COBRA", 0.94f, CrimsonNeon)
                Spacer(modifier = Modifier.height(8.dp))
                WeaponMasteryBar("M1887 ONE-PUNCH", 0.86f, CyberAmber)
                Spacer(modifier = Modifier.height(8.dp))
                WeaponMasteryBar("AWM CRIMSON", 0.79f, CyberCyan)
            }
        }
    }
}

@Composable
private fun PlayerStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    NeonPanelCard(isActive = false, accentColor = accent, modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}

@Composable
private fun WeaponMasteryBar(
    weapon: String,
    progress: Float,
    color: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = weapon, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(text = "${(progress * 100).toInt()}% MASTERY", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = ObsidianBlack,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
fun PremiumFeaturesScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Premium VIP Modules",
                subtitle = "Fictional demo skins & creator packs (free preview toggle)",
                badgeText = "DEMO SHOWCASE"
            )
        }

        // VIP Hero Banner
        item {
            NeonPanelCard(isActive = true, accentColor = CyberAmber, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberAmber.copy(alpha = 0.16f))
                            .border(1.dp, CyberAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ELITE CREATOR PASS (DEMO)",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberAmber
                        )
                        Text(
                            text = "Toggle any fictional VIP visual pack below for your YouTube showcase — no real purchase required.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        items(state.vipDemoPacks, key = { it.id }) { pack ->
            NeonPanelCard(
                isActive = pack.isUnlocked,
                accentColor = if (pack.isUnlocked) NeonGreen else CyberAmber,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (pack.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (pack.isUnlocked) NeonGreen else CyberAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = pack.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = pack.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SimDemoBadge(
                        label = pack.tierTag,
                        accentColor = if (pack.isUnlocked) NeonGreen else CyberAmber
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = if (pack.isUnlocked) "Active (Tap to Deactivate)" else "Activate Demo Preview",
                    icon = if (pack.isUnlocked) Icons.Filled.Shield else Icons.Filled.MilitaryTech,
                    isSecondary = pack.isUnlocked,
                    onClick = { viewModel.toggleVipPackDemo(pack.id) },
                    testTag = "vip_pack_btn_${pack.id}",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
