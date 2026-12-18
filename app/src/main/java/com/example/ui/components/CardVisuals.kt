package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.CharacterImageRemoteSource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AlbumType
import com.example.model.CardDefinition
import com.example.model.CardEmblem
import com.example.model.PulledCardResult
import com.example.model.Rarity
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated
import com.example.ui.theme.VaultSurfaceHighest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FlippablePullCard(
    pulled: PulledCardResult,
    isRevealed: Boolean,
    imageUrl: String? = null,
    compact: Boolean = true,
    onReveal: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_flip"
    )

    val popScale = remember(pulled.card.id) { Animatable(1f) }
    val burstProgress = remember(pulled.card.id) { Animatable(0f) }

    LaunchedEffect(isRevealed) {
        if (isRevealed) {
            popScale.snapTo(1.13f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            popScale.snapTo(1f)
        }
    }

    LaunchedEffect(isRevealed) {
        if (isRevealed) {
            burstProgress.snapTo(0.01f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
            burstProgress.snapTo(0f)
        } else {
            burstProgress.snapTo(0f)
        }
    }

    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .aspectRatio(0.70f)
            .testTag("pull_card_${pulled.card.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (burstProgress.value > 0f) {
            val b = burstProgress.value
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = (size.maxDimension * 0.42f) + (size.maxDimension * 0.34f * b)
                drawCircle(
                    color = pulled.card.rarity.primaryColor.copy(alpha = (1f - b) * 0.65f),
                    radius = radius,
                    center = Offset(size.width / 2f, size.height / 2f),
                    style = Stroke(width = 8f * (1f - b) + 2f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    scaleX = popScale.value
                    scaleY = popScale.value
                    cameraDistance = 14f * density
                }
        ) {
            if (rotation <= 90f) {
                TcgCardBack(
                    album = pulled.card.album,
                    rarityHint = pulled.card.rarity,
                    onClick = onReveal,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    TcgCardFront(
                        card = pulled.card,
                        ownedCount = pulled.newTotalCount,
                        imageUrl = imageUrl,
                        showNewBadge = pulled.isNewCard,
                        bonusCoins = pulled.bonusCoins,
                        compact = compact,
                        interactiveTilt = !compact,
                        onClick = onInspect,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun TcgCardBack(
    album: AlbumType,
    rarityHint: Rarity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "back_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val borderColor = if (rarityHint == Rarity.LEGENDARY || rarityHint == Rarity.EPIC) {
        rarityHint.primaryColor.copy(alpha = glowAlpha)
    } else {
        GoldPrimary.copy(alpha = 0.55f)
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Carta oculta de ${album.shortTitle}, toca para revelar" },
        shape = RoundedCornerShape(14.dp),
        color = VaultSurfaceElevated,
        border = BorderStroke(2.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1A1F3C),
                            Color(0xFF0E1225),
                            Color(0xFF211740)
                        )
                    )
                )
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.32f
                drawCircle(
                    color = borderColor.copy(alpha = 0.25f),
                    radius = radius * 1.15f,
                    center = center,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = GoldPrimary.copy(alpha = 0.18f),
                    radius = radius * 0.82f,
                    center = center
                )
                drawArc(
                    color = CrimsonOrViolet(album),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
                    size = Size(radius * 1.44f, radius * 1.44f)
                )
                drawLine(
                    color = Color(0xFF0B0E1A),
                    start = Offset(center.x - radius * 0.76f, center.y),
                    end = Offset(center.x + radius * 0.76f, center.y),
                    strokeWidth = 6f
                )
                drawCircle(
                    color = GoldPrimary,
                    radius = radius * 0.22f,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "TOCAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary,
                    letterSpacing = 1.4.sp
                )
            }
        }
    }
}

private fun CrimsonOrViolet(album: AlbumType): Color =
    if (album == AlbumType.ONE_PIECE) Color(0xFFFF4F5E) else Color(0xFFB366FF)

@Composable
fun TcgCardFront(
    card: CardDefinition,
    ownedCount: Long,
    imageUrl: String? = null,
    showNewBadge: Boolean = false,
    bonusCoins: Long = 0L,
    compact: Boolean = false,
    interactiveTilt: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "card_live_fx")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val fxPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fx_phase"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "press_scale"
    )

    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    val animTiltX by animateFloatAsState(targetValue = dragTiltX, animationSpec = spring(), label = "tilt_x")
    val animTiltY by animateFloatAsState(targetValue = dragTiltY, animationSpec = spring(), label = "tilt_y")

    val idleTiltY = if (interactiveTilt) sin(fxPhase) * 4.5f else if (card.rarity.isHighQuality) sin(fxPhase) * 1.8f else 0f
    val idleTiltX = if (interactiveTilt) cos(fxPhase) * 3.0f else 0f
    val portraitZoom = if (!compact && card.rarity.hasFoilShimmer) {
        1.015f + sin(fxPhase) * 0.015f
    } else {
        1f
    }
    val density = LocalDensity.current.density

    val frameBrush = Brush.linearGradient(
        colors = listOf(card.rarity.primaryColor, card.rarity.secondaryColor, card.rarity.primaryColor)
    )

    val tiltModifier = if (interactiveTilt) {
        Modifier.pointerInput(card.id) {
            detectDragGestures(
                onDragEnd = {
                    dragTiltX = 0f
                    dragTiltY = 0f
                },
                onDragCancel = {
                    dragTiltX = 0f
                    dragTiltY = 0f
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    dragTiltY = (dragTiltY + dragAmount.x * 0.14f).coerceIn(-16f, 16f)
                    dragTiltX = (dragTiltX - dragAmount.y * 0.14f).coerceIn(-14f, 14f)
                }
            )
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                rotationX = idleTiltX + animTiltX
                rotationY = idleTiltY + animTiltY
                cameraDistance = 14f * density
            }
            .then(tiltModifier)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = "${card.name}, rareza ${card.rarity.labelEs}, ${card.album.shortTitle}"
            },
        shape = RoundedCornerShape(14.dp),
        color = VaultSurface,
        border = BorderStroke(if (card.rarity == Rarity.LEGENDARY) 2.5.dp else 1.8.dp, frameBrush),
        tonalElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Emblem / anime speedline underlay (shown while photo loads or offline)
            CardArtworkCanvas(
                card = card,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Full-Art Character Portrait framed cleanly without clipping hats/faces
            if (!imageUrl.isNullOrBlank()) {
                val context = LocalContext.current
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .setHeader("User-Agent", CharacterImageRemoteSource.APP_USER_AGENT)
                        .crossfade(true)
                        .build(),
                    contentDescription = card.name,
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, -0.35f),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = portraitZoom
                            scaleY = portraitZoom
                        }
                )
            }

            // 3. Soft Top & Strong Bottom Scrim for clear text contrast over full-bleed photos
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x88070914),
                                0.18f to Color.Transparent,
                                (if (compact) 0.50f else 0.56f) to Color.Transparent,
                                0.76f to Color(0xBB080B16),
                                1.0f to Color(0xF0070913)
                            )
                        )
                    )
            )

            // 4. Holographic prismatic foil sheen for Rare / Epic / Legendary
            if (card.rarity.hasFoilShimmer) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width * shimmerOffset
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                card.rarity.secondaryColor.copy(alpha = 0.14f),
                                Color.White.copy(alpha = if (card.rarity == Rarity.LEGENDARY) 0.30f else 0.18f),
                                card.rarity.primaryColor.copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            start = Offset(startX - size.width * 0.45f, 0f),
                            end = Offset(startX + size.width * 0.25f, size.height)
                        )
                    )
                }

                // Rising energy sparkles
                val sparkCount = when (card.rarity) {
                    Rarity.LEGENDARY -> 10
                    Rarity.EPIC -> 7
                    else -> 4
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0 until sparkCount) {
                        val seed = (i * 0.37f + (card.number * 0.13f))
                        val travel = ((fxPhase / (2f * PI.toFloat())) + seed) % 1f
                        val xFrac = ((i * 0.29f + 0.14f + sin(fxPhase + i) * 0.04f) % 0.88f) + 0.06f
                        val yPos = size.height * (1f - travel)
                        val alpha = (sin(travel * PI) * 0.85).toFloat().coerceIn(0f, 0.85f)
                        val r = if (card.rarity == Rarity.LEGENDARY) 4.5f else 3.2f
                        drawCircle(
                            color = if (i % 2 == 0) card.rarity.primaryColor.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                            radius = r,
                            center = Offset(size.width * xFrac, yPos)
                        )
                    }
                }
            }

            // 5. Floating Top Pills (ID + Status + Rarity)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(if (compact) 5.dp else 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xCC0A0D1A))
                        .border(
                            0.8.dp,
                            (if (card.album == AlbumType.ONE_PIECE) Color(0xFFFF6B6B) else Color(0xFFC084FC)).copy(alpha = 0.55f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = card.id,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 10.sp),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showNewBadge) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GoldPrimary)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "¡NUEVO! +1",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 10.sp),
                                color = Color(0xFF1F1400),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (bonusCoins > 0L) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xEE10B981))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "+$bonusCoins",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 10.sp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (ownedCount > 1L) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xCC0A0D1A))
                                .border(0.8.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "x$ownedCount",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 10.sp),
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC0A0D1A))
                            .border(
                                1.dp,
                                card.rarity.primaryColor.copy(alpha = 0.85f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = card.rarity.code,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 10.sp),
                            color = card.rarity.primaryColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 6. Bottom Name + Subtitle + Stars + Probability
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 6.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = card.name,
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Text(
                        text = card.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD0D8EE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        repeat(card.rarity.stars) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = card.rarity.primaryColor,
                                modifier = Modifier.size(if (compact) 10.dp else 14.dp)
                            )
                        }
                    }
                    Text(
                        text = "${card.rarity.probabilityPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 9.sp else 11.sp),
                        color = card.rarity.primaryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun LockedAlbumCardSlot(
    card: CardDefinition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .aspectRatio(0.70f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "Carta bloqueada ${card.id}, rareza ${card.rarity.labelEs}"
            },
        shape = RoundedCornerShape(14.dp),
        color = VaultSurfaceElevated.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, card.rarity.primaryColor.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.id,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Text(
                    text = card.rarity.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = card.rarity.primaryColor.copy(alpha = 0.75f)
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(VaultSurfaceHighest.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = card.rarity.primaryColor.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "???",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
                Text(
                    text = "${card.rarity.probabilityPercent}% prob.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = card.rarity.primaryColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun CardArtworkCanvas(
    card: CardDefinition,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        // Backdrop gradient
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    card.accentColor.copy(alpha = 0.68f),
                    card.secondaryColor.copy(alpha = 0.48f),
                    Color(0xFF0A0D18)
                ),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.75f
            )
        )

        // Anime speedlines
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rayCount = 16
        for (i in 0 until rayCount) {
            val angle = (2.0 * PI * i / rayCount)
            val inner = size.minDimension * 0.24f
            val outer = size.maxDimension * 0.75f
            drawLine(
                color = Color.White.copy(alpha = if (card.rarity.hasFoilShimmer) 0.14f else 0.07f),
                start = Offset(cx + (cos(angle) * inner).toFloat(), cy + (sin(angle) * inner).toFloat()),
                end = Offset(cx + (cos(angle) * outer).toFloat(), cy + (sin(angle) * outer).toFloat()),
                strokeWidth = 2f
            )
        }

        // Emblem centerpiece
        drawEmblem(
            emblem = card.emblem,
            primary = card.accentColor,
            secondary = card.secondaryColor,
            cx = cx,
            cy = cy,
            radius = size.minDimension * 0.29f
        )
    }
}

