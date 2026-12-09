package com.tarot.of.moon.core.designsystem.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.MoonColors

@Composable
fun MoonConfirmDialog(
    title: String? = null,
    body: String? = null,
    subjectQuote: String? = null,
    confirmLabel: String? = null,
    confirmAccent: Color = MoonColors.DustyRose,
    dismissLabel: String = "취소",
    crest: (@Composable () -> Unit)? = null,
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val moonAudio = LocalMoonAudio.current

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f)
            .background(Color(0x45040712))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(horizontal = 30.dp),
        contentAlignment = Alignment.Center,
    ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xF6101631),
                border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (crest != null) {
                        crest()
                    } else {
                        // Subtle nocturnal crescent-dot ornament matching app mood
                        Canvas(modifier = Modifier.size(22.dp)) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            drawCircle(
                                color = MoonColors.CrescentGold.copy(alpha = 0.22f),
                                radius = size.minDimension * 0.48f,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = MoonColors.CrescentGold,
                                radius = size.minDimension * 0.16f,
                                center = Offset(cx, cy),
                            )
                        }
                    }

                    if (!title.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = title,
                            fontFamily = DisplaySerif,
                            fontSize = 17.5.sp,
                            letterSpacing = 0.6.sp,
                            color = MoonColors.MoonCream,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (!subjectQuote.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = subjectQuote,
                            fontFamily = DisplaySerif,
                            fontSize = 13.5.sp,
                            color = MoonColors.CrescentGold,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (!body.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(if (title.isNullOrBlank()) 12.dp else 8.dp))

                        Text(
                            text = body,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            color = MoonColors.MoonSilver,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = {
                                moonAudio.playSoftTouch()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MoonColors.CardGlass,
                            border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
                        ) {
                            Text(
                                text = dismissLabel,
                                fontSize = 13.sp,
                                color = MoonColors.MoonCream,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 11.dp),
                            )
                        }

                        if (confirmLabel != null) {
                            Surface(
                                onClick = {
                                    moonAudio.playSoftTouch()
                                    onConfirm()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = confirmAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, confirmAccent.copy(alpha = 0.85f)),
                            ) {
                                Text(
                                    text = confirmLabel,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = confirmAccent,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 11.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
}
