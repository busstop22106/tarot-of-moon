package com.tarot.of.moon.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.tarot.of.moon.core.data.ReadingArchiveRepository
import com.tarot.of.moon.core.designsystem.theme.Theme
import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.LocalTarotEngine
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.SavedThemeState
import com.tarot.of.moon.core.domain.SpreadPosition
import com.tarot.of.moon.core.domain.TarotDeck
import com.tarot.of.moon.feature.archive.ArchiveScreen
import com.tarot.of.moon.feature.draw.CardRevealScreen
import com.tarot.of.moon.feature.result.ReadingResultScreen
import com.tarot.of.moon.feature.settings.MoonThemeGalleryScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun sanctuaryShowsCleanHudAndOpensCompendium() {
        composeTestRule.setContent {
            Theme {
                MoonTarotRoot()
            }
        }
        composeTestRule.onNodeWithText("달의 타로").assertExists()
        composeTestRule.onNodeWithText("← 드래그 →").assertDoesNotExist()
        composeTestRule.onNodeWithText("세 장 뽑기").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("흐름 시작").assertExists()
        composeTestRule.onNodeWithContentDescription("애정 챕터 선택").assertExists()
        composeTestRule.onNodeWithContentDescription("달 궤도 아스트롤라베").assertExists()

        // Verify top-right button order: 기록 -> 도감 -> 설정
        val archiveX = composeTestRule.onNodeWithText("기록").getUnclippedBoundsInRoot().left
        val compendiumX = composeTestRule.onNodeWithText("도감").getUnclippedBoundsInRoot().left
        val settingsX = composeTestRule.onNodeWithText("설정").getUnclippedBoundsInRoot().left
        assertTrue(archiveX < compendiumX && compendiumX < settingsX)

        // Tapping title emblem toggles back and forth cleanly with Option 1 (Daily Card)
        composeTestRule.onNodeWithText("달의 타로").performClick()
        composeTestRule.onNodeWithContentDescription("오늘의 한 장 열기").assertExists()
        composeTestRule.onNodeWithText("달의 타로").performClick()
        composeTestRule.onNodeWithContentDescription("달 궤도 아스트롤라베").assertExists()

        composeTestRule.onNodeWithText("도감").assertExists().performClick()
        composeTestRule.onNodeWithText("카드 도감").assertExists()
        composeTestRule.onNodeWithText("78장").assertExists()

        // Navigate back to Sanctuary and verify free Archive (max 100) + Settings
        composeTestRule.onNodeWithContentDescription("뒤로 가기").performClick()
        composeTestRule.onNodeWithText("기록").assertExists().performClick()
        composeTestRule.onNodeWithText("달빛 기록함").assertExists()
        composeTestRule.onNodeWithText("0 / 100").assertExists()
        composeTestRule.onNodeWithText("0 / 5").assertDoesNotExist()
        composeTestRule.onNodeWithText("달빛 평생 패스").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("뒤로 가기").performClick()

        // Home remains uncluttered by theme banner; themes are opened via Settings -> 테마 변경
        composeTestRule.onNodeWithText("달빛 테마 · 깊은 밤의 달").assertDoesNotExist()

        // Open Settings screen from Home top bar (Monument Valley minimalist layout)
        composeTestRule.onNodeWithText("설정").assertExists().performClick()
        composeTestRule.onNodeWithText("소리 켜짐").assertExists()
        composeTestRule.onNodeWithText("테마 변경").assertExists()
        composeTestRule.onNodeWithText("기록 초기화").assertExists()
        composeTestRule.onNodeWithText("개인정보정책").assertExists()
        composeTestRule.onNodeWithText("앱버전").assertExists()
        composeTestRule.onNodeWithText("역방향 켜짐").assertDoesNotExist()
        composeTestRule.onNodeWithText("역방향 꺼짐").assertDoesNotExist()
        composeTestRule.onNodeWithText("초기화").assertDoesNotExist()
        composeTestRule.onNodeWithText("1.0.0").assertDoesNotExist()
        composeTestRule.onNodeWithText("개인정보 보호정책").assertDoesNotExist()
        composeTestRule.onNodeWithText("달빛 패스").assertDoesNotExist()
        composeTestRule.onNodeWithText("촉각 햅틱 진동").assertDoesNotExist()
        composeTestRule.onNodeWithText("홈 하단 화면").assertDoesNotExist()

        // Verify 앱버전 and 개인정보정책 dialogs open from their menu buttons
        composeTestRule.onNodeWithText("앱버전").performClick()
        composeTestRule.onNodeWithText("달의 타로 · v1.0.0").assertExists()
        composeTestRule.onNodeWithText("확인").performClick()

        composeTestRule.onNodeWithText("개인정보정책").performClick()
        composeTestRule.onNodeWithText("확인").performClick()

        // Clicking 테마 변경 opens Theme Gallery and Back returns to Settings
        composeTestRule.onNodeWithText("테마 변경").performClick()
        composeTestRule.onNodeWithText("달빛 테마").assertExists()
        composeTestRule.onNodeWithContentDescription("뒤로 가기").performClick()
        composeTestRule.onNodeWithText("테마 변경").assertExists()
    }

    @Test
    fun archiveDeleteShowsConfirmationModalBeforeDeleting() {
        val sample = TarotDeck.allCards.take(3)
        val reading = LocalTarotEngine.buildReading(
            drawnCards = listOf(
                DrawnCard(sample[0], false, SpreadPosition.PAST),
                DrawnCard(sample[1], false, SpreadPosition.PRESENT),
                DrawnCard(sample[2], false, SpreadPosition.FUTURE),
            ),
            intention = ReadingIntention.LOVE,
            id = "sample-delete-test",
        )
        var deletedId: String? = null
        val insights = MoonArchivePolicy.summarizeArchive(listOf(reading))

        composeTestRule.setContent {
            Theme {
                ArchiveScreen(
                    readings = listOf(reading),
                    insights = insights,
                    onOpenReading = {},
                    onDeleteReading = { deletedId = it },
                    onBack = {},
                )
            }
        }

        // Archive insights render freely when readings exist
        composeTestRule.onNodeWithText("✦ 나의 달빛 통계").assertExists()

        // Clicking delete opens confirmation popup without deleting yet
        composeTestRule.onNodeWithText("지우기").performClick()
        assertEquals(null, deletedId)
        composeTestRule.onNodeWithText("달빛 기록을 지울까요?").assertExists()
        composeTestRule.onNodeWithText("남겨두기").performClick()
        assertEquals(null, deletedId)

        // Confirming deletion in popup triggers callback
        composeTestRule.onNodeWithText("지우기").performClick()
        composeTestRule.onAllNodesWithText("지우기")[1].performClick()
        assertEquals("sample-delete-test", deletedId)
    }

    @Test
    fun readingResultShowsDeepStructuredSections() {
        val sample = TarotDeck.allCards.take(3)
        val reading = LocalTarotEngine.buildReading(
            drawnCards = listOf(
                DrawnCard(sample[0], false, SpreadPosition.PAST),
                DrawnCard(sample[1], true, SpreadPosition.PRESENT),
                DrawnCard(sample[2], false, SpreadPosition.FUTURE),
            ),
            intention = ReadingIntention.WEALTH,
        )

        composeTestRule.setContent {
            Theme {
                ReadingResultScreen(
                    result = reading,
                    focusedCardIndex = 1,
                    noteDraft = "",
                    isSaved = false,
                    openedFromArchive = false,
                    onFocusCard = {},
                    onNoteChange = {},
                    onSaveReading = {},
                    onNewRitual = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("카드의 상징과 원형").assertExists()
        composeTestRule.onNodeWithText("✦ 이 자리의 실천 조언").assertExists()
        composeTestRule.onNodeWithText("✧ 함께 살필 점").assertExists()
        composeTestRule.onNodeWithText("✦ 세 카드의 연결과 패턴 분석").assertExists()
        composeTestRule.onNodeWithText("오늘 실천할 3가지 행동").assertExists()
        composeTestRule.onNodeWithText("전체 흐름에서 경계할 점").assertExists()
    }

    @Test
    fun readingResultSavedButtonNavigatesToArchive() {
        val sample = TarotDeck.allCards.take(3)
        val reading = LocalTarotEngine.buildReading(
            drawnCards = listOf(
                DrawnCard(sample[0], false, SpreadPosition.PAST),
                DrawnCard(sample[1], false, SpreadPosition.PRESENT),
                DrawnCard(sample[2], false, SpreadPosition.FUTURE),
            ),
            intention = ReadingIntention.GENERAL,
        )
        var saveCount = 0
        var openArchiveCount = 0

        composeTestRule.setContent {
            var saved by remember { mutableStateOf(false) }
            Theme {
                ReadingResultScreen(
                    result = reading,
                    focusedCardIndex = 0,
                    noteDraft = "",
                    isSaved = saved,
                    openedFromArchive = false,
                    onFocusCard = {},
                    onNoteChange = {},
                    onSaveReading = {
                        saveCount++
                        saved = true
                    },
                    onOpenArchive = { openArchiveCount++ },
                    onNewRitual = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("달빛에 새기기").performScrollTo().performClick()
        assertEquals(1, saveCount)
        assertEquals(0, openArchiveCount)

        composeTestRule.onNodeWithText("✦ 달빛에 새겨짐").performScrollTo().performClick()
        assertEquals(1, saveCount)
        assertEquals(1, openArchiveCount)
    }

    @Test
    fun themeGalleryAllowsLivePreviewAndPurchaseFlow() {
        composeTestRule.setContent {
            var state by remember { mutableStateOf(SavedThemeState()) }
            var preview by remember { mutableStateOf(MoonThemeId.MIDNIGHT_MOON) }
            Theme {
                MoonThemeGalleryScreen(
                    themeState = state,
                    previewThemeId = preview,
                    onSelectPreview = { preview = it },
                    onApplyTheme = { state = state.copy(selectedThemeId = it) },
                    onPurchaseTheme = { id ->
                        state = state.copy(
                            selectedThemeId = id,
                            unlockedThemeIds = state.unlockedThemeIds + id,
                        )
                    },
                    onPurchaseAllBundle = {
                        state = state.copy(
                            selectedThemeId = preview,
                            unlockedThemeIds = MoonThemeId.entries.toSet(),
                        )
                    },
                    onRestorePurchases = {
                        state = state.copy(
                            unlockedThemeIds = state.unlockedThemeIds + MoonThemeId.AURORA_SANCTUARY,
                        )
                    },
                    onBack = {},
                )
            }
        }

        // Midnight Moon is unlocked and active by default
        composeTestRule.onNodeWithText("달빛 테마").assertExists()
        composeTestRule.onNodeWithText("구매 복원").assertExists()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()

        // Preview Crimson Eclipse while all 3 paid themes are locked -> bundle offer is shown
        composeTestRule.onNodeWithText("붉은 달").performClick()
        composeTestRule.onNodeWithText("개기월식 · 붉은 달").assertExists()
        composeTestRule.onNodeWithText("카드를 터치해 앞·뒷면 살펴보기").assertExists()
        composeTestRule.onNodeWithText("프리미엄 3종 한 번에 소장 · ₩2,100 (묶음 할인) ›").assertExists()
        composeTestRule.onNodeWithText("이 테마 소장하기 · ₩900").performClick()
        composeTestRule.onNodeWithText("적용 중").assertExists()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()

        // Once 1 paid theme is owned, bundle offer is hidden to prevent paying more than single prices
        composeTestRule.onNodeWithText("벚꽃 정원").performClick()
        composeTestRule.onNodeWithText("새벽 벚꽃 정원").assertExists()
        composeTestRule.onNodeWithText("프리미엄 3종 한 번에 소장 · ₩2,100 (묶음 할인) ›").assertDoesNotExist()
        composeTestRule.onNodeWithText("이 테마 소장하기 · ₩900").performClick()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()

        // Remaining single theme can be purchased individually
        composeTestRule.onNodeWithText("오로라").performClick()
        composeTestRule.onNodeWithText("북극의 오로라").assertExists()
        composeTestRule.onNodeWithText("프리미엄 3종 한 번에 소장 · ₩2,100 (묶음 할인) ›").assertDoesNotExist()
        composeTestRule.onNodeWithText("이 테마 소장하기 · ₩900").performClick()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()
    }

    @Test
    fun bundleOfferUnlocksAllThreePaidThemesWhenNoneOwned() {
        composeTestRule.setContent {
            var state by remember { mutableStateOf(SavedThemeState()) }
            var preview by remember { mutableStateOf(MoonThemeId.MIDNIGHT_MOON) }
            Theme {
                MoonThemeGalleryScreen(
                    themeState = state,
                    previewThemeId = preview,
                    onSelectPreview = { preview = it },
                    onApplyTheme = { state = state.copy(selectedThemeId = it) },
                    onPurchaseTheme = {},
                    onPurchaseAllBundle = {
                        state = state.copy(
                            selectedThemeId = preview,
                            unlockedThemeIds = MoonThemeId.entries.toSet(),
                        )
                    },
                    onRestorePurchases = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("오로라").performClick()
        composeTestRule.onNodeWithText("프리미엄 3종 한 번에 소장 · ₩2,100 (묶음 할인) ›").performClick()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()
    }

    @Test
    fun restorePurchasesButtonUnlocksOwnedThemeAfterReinstall() {
        composeTestRule.setContent {
            var state by remember { mutableStateOf(SavedThemeState()) }
            var preview by remember { mutableStateOf(MoonThemeId.MIDNIGHT_MOON) }
            Theme {
                MoonThemeGalleryScreen(
                    themeState = state,
                    previewThemeId = preview,
                    onSelectPreview = { preview = it },
                    onApplyTheme = { state = state.copy(selectedThemeId = it) },
                    onPurchaseTheme = {},
                    onPurchaseAllBundle = {},
                    onRestorePurchases = {
                        state = state.copy(
                            unlockedThemeIds = state.unlockedThemeIds + MoonThemeId.AURORA_SANCTUARY,
                        )
                    },
                    onBack = {},
                )
            }
        }

        // Before restore, Aurora is locked
        composeTestRule.onNodeWithText("오로라").performClick()
        composeTestRule.onNodeWithText("이 테마 소장하기 · ₩900").assertExists()

        // Tapping top-right 구매 복원 unlocks previously owned theme and enables Apply
        composeTestRule.onNodeWithText("구매 복원").performClick()
        composeTestRule.onNodeWithText("이 테마 적용하기").assertExists().performClick()
        composeTestRule.onNodeWithText("✦ 현재 적용 중인 테마").assertExists()
    }

    @Test
    fun cardRevealMoonHotspotOpensResultOnlyWhenAllRevealed() {
        val sample = TarotDeck.allCards.take(3)
        val drawn = listOf(
            DrawnCard(sample[0], false, SpreadPosition.PAST),
            DrawnCard(sample[1], false, SpreadPosition.PRESENT),
            DrawnCard(sample[2], false, SpreadPosition.FUTURE),
        )
        var proceedCount = 0

        composeTestRule.setContent {
            var revealed by remember { mutableStateOf(setOf(0, 1)) }
            Theme {
                CardRevealScreen(
                    intention = ReadingIntention.GENERAL,
                    cards = drawn,
                    revealedIndices = revealed,
                    onRevealCard = { revealed = revealed + it },
                    onRevealAll = { revealed = setOf(0, 1, 2) },
                    onProceedToResult = { proceedCount++ },
                    onBack = {},
                )
            }
        }

        // Before all 3 cards are open, moon hotspot is inactive and "모두 열기" triggers reveal all
        composeTestRule.onNodeWithContentDescription("초승달로 달의 해석 보기").assertDoesNotExist()
        val revealAllBounds = composeTestRule.onNodeWithText("모두 열기").assertExists().getUnclippedBoundsInRoot()
        val revealAllCenterY = (revealAllBounds.top.value + revealAllBounds.bottom.value) * 0.5f
        composeTestRule.onNodeWithText("모두 열기").performClick()
        assertEquals(0, proceedCount)

        // When all 3 cards are revealed, "달의 해석 보기" keeps the exact same vertical center as "모두 열기"
        val proceedBounds = composeTestRule.onNodeWithText("달의 해석 보기").assertExists().getUnclippedBoundsInRoot()
        val proceedCenterY = (proceedBounds.top.value + proceedBounds.bottom.value) * 0.5f
        assertTrue(
            "Expected proceedCenterY ($proceedCenterY) to match revealAllCenterY ($revealAllCenterY)",
            kotlin.math.abs(proceedCenterY - revealAllCenterY) <= 2.5f,
        )
        composeTestRule.onNodeWithContentDescription("초승달로 달의 해석 보기").assertExists().performClick()
        assertEquals(1, proceedCount)
    }

    @Test
    fun repositoryEnforcesHundredReadingCapAndAllowsUpdates() = runBlocking {
        val repository = ReadingArchiveRepository(composeTestRule.activity)
        val sample = TarotDeck.allCards.take(3)
        val drawn = listOf(
            DrawnCard(sample[0], false, SpreadPosition.PAST),
            DrawnCard(sample[1], false, SpreadPosition.PRESENT),
            DrawnCard(sample[2], false, SpreadPosition.FUTURE),
        )
        val base = LocalTarotEngine.buildReading(drawn, ReadingIntention.GENERAL)

        repository.clearAllReadings()
        try {
            repeat(100) { idx ->
                val ok = repository.saveReading(
                    base.copy(id = "cap-$idx", timestampMillis = 1_700_000_000_000L + idx),
                )
                assertTrue("Save $idx should succeed", ok)
            }
            assertEquals(100, repository.readings.value.size)

            // 101st new reading is blocked cleanly
            val blocked = repository.saveReading(
                base.copy(id = "cap-101", timestampMillis = 1_700_000_001_000L),
            )
            assertEquals(false, blocked)
            assertEquals(100, repository.readings.value.size)

            // Updating an existing saved reading succeeds without exceeding 100
            val updatedExisting = repository.saveReading(
                base.copy(id = "cap-50", timestampMillis = 1_700_000_000_050L, userNote = "메모 수정"),
            )
            assertTrue(updatedExisting)
            assertEquals(100, repository.readings.value.size)
            assertEquals("메모 수정", repository.readings.value.first { it.id == "cap-50" }.userNote)
        } finally {
            repository.clearAllReadings()
        }
    }
}
