package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.CharacterImageRemoteSource
import com.example.model.PackType
import com.example.model.UserProfile
import com.example.ui.components.FlippablePullCard
import com.example.ui.components.TcgCardFront
import com.example.ui.theme.CrimsonSecondary
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StandVioletTertiary
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultSurfaceElevated
import com.example.ui.theme.VaultSurfaceHighest
import com.example.viewmodel.CollectorUiMeta
import com.example.viewmodel.PackStage
import kotlin.math.roundToInt

@Composable
fun PackOpeningScreen(
    profile: UserProfile?,
    uiMeta: CollectorUiMeta,
    characterImages: Map<String, String>,
    onSelectPackType: (PackType) -> Unit,
    onOpenPack: (Int) -> Unit,
    onCardAction: () -> Unit,
    onSkipToSummary: () -> Unit,
    onInspectCard: (String) -> Unit,
    onFinishOpening: () -> Unit,
    onShowDropRates: () -> Unit,
    onClaimBonusCoins: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stage = uiMeta.packStage
    if (stage is PackStage.Revealing && stage.completed) {
        BackHandler { onFinishOpening() }
    }

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(uiMeta.impactEvent?.id) {
        val event = uiMeta.impactEvent ?: return@LaunchedEffect
        val amplitude = if (event.rarity.name == "LEGENDARY") 28f else 18f
        shakeAnim.snapTo(amplitude)
        shakeAnim.animateTo(-amplitude * 0.8f, animationSpec = tween(55))
        shakeAnim.animateTo(amplitude * 0.65f, animationSpec = tween(55))
        shakeAnim.animateTo(-amplitude * 0.4f, animationSpec = tween(55))
        shakeAnim.animateTo(0f, animationSpec = tween(80))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = shakeAnim.value
                translationY = -shakeAnim.value * 0.5f
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF141736),
                        VaultBackground,
                        Color(0xFF120E24)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WalletHeaderBar(
                coins = profile?.coins ?: 1000L,
                freePacks = profile?.freePacks ?: 5L,
                onShowDropRates = onShowDropRates,
                onClaimBonusCoins = onClaimBonusCoins
            )

            AnimatedContent(
                targetState = stage::class,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "pack_stage_transition"
            ) { _ ->
                when (val currentStage = stage) {
                    is PackStage.Ready -> {
                        PackSelectorAndRipStage(
                            selectedPack = uiMeta.selectedPackType,
                            coins = profile?.coins ?: 0L,
                            freePacks = profile?.freePacks ?: 0L,
                            onePieceLogoUrl = characterImages[CharacterImageRemoteSource.LOGO_ONE_PIECE_KEY],
                            jojoLogoUrl = characterImages[CharacterImageRemoteSource.LOGO_JOJO_KEY],
                            onSelectPackType = onSelectPackType,
                            onOpenPack = onOpenPack,
                            onClaimBonusCoins = onClaimBonusCoins
                        )
                    }

                    is PackStage.Opening -> {
                        PackRippingTransitionView(
                            packType = uiMeta.selectedPackType,
                            packCount = currentStage.packCount
                        )
                    }

                    is PackStage.Revealing -> {
                        if (!currentStage.completed) {
                            SequentialCardRevealStage(
                                stage = currentStage,
                                characterImages = characterImages,
                                onCardAction = onCardAction,
                                onSkipToSummary = onSkipToSummary
                            )
                        } else {
                            PackSummaryStage(
                                stage = currentStage,
                                characterImages = characterImages,
                                onInspectCard = onInspectCard,
                                onFinishOpening = onFinishOpening
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WalletHeaderBar(
    coins: Long,
    freePacks: Long,
    onShowDropRates: () -> Unit,
    onClaimBonusCoins: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = VaultSurfaceElevated,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "Monedas",
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = coins.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPrimary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = VaultSurfaceElevated,
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Sobres gratis",
                        tint = EmeraldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$freePacks Gratis",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldAccent
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (coins < 100L && freePacks == 0L) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = GoldPrimary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(99.dp))
                        .clickable(role = Role.Button, onClick = onClaimBonusCoins)
                        .testTag("claim_bonus_coins_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = Color(0xFF231700),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "+300",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF231700)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = VaultSurfaceElevated,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(99.dp))
                    .clickable(role = Role.Button, onClick = onShowDropRates)
                    .testTag("drop_rates_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Ver probabilidades de rareza",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PackSelectorAndRipStage(
    selectedPack: PackType,
    coins: Long,
    freePacks: Long,
    onePieceLogoUrl: String?,
    jojoLogoUrl: String?,
    onSelectPackType: (PackType) -> Unit,
    onOpenPack: (Int) -> Unit,
    onClaimBonusCoins: () -> Unit
) {
    val freeForOne = minOf(freePacks, 1L)
    val coinsForOne = (1L - freeForOne) * selectedPack.coinCost
    val canAffordOne = coins >= coinsForOne

    val freeForFive = minOf(freePacks, 5L)
    val coinsForFive = (5L - freeForFive) * selectedPack.coinCost
    val canAffordFive = coins >= coinsForFive

    val fiveCostLabel = when {
        freeForFive == 5L -> "5 Gratis"
        freeForFive > 0L -> "${freeForFive}G + $coinsForFive Mon."
        else -> "$coinsForFive Mon."
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PackType.entries.forEach { pack ->
                val isSelected = pack == selectedPack
                val accent = when (pack) {
                    PackType.MIXED -> GoldPrimary
                    PackType.ONE_PIECE -> CrimsonSecondary
                    PackType.JOJO -> StandVioletTertiary
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.2f) else VaultSurfaceElevated,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Tab) { onSelectPackType(pack) }
                        .testTag("pack_tab_${pack.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = pack.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        InteractiveBoosterPack(
            packType = selectedPack,
            canAfford = canAffordOne,
            onePieceLogoUrl = onePieceLogoUrl,
            jojoLogoUrl = jojoLogoUrl,
            onRipComplete = { onOpenPack(1) }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = selectedPack.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = selectedPack.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (canAffordOne) {
            Button(
                onClick = { onOpenPack(1) },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color(0xFF231700)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_pack_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (freeForOne > 0L) "Abrir 1 Sobre Gratis (5 Cartas)" else "Abrir 1 Sobre (${selectedPack.coinCost} Monedas)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else {
            Button(
                onClick = onClaimBonusCoins,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldAccent,
                    contentColor = Color(0xFF002418)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("refill_coins_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recargar +300 Monedas Gratis",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // 5-Pack Multi-Pull Button
        OutlinedButton(
            onClick = { onOpenPack(5) },
            enabled = canAffordFive,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                1.5.dp,
                if (canAffordFive) CyanAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (canAffordFive) CyanAccent.copy(alpha = 0.14f) else VaultSurfaceElevated.copy(alpha = 0.6f),
                contentColor = if (canAffordFive) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("open_five_packs_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (canAffordFive) {
                    "Tirar x5 Sobres · 25 Cartas ($fiveCostLabel)"
                } else {
                    "Tirar x5 Sobres · Te faltan ${coinsForFive - coins} mon."
                },
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InteractiveBoosterPack(
    packType: PackType,
    canAfford: Boolean,
    onePieceLogoUrl: String?,
    jojoLogoUrl: String?,
    onRipComplete: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pack_float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pack_y"
    )
    val packShimmer by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pack_shimmer"
    )

    var dragOffsetPx by remember(packType) { mutableFloatStateOf(0f) }
    val animatedDragOffset by animateFloatAsState(
        targetValue = dragOffsetPx,
        label = "tear_drag"
    )

    val borderAccent = when (packType) {
        PackType.MIXED -> GoldPrimary
        PackType.ONE_PIECE -> CrimsonSecondary
        PackType.JOJO -> StandVioletTertiary
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(224.dp)
                .aspectRatio(0.72f)
                .graphicsLayer {
                    translationY = floatY
                },
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.5.dp, borderAccent.copy(alpha = 0.85f)),
            shadowElevation = 18.dp,
            color = VaultSurfaceElevated
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (packType) {
                    PackType.ONE_PIECE -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_pack_one_piece),
                            contentDescription = "Sobre Grand Line One Piece",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    PackType.JOJO -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_pack_jojo),
                            contentDescription = "Sobre Bizarre Stand JoJo's",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    PackType.MIXED -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pack_one_piece),
                                contentDescription = "One Piece en Sobre Mixto",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .background(GoldPrimary)
                            )
                            Image(
                                painter = painterResource(id = R.drawable.img_pack_jojo),
                                contentDescription = "JoJo's en Sobre Mixto",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                // Subtle contrast vignette + foil shimmer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x3D070A16))
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width * packShimmer
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.22f),
                                borderAccent.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            start = Offset(startX - size.width * 0.45f, 0f),
                            end = Offset(startX + size.width * 0.2f, size.height)
                        )
                    )
                }

                // Official Franchise Logos on Booster Pack
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 18.dp, bottom = 12.dp, start = 14.dp, end = 14.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when (packType) {
                        PackType.ONE_PIECE -> {
                            OfficialLogoBadge(
                                logoUrl = onePieceLogoUrl,
                                fallbackTitle = "ONE PIECE",
                                accent = CrimsonSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                            )
                        }

                        PackType.JOJO -> {
                            OfficialLogoBadge(
                                logoUrl = jojoLogoUrl,
                                fallbackTitle = "JOJO'S",
                                accent = StandVioletTertiary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(96.dp)
                            )
                        }

                        PackType.MIXED -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OfficialLogoBadge(
                                    logoUrl = onePieceLogoUrl,
                                    fallbackTitle = "ONE PIECE",
                                    accent = CrimsonSecondary,
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(62.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = GoldPrimary
                                ) {
                                    Text(
                                        text = "× CROSSOVER ×",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = Color(0xFF231700),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                OfficialLogoBadge(
                                    logoUrl = jojoLogoUrl,
                                    fallbackTitle = "JOJO'S",
                                    accent = StandVioletTertiary,
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(64.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xEE0B0E1A))
                            )
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${packType.badge} · 5 CARTAS",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPrimary
                    )
                }

                if (canAfford) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(Color(0xCC0B0E1A))
                            .pointerInput(packType) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (dragOffsetPx > 140f) {
                                            onRipComplete()
                                        }
                                        dragOffsetPx = 0f
                                    },
                                    onDragCancel = { dragOffsetPx = 0f },
                                    onHorizontalDrag = { _, dragAmount ->
                                        dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, 240f)
                                    }
                                )
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier
                                .offset { IntOffset(animatedDragOffset.roundToInt(), 0) }
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Desliza para abrir el sobre",
                                    tint = Color(0xFF231700),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "DESLIZA PARA ABRIR",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackRippingTransitionView(
    packType: PackType,
    packCount: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp),
        shape = RoundedCornerShape(24.dp),
        color = VaultSurfaceElevated,
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = GoldPrimary,
                strokeWidth = 4.dp,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (packCount > 1) "Abriendo $packCount sobres..." else "Abriendo ${packType.title}...",
                style = MaterialTheme.typography.titleLarge,
                color = GoldPrimary
            )
            Text(
                text = "Preparando cartas una a una",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SequentialCardRevealStage(
    stage: PackStage.Revealing,
    characterImages: Map<String, String>,
    onCardAction: () -> Unit,
    onSkipToSummary: () -> Unit
) {
    val cards = stage.summary.cards
    val currentPulled = cards.getOrNull(stage.currentIndex) ?: return
    val progress = ((stage.currentIndex + 1).toFloat() / cards.size.toFloat()).coerceIn(0f, 1f)
    val packNumber = (stage.currentIndex / 5) + 1

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sequential Progress Header
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VaultSurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (stage.summary.packCount > 1) {
                            "Sobre $packNumber/${stage.summary.packCount} · Carta ${stage.currentIndex + 1} de ${cards.size}"
                        } else {
                            "Carta ${stage.currentIndex + 1} de ${cards.size}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPrimary
                    )
                    Text(
                        text = if (stage.currentFlipped) currentPulled.card.rarity.labelEs else "Saliendo...",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (stage.currentFlipped) currentPulled.card.rarity.primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = if (stage.currentFlipped) currentPulled.card.rarity.primaryColor else GoldPrimary,
                    trackColor = VaultSurfaceHighest
                )
            }
        }

        // Featured Single Card Entrance + 3D Flip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = stage.currentIndex,
                transitionSpec = {
                    (slideInHorizontally(tween(240)) { it / 2 } + fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.88f,
                        animationSpec = tween(240)
                    )) togetherWith (slideOutHorizontally(tween(180)) { -it / 2 } + fadeOut(tween(160)))
                },
                label = "sequential_card_slot"
            ) { cardIdx ->
                val pulled = cards[cardIdx]
                val isFlipped = cardIdx == stage.currentIndex && stage.currentFlipped
                FlippablePullCard(
                    pulled = pulled,
                    isRevealed = isFlipped,
                    imageUrl = characterImages[pulled.card.id],
                    compact = false,
                    onReveal = onCardAction,
                    onInspect = onCardAction,
                    modifier = Modifier
                        .width(236.dp)
                        .testTag("sequential_card_view")
                )
            }
        }

        // Reveal Callout Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VaultSurfaceElevated,
            border = BorderStroke(
                1.dp,
                if (stage.currentFlipped) currentPulled.card.rarity.primaryColor.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stage.currentFlipped) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentPulled.card.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentPulled.card.album.shortTitle} · ${currentPulled.card.rarity.labelEs} (${currentPulled.card.rarity.probabilityPercent}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = currentPulled.card.rarity.primaryColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (currentPulled.isNewCard) GoldPrimary else EmeraldAccent.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (currentPulled.isNewCard) "¡NUEVO! +1 Sobre" else "+${currentPulled.bonusCoins} Mon.",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentPulled.isNewCard) Color(0xFF231700) else EmeraldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Toca la carta para revelarla al instante",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Skip / Next Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSkipToSummary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("skip_reveal_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Saltar", style = MaterialTheme.typography.titleSmall)
            }

            Button(
                onClick = onCardAction,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color(0xFF231700)
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("next_card_button")
            ) {
                Text(
                    text = when {
                        !stage.currentFlipped -> "Revelar Carta"
                        stage.currentIndex + 1 < cards.size -> "Siguiente Carta"
                        else -> "Ver Resumen"
                    },
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PackSummaryStage(
    stage: PackStage.Revealing,
    characterImages: Map<String, String>,
    onInspectCard: (String) -> Unit,
    onFinishOpening: () -> Unit
) {
    val cards = stage.summary.cards

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (stage.summary.packCount > 1) {
                "¡Resumen de ${stage.summary.packCount} Sobres!"
            } else {
                "¡Botín del Sobre!"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = GoldPrimary,
            textAlign = TextAlign.Center
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VaultSurfaceElevated,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stage.summary.newCardsCount}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Nuevos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+${stage.summary.bonusFreePacksEarned}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldAccent
                    )
                    Text(
                        text = "Sobres Ganados",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+${stage.summary.totalBonusCoins}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CyanAccent
                    )
                    Text(
                        text = "Monedas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Responsive 3-column summary grid of all 5 or 25 cards
        val rows = cards.chunked(3)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCards.forEach { pulled ->
                        TcgCardFront(
                            card = pulled.card,
                            ownedCount = pulled.newTotalCount,
                            imageUrl = characterImages[pulled.card.id],
                            showNewBadge = pulled.isNewCard,
                            bonusCoins = pulled.bonusCoins,
                            compact = true,
                            onClick = { onInspectCard(pulled.card.id) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.70f)
                        )
                    }
                    repeat(3 - rowCards.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onFinishOpening,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("finish_pack_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Style,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Volver", style = MaterialTheme.typography.titleSmall)
            }

            Button(
                onClick = onFinishOpening,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color(0xFF231700)
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .height(52.dp)
                    .testTag("open_another_pack_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Elegir Otro Sobre", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
internal fun OfficialLogoBadge(
    logoUrl: String?,
    fallbackTitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xD80A0D1C),
                        Color(0x880A0D1C),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(logoUrl)
                    .setHeader("User-Agent", CharacterImageRemoteSource.APP_USER_AGENT)
                    .crossfade(true)
                    .build(),
                contentDescription = "Logo oficial de $fallbackTitle",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Text(
                        text = fallbackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                },
                error = {
                    Text(
                        text = fallbackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            )
        } else {
            Text(
                text = fallbackTitle,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
