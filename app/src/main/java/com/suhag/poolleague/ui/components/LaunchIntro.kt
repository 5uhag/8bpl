package com.suhag.poolleague.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.R
import com.suhag.poolleague.ui.theme.PoolTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Snappy ~740ms animated fiery 8BPL launch intro.
 * Quick fiery scale-up + flame-trail surge/flicker + subtle rotation on the fiery 8-ball,
 * then smooth fade straight into the already-mounted PLAY screen.
 */
@Composable
fun AnimatedLaunchIntro(
    onFinished: () -> Unit
) {
    val c = PoolTheme.colors
    val scale = remember { Animatable(0.48f) }
    val rotation = remember { Animatable(-24f) }
    val surgeX = remember { Animatable(-28f) }
    val surgeY = remember { Animatable(18f) }
    val flameAlpha = remember { Animatable(0f) }
    val flameScale = remember { Animatable(0.65f) }
    val flickerPhase = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Fiery surge-in (~380ms)
        launch {
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        launch {
            surgeX.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            surgeY.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            flameAlpha.animateTo(0.85f, tween(160, easing = FastOutSlowInEasing))
            flameAlpha.animateTo(0.55f, tween(110, easing = LinearEasing))
            flameAlpha.animateTo(0.82f, tween(100, easing = LinearEasing))
            flameAlpha.animateTo(0.28f, tween(140, easing = FastOutSlowInEasing))
        }
        launch {
            flameScale.animateTo(1.42f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            flickerPhase.animateTo(1f, tween(520, easing = LinearEasing))
        }
        launch {
            delay(85)
            textAlpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
        }

        // Crisp brief hold so 8BPL emblem reads clearly (~490ms elapsed)
        delay(480)

        // Smooth fade out into live Play screen (~240ms)
        launch {
            exitScale.animateTo(1.07f, tween(240, easing = FastOutSlowInEasing))
        }
        overlayAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(c.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
        ) {
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center
            ) {
                // Energetic flame-trail surge & ember flicker behind the fiery 8-ball
                Canvas(
                    modifier = Modifier
                        .size(196.dp)
                        .graphicsLayer {
                            scaleX = flameScale.value
                            scaleY = flameScale.value
                            alpha = flameAlpha.value
                        }
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFC845).copy(alpha = if (c.isDark) 0.55f else 0.42f),
                                Color(0xFFEA580C).copy(alpha = if (c.isDark) 0.36f else 0.25f),
                                Color(0xFFB43010).copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.52f
                        ),
                        center = center,
                        radius = size.minDimension * 0.52f
                    )

                    // Subtle radiating flame sparks trailing up-right
                    val p = flickerPhase.value
                    val sparkAngles = listOf(-0.4f, -0.75f, -1.05f, -0.15f, -0.6f, -0.9f)
                    sparkAngles.forEachIndexed { idx, angle ->
                        val dist = size.minDimension * (0.20f + 0.26f * ((p + idx * 0.14f) % 1f))
                        val sx = center.x + cos(angle) * dist
                        val sy = center.y + sin(angle) * dist
                        val r = (5.5f - idx * 0.5f).coerceAtLeast(2.2f) * (1f - 0.35f * p)
                        drawCircle(
                            color = if (idx % 2 == 0) Color(0xFFFFD166) else Color(0xFFF97316),
                            radius = r,
                            center = Offset(sx, sy),
                            alpha = (1f - p * 0.7f).coerceIn(0f, 1f)
                        )
                    }
                }

                // Fiery 8BPL flaming 8-ball logo (transparent cutout)
                Image(
                    painter = painterResource(id = R.drawable.ic_pool_badge),
                    contentDescription = "8BPL",
                    modifier = Modifier
                        .size(134.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            rotationZ = rotation.value
                            translationX = surgeX.value
                            translationY = surgeY.value
                        }
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "8BPL",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp,
                    fontSize = 30.sp
                ),
                color = c.textPrimary,
                modifier = Modifier.alpha(textAlpha.value)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "8-BALL POOL LEAGUE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp
                ),
                color = c.gold,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }
    }
}
