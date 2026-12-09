package com.tarot.of.moon.feature.settings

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.components.MoonConfirmDialog
import com.tarot.of.moon.core.designsystem.components.SettingsAppVersionIcon
import com.tarot.of.moon.core.designsystem.components.SettingsPrivacyShieldIcon
import com.tarot.of.moon.core.designsystem.components.SettingsResetArrowIcon
import com.tarot.of.moon.core.designsystem.components.SettingsSoundNoteIcon
import com.tarot.of.moon.core.designsystem.components.SettingsThemeCrescentIcon
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.MoonAppSettings

@Composable
fun MoonSettingsScreen(
    settings: MoonAppSettings,
    savedCount: Int,
    onToggleSound: (Boolean) -> Unit,
    onOpenThemes: () -> Unit = {},
    onClearAllReadings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPrivacyInfo by remember { mutableStateOf(false) }
    var showVersionInfo by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SettingsMinimalItem(
                label = if (settings.soundEnabled) "소리 켜짐" else "소리 꺼짐",
                labelColor = if (settings.soundEnabled) theme.uiTextCream else MoonColors.MoonMuted,
                onClick = {
                    val next = !settings.soundEnabled
                    onToggleSound(next)
                    if (next) moonAudio.playSoftTouch()
                },
                icon = { SettingsSoundNoteIcon(enabled = settings.soundEnabled, size = 28.dp) },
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
                    showPrivacyInfo = true
                },
                icon = { SettingsPrivacyShieldIcon(tint = theme.uiTextCream, size = 28.dp) },
            )

            SettingsMinimalItem(
                label = "앱버전",
                labelColor = theme.uiTextCream,
                onClick = {
                    moonAudio.playSoftTouch()
                    showVersionInfo = true
                },
                icon = { SettingsAppVersionIcon(tint = theme.uiTextCream, size = 28.dp) },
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

        if (showPrivacyInfo) {
            MoonConfirmDialog(
                title = "개인정보정책",
                body = "달의 타로는 로그인이나 외부 서버를 사용하지 않으며, 모든 리딩과 기록은 기기 내부에만 안전하게 저장됩니다.",
                confirmLabel = null,
                confirmAccent = theme.uiAccentPrimary,
                dismissLabel = "확인",
                onDismiss = { showPrivacyInfo = false },
            )
        }

        if (showVersionInfo) {
            MoonConfirmDialog(
                title = "달의 타로 · v1.0.0",
                body = null,
                confirmLabel = null,
                confirmAccent = theme.uiAccentPrimary,
                dismissLabel = "확인",
                onDismiss = { showVersionInfo = false },
            )
        }
    }
}

@Composable
private fun SettingsMinimalItem(
    label: String,
    labelColor: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 6.dp),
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
