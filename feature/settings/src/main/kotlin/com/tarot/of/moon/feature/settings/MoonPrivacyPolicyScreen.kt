package com.tarot.of.moon.feature.settings

import android.annotation.SuppressLint
import android.content.Intent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors

const val MOON_PRIVACY_POLICY_URL = "https://busstop22106.github.io/tarot-of-moon/privacy.html"

private const val PRIVACY_HOST = "busstop22106.github.io"
private const val PRIVACY_PATH_PREFIX = "/tarot-of-moon/"

@Composable
fun MoonPrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    url: String = MOON_PRIVACY_POLICY_URL,
) {
    val context = LocalContext.current
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    val isSystemDark = isSystemInDarkTheme()
    val pageBackgroundColor = remember(isSystemDark) {
        if (isSystemDark) Color(0xFF0C1226) else Color(0xFFFCFCFD)
    }

    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(
                onClick = {
                    val webView = webViewRef
                    if (webView != null && webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        onBack()
                    }
                },
            )

            Text(
                text = "개인정보정책",
                fontFamily = DisplaySerif,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = MoonColors.MoonCream,
            )

            Spacer(modifier = Modifier.width(40.dp))
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = pageBackgroundColor,
            border = BorderStroke(1.dp, theme.uiAccentPrimary.copy(alpha = 0.28f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                if (!hasError) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            @SuppressLint("ClickableViewAccessibility")
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                isVerticalScrollBarEnabled = true
                                overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
                                setOnTouchListener { v, event ->
                                    when (event.actionMasked) {
                                        MotionEvent.ACTION_DOWN,
                                        MotionEvent.ACTION_MOVE, -> v.parent?.requestDisallowInterceptTouchEvent(true)
                                        MotionEvent.ACTION_UP,
                                        MotionEvent.ACTION_CANCEL, -> v.parent?.requestDisallowInterceptTouchEvent(false)
                                    }
                                    false
                                }
                                setBackgroundColor(pageBackgroundColor.toArgb())
                                settings.apply {
                                    javaScriptEnabled = false
                                    domStorageEnabled = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    builtInZoomControls = false
                                    displayZoomControls = false
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val targetUri = request?.url ?: return true
                                        val scheme = targetUri.scheme?.lowercase()
                                        val isAllowedPrivacyPage = scheme == "https" &&
                                            targetUri.host == PRIVACY_HOST &&
                                            (targetUri.path?.startsWith(PRIVACY_PATH_PREFIX) == true)
                                        if (isAllowedPrivacyPage) {
                                            return false
                                        }
                                        if (scheme == "https" || scheme == "http" || scheme == "mailto") {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, targetUri).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    },
                                                )
                                            }
                                        }
                                        return true
                                    }

                                    override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                        isLoading = false
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?,
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                            hasError = true
                                        }
                                    }

                                    override fun onReceivedHttpError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        errorResponse: WebResourceResponse?,
                                    ) {
                                        if (request?.isForMainFrame == true &&
                                            (errorResponse?.statusCode ?: 200) >= 400
                                        ) {
                                            isLoading = false
                                            hasError = true
                                        }
                                    }
                                }
                                webViewRef = this
                                loadUrl(url)
                            }
                        },
                        update = { view ->
                            view.setBackgroundColor(pageBackgroundColor.toArgb())
                        },
                        onRelease = { view ->
                            view.stopLoading()
                            view.destroy()
                            if (webViewRef === view) {
                                webViewRef = null
                            }
                        },
                    )
                }

                if (isLoading && !hasError) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(pageBackgroundColor.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = theme.uiAccentPrimary,
                            strokeWidth = 2.5.dp,
                        )
                    }
                }

                if (hasError) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(theme.uiGlassSurface)
                            .padding(horizontal = 28.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "네트워크 연결을 확인해 주세요",
                            fontFamily = DisplaySerif,
                            fontSize = 17.sp,
                            color = theme.uiTextCream,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "달의 타로는 로그인이나 외부 서버를 사용하지 않으며, 모든 리딩과 기록은 기기 내부에만 안전하게 저장됩니다.",
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = theme.uiTextCream.copy(alpha = 0.84f),
                            textAlign = TextAlign.Center,
                        )
                        Surface(
                            onClick = {
                                moonAudio.playSoftTouch()
                                hasError = false
                                isLoading = true
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = theme.uiAccentPrimary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, theme.uiAccentPrimary.copy(alpha = 0.72f)),
                        ) {
                            Text(
                                text = "다시 시도",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = theme.uiAccentPrimary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
