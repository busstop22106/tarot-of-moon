package com.tarot.of.moon.feature.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.components.MoonConfirmDialog
import com.tarot.of.moon.core.designsystem.components.SettingsAppVersionIcon
import com.tarot.of.moon.core.designsystem.components.SettingsPrivacyShieldIcon
import com.tarot.of.moon.core.designsystem.components.SettingsResetArrowIcon
import com.tarot.of.moon.core.designsystem.components.SettingsSfxWaveIcon
import com.tarot.of.moon.core.designsystem.components.SettingsSoundNoteIcon
import com.tarot.of.moon.core.designsystem.components.SettingsThemeCrescentIcon
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.MoonAppSettings

fun formatMoonAppVersionName(versionCode: Long): String {
    val safeCode = versionCode.coerceAtLeast(0L)
    val major = 1L + (safeCode / 100L)
    val minor = (safeCode / 10L) % 10L
    val patch = safeCode % 10L
    return "$major.$minor.$patch"
}

@Composable
private fun rememberMoonAppVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            formatMoonAppVersionName(versionCode)
        }.getOrDefault("1.0.0")
    }
}

@Composable
fun MoonSettingsScreen(
    settings: MoonAppSettings,
    savedCount: Int,
    onToggleBgm: (Boolean) -> Unit = {},
    onToggleSound: (Boolean) -> Unit,
    onOpenThemes: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    onClearAllReadings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    val appVersionName = rememberMoonAppVersionName()
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        // Minimal Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(onClick = onBack)

            Text(
                text = "설정",
                fontFamily = DisplaySerif,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = MoonColors.MoonCream,
            )

            Spacer(modifier = Modifier.width(40.dp))
        }

        // Monument Valley inspired minimalist centered vertical list
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SettingsMinimalItem(
                label = if (settings.bgmEnabled) "배경음 켜짐" else "배경음 꺼짐",
                labelColor = if (settings.bgmEnabled) theme.uiTextCream else MoonColors.MoonMuted,
                onClick = {
                    val next = !settings.bgmEnabled
                    onToggleBgm(next)
                    moonAudio.playSoftTouch()
                },
                icon = { SettingsSoundNoteIcon(enabled = settings.bgmEnabled, size = 28.dp) },
            )

            SettingsMinimalItem(
                label = if (settings.soundEnabled) "효과음 켜짐" else "효과음 꺼짐",
                labelColor = if (settings.soundEnabled) theme.uiTextCream else MoonColors.MoonMuted,
                onClick = {
                    val next = !settings.soundEnabled
                    onToggleSound(next)
                    if (next) moonAudio.playSoftTouch()
                },
                icon = { SettingsSfxWaveIcon(enabled = settings.soundEnabled, size = 28.dp) },
            )

            SettingsMinimalItem(
                label = "테마 변경",
                labelColor = theme.uiTextCream,
                onClick = {
                    moonAudio.playSoftTouch()
                    onOpenThemes()
                },
                icon = {
                    SettingsThemeCrescentIcon(
                        accentColor = theme.uiAccentPrimary,
                        tint = theme.uiTextCream,
                        size = 28.dp,
                    )
                },
            )

            SettingsMinimalItem(
                label = "기록 초기화",
                labelColor = theme.uiTextCream,
                onClick = {
                    moonAudio.playSoftTouch()
                    showResetConfirm = true
                },
                icon = { SettingsResetArrowIcon(tint = theme.uiTextCream, size = 28.dp) },
            )

            SettingsMinimalItem(
                label = "개인정보정책",
                labelColor = theme.uiTextCream,
                onClick = {
                    moonAudio.playSoftTouch()
                    onOpenPrivacyPolicy()
                },
                icon = { SettingsPrivacyShieldIcon(tint = theme.uiTextCream, size = 28.dp) },
            )

            SettingsMinimalItem(
                label = "앱버전 v$appVersionName",
                labelColor = theme.uiTextCream,
                onClick = null,
                icon = {
                    SettingsAppVersionIcon(
                        tint = theme.uiTextCream,
                        size = 28.dp,
                    )
                },
            )
        }
        }

        if (showResetConfirm) {
            MoonConfirmDialog(
                title = "기록 초기화",
                body = if (savedCount > 0) {
                    "저장된 달빛 기록 ${savedCount}개를 모두 지울까요?"
                } else {
                    "현재 저장된 기록이 없습니다."
                },
                confirmLabel = if (savedCount > 0) "초기화" else null,
                confirmAccent = MoonColors.DustyRose,
                dismissLabel = if (savedCount > 0) "취소" else "닫기",
                onConfirm = {
                    onClearAllReadings()
                    showResetConfirm = false
                },
                onDismiss = { showResetConfirm = false },
            )
        }
    }
}

@Composable
private fun SettingsMinimalItem(
    label: String,
    labelColor: Color,
    onClick: (() -> Unit)?,
    icon: @Composable () -> Unit,
) {
    val itemModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    Column(
        modifier = itemModifier.padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(
            text = label,
            fontSize = 13.5.sp,
            letterSpacing = 0.8.sp,
            color = labelColor,
            textAlign = TextAlign.Center,
        )
    }
}
