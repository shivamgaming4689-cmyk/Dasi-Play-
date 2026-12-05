package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.GilliTerracottaStart
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.PeacockSecondary
import com.example.ui.theme.RajaCrimsonStart
import com.example.ui.theme.TurmericBright

private val chitSealColors = listOf(
    RajaCrimsonStart,
    PeacockSecondary,
    MarigoldPrimary,
    GilliTerracottaStart
)

private val chitRestAngles = listOf(-2.5f, 2.2f, 2.0f, -2.4f)

@Composable
fun FoldedChitCard(
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chit_press_scale_$index"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "chit_float_$index")
    val wobble by infiniteTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500 + (index * 180),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chit_wobble_$index"
    )

    val sealColor = chitSealColors[index % chitSealColors.size]
    val baseAngle = chitRestAngles[index % chitRestAngles.size]
    val chitNumber = index + 1
    val chitAccessibilityText = stringResource(R.string.rmcs_chit_cd, chitNumber)
    val shape = RoundedCornerShape(22.dp)

    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 7.dp,
            pressedElevation = 2.dp
        ),
        border = BorderStroke(1.5.dp, sealColor.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = modifier
            .aspectRatio(1.05f)
            .rotate(baseAngle + wobble)
            .scale(pressScale)
            .testTag("chit_$index")
            .semantics { contentDescription = chitAccessibilityText }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = sealColor),
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFFDF7),
                            Color(0xFFFFF2D9),
                            Color(0xFFF6DFB8)
                        )
                    )
                )
        ) {
            // Draw realistic paper creases & folded top-right flap
            Canvas(modifier = Modifier.fillMaxSize()) {
                val creaseColor = Color(0xFFD9B684).copy(alpha = 0.55f)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                // Horizontal & vertical center fold creases
                drawLine(
                    color = creaseColor,
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.5f),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dashEffect
                )
                drawLine(
                    color = creaseColor,
                    start = Offset(size.width * 0.5f, 0f),
                    end = Offset(size.width * 0.5f, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dashEffect
                )

                // Top-right folded corner triangle
                val foldSize = 32.dp.toPx()
                val flapPath = Path().apply {
                    moveTo(size.width - foldSize, 0f)
                    lineTo(size.width, foldSize)
                    lineTo(size.width - foldSize, foldSize)
                    close()
                }
                drawPath(path = flapPath, color = Color(0xFFE7C796))

                val cornerMaskPath = Path().apply {
                    moveTo(size.width - foldSize, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, foldSize)
                    close()
                }
                drawPath(path = cornerMaskPath, color = sealColor.copy(alpha = 0.22f))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Festive wax seal emblem
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    sealColor.copy(alpha = 0.92f),
                                    sealColor
                                )
                            )
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = TurmericBright,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.rmcs_chit_label, chitNumber),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CocoaInk
                )

                Text(
                    text = stringResource(R.string.rmcs_chit_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = CocoaMuted
                )
            }
        }
    }
}
