package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.TvChannel
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveRed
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
fun ShreyankLogoMark(
    modifier: Modifier = Modifier,
    iconSize: Dp = 40.dp,
    showWordmark: Boolean = true,
    compactWordmark: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(iconSize * 0.28f),
                    ambientColor = EmeraldPrimary,
                    spotColor = EmeraldPrimary
                )
                .clip(RoundedCornerShape(iconSize * 0.28f))
                .border(
                    width = 1.dp,
                    color = EmeraldPrimary.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(iconSize * 0.28f)
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_shreyank_icon_1797965215377),
                contentDescription = stringResource(R.string.cd_shreyank_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (showWordmark) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TvTextPrimary, fontWeight = FontWeight.Bold)) {
                        append("Shreyank")
                    }
                    withStyle(SpanStyle(color = EmeraldPrimary, fontWeight = FontWeight.Bold)) {
                        append("TV")
                    }
                },
                fontFamily = OutfitFontFamily,
                fontSize = if (compactWordmark) 20.sp else 24.sp,
                letterSpacing = (-0.5).sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TvLiveDot(
    modifier: Modifier = Modifier,
    color: Color = EmeraldPrimary,
    size: Dp = 7.dp
) {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { this.alpha = alpha }
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun TvActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = true,
    enabled: Boolean = true
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused && enabled) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tv_btn_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> TvSurfaceCard
            filled && focused -> EmeraldBright
            filled -> EmeraldPrimary
            focused -> EmeraldContainer
            else -> TvSurfaceElevated.copy(alpha = 0.9f)
        },
        label = "tv_btn_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = when {
            !enabled -> TvTextMuted
            filled -> OnEmeraldPrimary
            focused -> EmeraldBright
            else -> TvTextPrimary
        },
        label = "tv_btn_fg"
    )
    val borderStroke = when {
        focused && enabled -> BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
        !filled -> BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
        else -> null
    }

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyUp &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .focusable(enabled = enabled)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = borderStroke,
        shadowElevation = if (focused && enabled) 14.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TvCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chip_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && focused -> EmeraldBright
            selected -> EmeraldPrimary
            focused -> TvSurfaceFocused
            else -> TvSurfaceCard
        },
        label = "chip_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = when {
            selected -> OnEmeraldPrimary
            focused -> EmeraldBright
            else -> TvTextSecondary
        },
        label = "chip_fg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            focused -> EmeraldPrimary
            selected -> EmeraldPrimary
            else -> TvSurfaceBorder
        },
        label = "chip_border"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(if (focused) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
            if (count != null && count > 0) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) OnEmeraldPrimary.copy(alpha = 0.72f) else TvTextMuted
                )
            }
        }
    }
}

@Composable
fun TvChannelCard(
    channel: TvChannel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.045f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) EmeraldPrimary else TvSurfaceBorder.copy(alpha = 0.85f),
        label = "card_border"
    )
    val cardBg by animateColorAsState(
        targetValue = if (focused) TvSurfaceFocused else TvSurfaceCard,
        label = "card_bg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (focused) 18.dp else 4.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = if (focused) EmeraldPrimary else Color.Black,
                spotColor = if (focused) EmeraldPrimary else Color.Black
            )
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onPlay()
                    true
                } else {
                    false
                }
            }
            .focusable()
            .clickable(onClick = onPlay)
            .testTag("channel_card_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (focused) 2.2.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Broadcast Thumbnail Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (focused) Color(0xFF133626) else Color(0xFF0B1C14),
                                TvObsidian
                            )
                        )
                    )
            ) {
                // Subtle diagonal emerald glow behind logo
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    EmeraldDeep.copy(alpha = if (focused) 0.34f else 0.16f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Channel Logo or stylized monogram badge
                if (channel.logoUrl.isNotBlank()) {
                    AsyncImage(
                        model = channel.logoUrl,
                        contentDescription = stringResource(R.string.cd_channel_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 18.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldContainer)
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = channel.initials,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = EmeraldPrimary
                        )
                    }
                }

                // Top-left LIVE pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TvLiveDot(color = LiveRed, size = 6.dp)
                    Text(
                        text = stringResource(R.string.live_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = TvTextPrimary
                    )
                }

                // Top-right Quality badge
                if (channel.quality.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (channel.isHd) EmeraldPrimary.copy(alpha = 0.22f)
                                else Color.Black.copy(alpha = 0.65f)
                            )
                            .border(
                                1.dp,
                                if (channel.isHd) EmeraldPrimary.copy(alpha = 0.6f)
                                else Color.White.copy(alpha = 0.15f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = channel.quality.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (channel.isHd) EmeraldBright else TvTextSecondary
                        )
                    }
                }

                // Center Play indicator on focus
                if (focused) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_channel),
                            tint = OnEmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Channel Metadata Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (focused) EmeraldBright else TvTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = channel.displayCategory,
                            style = MaterialTheme.typography.bodySmall,
                            color = TvTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (channel.country.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(TvTextMuted)
                            )
                            Text(
                                text = "${channel.countryFlag} ${channel.country}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary.copy(alpha = 0.95f)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_toggle_${channel.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) EmeraldPrimary else TvTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TvShimmerPlaceholderCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TvSurfaceCard)
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(18.dp))
            .padding(bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .background(EmeraldContainer.copy(alpha = shimmerAlpha))
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth(0.7f)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(TvSurfaceElevated.copy(alpha = shimmerAlpha))
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth(0.45f)
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(TvSurfaceElevated.copy(alpha = shimmerAlpha * 0.7f))
        )
    }
}

@Composable
fun TvEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(PaddingValues(horizontal = 24.dp, vertical = 48.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(EmeraldContainer)
                .border(1.dp, EmeraldPrimary.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TvTextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TvTextSecondary
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            TvActionButton(
                text = actionLabel,
                onClick = onAction,
                filled = true
            )
        }
    }
}
