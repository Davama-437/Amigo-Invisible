package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CardCatalog
import com.example.data.CharacterImageRemoteSource
import com.example.model.AlbumType
import com.example.model.CollectedCard
import com.example.model.Rarity
import com.example.ui.components.LockedAlbumCardSlot
import com.example.ui.components.TcgCardFront
import com.example.ui.theme.CrimsonSecondary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StandVioletTertiary
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated
import com.example.viewmodel.CollectorUiMeta

@Composable
fun AlbumsScreen(
    collectedCards: Map<String, CollectedCard>,
    characterImages: Map<String, String>,
    uiMeta: CollectorUiMeta,
    onSelectAlbum: (AlbumType) -> Unit,
    onSelectRarityFilter: (Rarity?) -> Unit,
    onToggleOwnedOnly: () -> Unit,
    onInspectCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedAlbum = uiMeta.selectedAlbum
    val albumCards = CardCatalog.cardsForAlbum(selectedAlbum)

    val onePieceOwned = CardCatalog.onePieceCards.count { collectedCards.containsKey(it.id) }
    val jojoOwned = CardCatalog.jojoCards.count { collectedCards.containsKey(it.id) }
    val currentOwnedCount = if (selectedAlbum == AlbumType.ONE_PIECE) onePieceOwned else jojoOwned

    val filteredCards = albumCards.filter { card ->
        val matchesRarity = uiMeta.selectedRarityFilter == null || card.rarity == uiMeta.selectedRarityFilter
        val matchesOwned = !uiMeta.showOwnedOnly || collectedCards.containsKey(card.id)
        matchesRarity && matchesOwned
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Dual Album Switcher
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AlbumTabButton(
                        title = "Álbum One Piece",
                        countText = "$onePieceOwned/18",
                        selected = selectedAlbum == AlbumType.ONE_PIECE,
                        accent = CrimsonSecondary,
                        onClick = { onSelectAlbum(AlbumType.ONE_PIECE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("album_tab_one_piece")
                    )
                    AlbumTabButton(
                        title = "Álbum JoJo's",
                        countText = "$jojoOwned/18",
                        selected = selectedAlbum == AlbumType.JOJO,
                        accent = StandVioletTertiary,
                        onClick = { onSelectAlbum(AlbumType.JOJO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("album_tab_jojo")
                    )
                }
            }

            // Album Cover Banner + Completion Progress
            item(span = { GridItemSpan(maxLineSpan) }) {
                val logoKey = if (selectedAlbum == AlbumType.ONE_PIECE) {
                    CharacterImageRemoteSource.LOGO_ONE_PIECE_KEY
                } else {
                    CharacterImageRemoteSource.LOGO_JOJO_KEY
                }
                AlbumHeroBanner(
                    album = selectedAlbum,
                    logoUrl = characterImages[logoKey],
                    ownedCount = currentOwnedCount,
                    totalCount = selectedAlbum.totalCards
                )
            }

            // Rarity Filter Chips + Owned Toggle
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiMeta.showOwnedOnly,
                        onClick = onToggleOwnedOnly,
                        label = { Text("Obtenidas") },
                        leadingIcon = if (uiMeta.showOwnedOnly) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )

                    FilterChip(
                        selected = uiMeta.selectedRarityFilter == null,
                        onClick = { onSelectRarityFilter(null) },
                        label = { Text("Todas") }
                    )

                    Rarity.entries.forEach { rarity ->
                        val isSelected = uiMeta.selectedRarityFilter == rarity
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectRarityFilter(if (isSelected) null else rarity)
                            },
                            label = { Text("${rarity.labelEs} (${rarity.probabilityPercent.toInt()}%)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = rarity.primaryColor.copy(alpha = 0.22f),
                                selectedLabelColor = rarity.primaryColor
                            )
                        )
                    }
                }
            }

            if (filteredCards.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VaultSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Sin cartas en este filtro",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Abre más sobres para desbloquear cartas de esta rareza.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredCards, key = { it.id }) { card ->
                    val owned = collectedCards[card.id]
                    if (owned != null && owned.count > 0L) {
                        TcgCardFront(
                            card = card,
                            ownedCount = owned.count,
                            imageUrl = characterImages[card.id],
                            compact = true,
                            onClick = { onInspectCard(card.id) },
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .aspectRatio(0.70f)
                                .testTag("album_card_${card.id}")
                        )
                    } else {
                        LockedAlbumCardSlot(
                            card = card,
                            onClick = { onInspectCard(card.id) },
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .testTag("album_locked_${card.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumTabButton(
    title: String,
    countText: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else VaultSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Tab, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AlbumHeroBanner(
    album: AlbumType,
    logoUrl: String?,
    ownedCount: Int,
    totalCount: Int
) {
    val bannerRes = if (album == AlbumType.ONE_PIECE) R.drawable.img_album_one_piece else R.drawable.img_album_jojo
    val accent = if (album == AlbumType.ONE_PIECE) CrimsonSecondary else StandVioletTertiary
    val progress = (ownedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val percent = (progress * 100f).toInt()

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = album.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x550B0E1A),
                                Color(0xEE0B0E1A)
                            )
                        )
                    )
            )
            if (!logoUrl.isNullOrBlank()) {
                OfficialLogoBadge(
                    logoUrl = logoUrl,
                    fallbackTitle = album.shortTitle,
                    accent = accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(width = 140.dp, height = 54.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = album.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD0D6EE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "$ownedCount / $totalCount ($percent%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPrimary
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = accent,
                    trackColor = VaultSurface.copy(alpha = 0.85f)
                )
            }
        }
    }
}