private fun DrawScope.drawEmblem(
    emblem: CardEmblem,
    primary: Color,
    secondary: Color,
    cx: Float,
    cy: Float,
    radius: Float
) {
    // Halo ring
    drawCircle(
        color = primary.copy(alpha = 0.28f),
        radius = radius * 1.18f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = radius * 1.05f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.5f)
    )

    when (emblem) {
        CardEmblem.STRAW_HAT -> {
            // Brim
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.05f),
                size = Size(radius * 1.9f, radius * 0.42f)
            )
            // Crown
            drawArc(
                color = Color(0xFFF59E0B),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - radius * 0.52f, cy - radius * 0.48f),
                size = Size(radius * 1.04f, radius * 1.15f)
            )
            // Red ribbon
            drawRect(
                color = Color(0xFFDC2626),
                topLeft = Offset(cx - radius * 0.52f, cy - radius * 0.02f),
                size = Size(radius * 1.04f, radius * 0.17f)
            )
        }
        CardEmblem.TRIPLE_SWORDS -> {
            for (angle in listOf(-40f, 0f, 40f)) {
                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(cx, cy + radius * 0.75f),
                        end = Offset(cx, cy - radius * 0.85f),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = primary,
                        start = Offset(cx - radius * 0.25f, cy + radius * 0.42f),
                        end = Offset(cx + radius * 0.25f, cy + radius * 0.42f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        CardEmblem.DEVIL_FRUIT -> {
            drawCircle(
                color = primary,
                radius = radius * 0.65f,
                center = Offset(cx, cy + radius * 0.08f)
            )
            // Swirl rings
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = radius * 0.40f,
                center = Offset(cx - radius * 0.1f, cy + radius * 0.05f),
                style = Stroke(width = 3.5f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = radius * 0.18f,
                center = Offset(cx + radius * 0.12f, cy + radius * 0.12f),
                style = Stroke(width = 3f)
            )
            // Stem
            drawLine(
                color = Color(0xFF10B981),
                start = Offset(cx, cy - radius * 0.52f),
                end = Offset(cx + radius * 0.2f, cy - radius * 0.85f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
        CardEmblem.FLAME_FIST, CardEmblem.LIGHTNING_CROWN -> {
            val flamePath = Path().apply {
                moveTo(cx, cy - radius * 0.9f)
                lineTo(cx + radius * 0.55f, cy - radius * 0.15f)
                lineTo(cx + radius * 0.22f, cy + radius * 0.1f)
                lineTo(cx + radius * 0.48f, cy + radius * 0.72f)
                lineTo(cx, cy + radius * 0.45f)
                lineTo(cx - radius * 0.48f, cy + radius * 0.72f)
                lineTo(cx - radius * 0.22f, cy + radius * 0.1f)
                lineTo(cx - radius * 0.55f, cy - radius * 0.15f)
                close()
            }
            drawPath(flamePath, color = primary)
            drawPath(flamePath, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.5f))
        }
        CardEmblem.SURGEON_ROOM -> {
            drawCircle(
                color = CyanAccent.copy(alpha = 0.35f),
                radius = radius * 0.78f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = CyanAccent,
                radius = radius * 0.78f,
                center = Offset(cx, cy),
                style = Stroke(width = 4f)
            )
            drawLine(
                color = Color.White,
                start = Offset(cx - radius * 0.45f, cy),
                end = Offset(cx + radius * 0.45f, cy),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(cx, cy - radius * 0.45f),
                end = Offset(cx, cy + radius * 0.45f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
        CardEmblem.JOESTAR_STAR -> {
            val starPath = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) radius * 0.88f else radius * 0.36f
                val angle = -PI / 2 + i * PI / 5
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(starPath, color = primary)
            drawPath(starPath, color = Color.White, style = Stroke(width = 2.5f))
        }
        CardEmblem.STAND_CLOCK -> {
            drawCircle(
                color = Color(0xFF14182B),
                radius = radius * 0.76f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = primary,
                radius = radius * 0.76f,
                center = Offset(cx, cy),
                style = Stroke(width = 5f)
            )
            drawLine(
                color = Color.White,
                start = Offset(cx, cy),
                end = Offset(cx, cy - radius * 0.50f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = primary,
                start = Offset(cx, cy),
                end = Offset(cx + radius * 0.38f, cy + radius * 0.22f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }
        CardEmblem.GOLD_ARROW -> {
            val arrowPath = Path().apply {
                moveTo(cx, cy - radius * 0.92f)
                lineTo(cx + radius * 0.55f, cy - radius * 0.1f)
                lineTo(cx + radius * 0.20f, cy - radius * 0.1f)
                lineTo(cx + radius * 0.20f, cy + radius * 0.82f)
                lineTo(cx - radius * 0.20f, cy + radius * 0.82f)
                lineTo(cx - radius * 0.20f, cy - radius * 0.1f)
                lineTo(cx - radius * 0.55f, cy - radius * 0.1f)
                close()
            }
            drawPath(arrowPath, color = GoldPrimary)
            drawPath(arrowPath, color = Color.White, style = Stroke(width = 2.5f))
        }
        CardEmblem.KILLER_SKULL -> {
            drawCircle(
                color = primary,
                radius = radius * 0.58f,
                center = Offset(cx, cy - radius * 0.08f)
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(cx - radius * 0.32f, cy + radius * 0.32f),
                size = Size(radius * 0.64f, radius * 0.32f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(Color(0xFF0B0E1A), radius * 0.14f, Offset(cx - radius * 0.22f, cy - radius * 0.08f))
            drawCircle(Color(0xFF0B0E1A), radius * 0.14f, Offset(cx + radius * 0.22f, cy - radius * 0.08f))
        }
        CardEmblem.CRAZY_HEART -> {
            val heartPath = Path().apply {
                moveTo(cx, cy + radius * 0.68f)
                cubicTo(
                    cx - radius * 1.1f, cy + radius * 0.1f,
                    cx - radius * 0.65f, cy - radius * 0.85f,
                    cx, cy - radius * 0.25f
                )
                cubicTo(
                    cx + radius * 0.65f, cy - radius * 0.85f,
                    cx + radius * 1.1f, cy + radius * 0.1f,
                    cx, cy + radius * 0.68f
                )
            }
            drawPath(heartPath, color = primary)
            drawPath(heartPath, color = Color.White, style = Stroke(width = 2.5f))
        }
        CardEmblem.STEEL_BALL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, primary, secondary),
                    center = Offset(cx - radius * 0.25f, cy - radius * 0.25f),
                    radius = radius * 0.9f
                ),
                radius = radius * 0.72f,
                center = Offset(cx, cy)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(cx - radius * 0.68f, cy - radius * 0.22f),
                size = Size(radius * 1.36f, radius * 0.44f),
                style = Stroke(width = 3f)
            )
        }
    }
}

@Composable
fun CardDetailDialog(
    card: CardDefinition,
    ownedCount: Long,
    imageUrl: String? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = VaultSurface,
            border = BorderStroke(1.5.dp, card.rarity.primaryColor.copy(alpha = 0.75f)),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = card.album.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = card.rarity.primaryColor
                        )
                        Text(
                            text = "${card.id} · ${card.formattedNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar detalle de carta",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .aspectRatio(0.70f)
                ) {
                    TcgCardFront(
                        card = card,
                        ownedCount = ownedCount,
                        imageUrl = imageUrl,
                        compact = false,
                        interactiveTilt = true,
                        onClick = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = card.quote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBadge(
                        icon = Icons.Rounded.Whatshot,
                        label = "PODER",
                        value = card.power.toString(),
                        accent = Color(0xFFFF6B6B),
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        icon = Icons.Rounded.Shield,
                        label = "DEFENSA",
                        value = card.defense.toString(),
                        accent = CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "COPIAS",
                        value = if (ownedCount > 0L) "x$ownedCount" else "0",
                        accent = GoldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VaultSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rareza: ${card.rarity.labelEs} (${card.rarity.probabilityPercent}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = card.rarity.primaryColor
                        )
                        Text(
                            text = "Repetida: +${card.rarity.duplicateCoins} mon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = VaultSurfaceElevated
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
