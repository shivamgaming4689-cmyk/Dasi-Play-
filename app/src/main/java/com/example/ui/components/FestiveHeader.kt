package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.KumkumRed
import com.example.ui.theme.MangoLeafDark
import com.example.ui.theme.MangoLeafGreen
import com.example.ui.theme.MarigoldBloom
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.TurmericBright
import com.example.ui.theme.TurmericDark
import com.example.ui.theme.TurmericGold

@Composable
fun FestiveHeader(
    coins: Int,
    onCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MarigoldPrimary,
                        Color(0xFFC93B10)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding()
    ) {
        ToranBuntingStrip(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .border(2.5.dp, TurmericBright, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_desi_play_art_1796402723990),
                        contentDescription = stringResource(R.string.logo_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("header_title")
                    )
                    Text(
                        text = stringResource(R.string.header_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = TurmericBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            CoinsBadge(
                coins = coins,
                onClick = onCoinsClick
            )
        }
    }
}

@Composable
private fun CoinsBadge(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "coins_badge_scale"
    )
    val coinsAccessibilityLabel = stringResource(R.string.coins_badge_cd, coins)

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .testTag("coins_badge")
            .semantics { contentDescription = coinsAccessibilityLabel }
            .clip(RoundedCornerShape(50))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(TurmericBright, TurmericGold)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = CocoaInk),
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(TurmericDark.copy(alpha = 0.22f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = CocoaInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.coins_badge_label, coins),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = CocoaInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ToranBuntingStrip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val count = 11
        val step = width / count

        // Warm gold festive string across the top
        drawLine(
            color = TurmericBright.copy(alpha = 0.9f),
            start = Offset(0f, 3.dp.toPx()),
            end = Offset(width, 3.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )

        for (i in 0 until count) {
            val centerX = step * i + step / 2f
            val leafTopY = 3.dp.toPx()
            val leafBottomY = height - 2.dp.toPx()
            val halfLeafWidth = (step * 0.34f).coerceAtMost(14.dp.toPx())

            // Mango leaf pennant
            val leafPath = Path().apply {
                moveTo(centerX - halfLeafWidth, leafTopY)
                quadraticTo(
                    centerX - halfLeafWidth * 0.7f,
                    leafBottomY * 0.72f,
                    centerX,
                    leafBottomY
                )
                quadraticTo(
                    centerX + halfLeafWidth * 0.7f,
                    leafBottomY * 0.72f,
                    centerX + halfLeafWidth,
                    leafTopY
                )
                close()
            }
            drawPath(
                path = leafPath,
                color = if (i % 2 == 0) MangoLeafGreen else MangoLeafDark
            )

            // Marigold bloom bead between leaves
            if (i < count - 1) {
                val beadX = step * (i + 1)
                drawCircle(
                    color = if (i % 2 == 0) MarigoldBloom else KumkumRed,
                    radius = 5.dp.toPx(),
                    center = Offset(beadX, 7.dp.toPx())
                )
                drawCircle(
                    color = TurmericBright,
                    radius = 2.2.dp.toPx(),
                    center = Offset(beadX, 7.dp.toPx())
                )
            }
        }
    }
}
