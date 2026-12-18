package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MissionCatalog
import com.example.model.MissionKind
import com.example.model.MissionUiItem
import com.example.model.UserProfile
import com.example.ui.theme.CrimsonSecondary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StandVioletTertiary
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated

@Composable
fun MissionsScreen(
    profile: UserProfile?,
    claimingMissionId: String?,
    onClaimMission: (String) -> Unit,
    onGoToPacks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val missionItems = MissionCatalog.evaluateMissions(profile)
    val claimableCount = missionItems.count { it.canClaim }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurfaceElevated,
                    border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        GoldPrimary.copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Misiones de Sobres",
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = EmeraldAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${profile?.freePacks ?: 0L} Sobres Gratis",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "Todas las misiones avanzan únicamente abriendo sobres. Además, cada personaje nuevo que desbloqueas te regala +1 sobre al instante.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (claimableCount > 0) {
                            Text(
                                text = "¡Tienes $claimableCount ${if (claimableCount == 1) "recompensa lista" else "recompensas listas"} para reclamar!",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldAccent
                            )
                        }
                    }
                }
            }

            items(missionItems, key = { it.definition.id }) { item ->
                MissionCard(
                    item = item,
                    isClaiming = claimingMissionId == item.definition.id,
                    onClaim = { onClaimMission(item.definition.id) },
                    onOpenPacks = onGoToPacks
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun MissionCard(
    item: MissionUiItem,
    isClaiming: Boolean,
    onClaim: () -> Unit,
    onOpenPacks: () -> Unit
) {
    val def = item.definition
    val accent = when (def.kind) {
        MissionKind.REPEATABLE_PACKS -> EmeraldAccent
        MissionKind.ONE_PIECE_PACKS -> CrimsonSecondary
        MissionKind.JOJO_PACKS -> StandVioletTertiary
        MissionKind.MIXED_PACKS, MissionKind.ALL_PACKS -> GoldPrimary
    }

    val progressFraction = (item.currentProgress.toFloat() / def.targetPacks.toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VaultSurfaceElevated,
        border = BorderStroke(
            width = if (item.canClaim) 2.dp else 1.dp,
            color = when {
                item.canClaim -> EmeraldAccent
                item.isClaimed -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                else -> accent.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${def.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (def.isRepeatable) Icons.Rounded.Loop else Icons.Rounded.Style,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldPrimary.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "+${def.rewardFreePacks}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldPrimary
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (def.isRepeatable) "Progreso del ciclo" else "Progreso",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${item.currentProgress} / ${def.targetPacks} sobres",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = if (item.canClaim) EmeraldAccent else accent,
                    trackColor = VaultSurface
                )
            }

            when {
                item.canClaim -> {
                    Button(
                        onClick = onClaim,
                        enabled = !isClaiming,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = Color(0xFF002418)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_mission_${def.id}")
                    ) {
                        if (isClaiming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = Color(0xFF002418)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Reclamar +${def.rewardFreePacks} ${if (def.rewardFreePacks == 1) "Sobre" else "Sobres"}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }

                item.isClaimed -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recompensa reclamada",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldAccent
                        )
                    }
                }

                else -> {
                    Button(
                        onClick = onOpenPacks,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VaultSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("go_packs_from_${def.id}")
                    ) {
                        Text(
                            text = "Ir a Abrir Sobres",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
