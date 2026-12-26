package com.suhag.poolleague.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SportsBaseball
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

private data class WalkthroughSlide(
    val stepLabel: String,
    val title: String,
    val body: String,
    val hint: String,
    val icon: ImageVector
)

private val walkthroughSlides = listOf(
    WalkthroughSlide(
        stepLabel = "01 / 04 • SAVED ROSTER",
        title = "Hidden Players Page",
        body = "Long-press the top PLAY header to add, edit, delete, or transfer players between NATIVE and OVERSEAS ✈️.",
        hint = "No permanent ball numbers — pick fresh balls every session.",
        icon = Icons.Outlined.Group
    ),
    WalkthroughSlide(
        stepLabel = "02 / 04 • QUICK SETUP",
        title = "Tap-to-Select Lineup",
        body = "Pick 4, 5, or 6 players, tap each ball slot to select from your saved roster, and keep #8 locked for the defending champ.",
        hint = "Already-picked players show IN GAME to prevent duplicates.",
        icon = Icons.Outlined.SportsBaseball
    ),
    WalkthroughSlide(
        stepLabel = "03 / 04 • TAMPER LOCK",
        title = "Protect Your Stats",
        body = "Long-press the RANKS header, toggle bar, or bottom-nav RANKS tab to freeze edits, History deletes, and order overrides.",
        hint = "Use a one-tap toggle or an optional 4-digit offline PIN.",
        icon = Icons.Outlined.Lock
    ),
    WalkthroughSlide(
        stepLabel = "04 / 04 • LIVE VIEWERS",
        title = "Host-Only LAN Sync",
        body = "Share live scorecards with upcoming BREAK and IDLE players, and enable Host-Only Edit Mode so friend phones stay READ-ONLY.",
        hint = "Works 100% offline over Wi-Fi or mobile hotspot.",
        icon = Icons.Outlined.Wifi
    )
)

@Composable
fun OnboardingWalkthroughDialog(
    onFinish: () -> Unit
) {
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current
    var page by remember { mutableIntStateOf(0) }
    val isLast = page == walkthroughSlides.lastIndex

    Dialog(onDismissRequest = onFinish) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.card,
            border = BorderStroke(1.dp, c.cardBorderStrong)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedContent(
                    targetState = walkthroughSlides[page],
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "walkthroughSlide"
                ) { slide ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = slide.stepLabel,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.gold
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.goldSoft)
                                    .border(1.dp, c.goldBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slide.icon,
                                    contentDescription = null,
                                    tint = c.gold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = c.textPrimary
                        )

                        Text(
                            text = slide.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = c.inputBg,
                            border = BorderStroke(1.dp, c.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = slide.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Slide indicator dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    walkthroughSlides.indices.forEach { idx ->
                        val active = idx == page
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(4.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (active) c.gold else c.cardBorderStrong)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onFinish()
                    }) {
                        Text("SKIP", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isLast) onFinish() else page += 1
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLast) c.gold else c.accent,
                            contentColor = if (isLast) c.onGold else c.onAccent
                        )
                    ) {
                        Text(
                            text = if (isLast) "GET STARTED" else "NEXT",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
