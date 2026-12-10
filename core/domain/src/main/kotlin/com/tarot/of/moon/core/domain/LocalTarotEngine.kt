package com.tarot.of.moon.core.domain

import java.util.UUID

object LocalTarotEngine {

    private data class ColorPaletteHint(
        val name: String,
        val hex: Long,
        val moment: String,
    )

    private val elementHints = mapOf(
        TarotElement.FIRE to ColorPaletteHint("달빛 산호색", 0xFFE49A82, "해 질 녘 붉은빛이 밤으로 번지는 순간"),
        TarotElement.WATER to ColorPaletteHint("밤바다 민트색", 0xFF7AC2BA, "조용한 빗소리나 물가 옆에 머무는 밤"),
        TarotElement.AIR to ColorPaletteHint("은빛 라벤더", 0xFFB5BBE6, "창문을 열어 맑은 밤공기를 들이마실 때"),
        TarotElement.EARTH to ColorPaletteHint("샴페인 골드", 0xFFF3D593, "따뜻한 차 한 잔을 두 손에 쥔 고요한 시간"),
        TarotElement.AETHER to ColorPaletteHint("초승달 아이보리", 0xFFF6EFE2, "별빛 아래 하루의 생각을 접어 두는 자정"),
    )

    fun buildReading(
        drawnCards: List<DrawnCard>,
        intention: ReadingIntention,
        id: String = UUID.randomUUID().toString(),
        timestampMillis: Long = System.currentTimeMillis(),
        userNote: String = "",
    ): TarotReadingResult {
        require(drawnCards.size == 3) { "Three cards are required for a Moon Tarot reading." }

        val past = drawnCards[0]
        val present = drawnCards[1]
        val future = drawnCards[2]

        val majorCount = drawnCards.count { it.card.isMajor }
        val uprightCount = drawnCards.count { !it.isReversed }
        val balance = computeElementalBalance(drawnCards, majorCount, uprightCount)

        val insights = drawnCards.map { drawn ->
            CardPositionInsight(
                drawnCard = drawn,
                headline = buildPositionHeadline(drawn, intention),
                interpretation = buildCardInterpretation(drawn, intention),
                reversedLens = TarotCombinationEngine.buildReversedLens(drawn),
                symbolismNote = TarotDeepLore.buildDeepCardSymbolism(drawn.card, drawn.isReversed),
                chapterAdvice = buildSlotAdvice(drawn, intention),
                cautionNote = TarotDeepLore.buildCautionNote(drawn.card, drawn.isReversed, intention),
            )
        }

        val dominantElement = listOf(
            TarotElement.FIRE to balance.fire,
            TarotElement.WATER to balance.water,
            TarotElement.AIR to balance.air,
            TarotElement.EARTH to balance.earth,
        ).maxByOrNull { it.second }?.first ?: TarotElement.AETHER

        val title = buildReadingTitle(present, future, intention, majorCount)
        val arcSummary = buildArcSummary(past, present, future, intention, majorCount, uprightCount, dominantElement)
        val flowSignal = TarotCombinationEngine.resolveFlowSignal(past, present, future, majorCount)
        val candidVerdict = TarotCombinationEngine.buildCandidVerdict(past, present, future, intention, flowSignal)
        val connectionAnalysis = buildConnectionAnalysis(past, present, future, intention, majorCount, uprightCount)
        val innerVsOuterNote = TarotCombinationEngine.buildInnerVsOuterNote(past, present, future, intention)
        val synthesis = buildSynthesisGuidance(past, present, future, intention, dominantElement, uprightCount)
        val (doNowAction, avoidNowAction) = TarotCombinationEngine.buildDoAndAvoidNow(present, future, intention, flowSignal)
        val actionChecklist = buildActionChecklist(past, present, future, intention, dominantElement)
        val cautionSummary = buildCautionSummary(past, present, future, intention, uprightCount, dominantElement)
        val hint = elementHints[dominantElement] ?: elementHints.getValue(TarotElement.AETHER)
        val talisman = TarotCombinationEngine.buildLuckyTalisman(
            past = past,
            present = present,
            future = future,
            intention = intention,
            dominantElement = dominantElement,
            balance = balance,
        )

        return TarotReadingResult(
            id = id,
            timestampMillis = timestampMillis,
            intention = intention,
            drawnCards = drawnCards,
            title = title,
            arcSummary = arcSummary,
            flowSignal = flowSignal,
            candidVerdict = candidVerdict,
            cardInsights = insights,
            connectionAnalysis = connectionAnalysis,
            innerVsOuterNote = innerVsOuterNote,
            synthesisGuidance = synthesis,
            doNowAction = doNowAction,
            avoidNowAction = avoidNowAction,
            actionChecklist = actionChecklist,
            cautionSummary = cautionSummary,
            luckyColorName = hint.name,
            luckyColorHex = hint.hex,
            luckyMoment = hint.moment,
            luckyNumber = talisman.number,
            luckyNumberNote = talisman.numberNote,
            luckyItem = talisman.item,
            luckyItemNote = talisman.itemNote,
            luckyPlace = talisman.place,
            luckyTime = talisman.time,
            balance = balance,
            userNote = userNote,
        )
    }

    fun reconstruct(record: SavedReadingRecord): TarotReadingResult? {
        val drawn = record.cards.sortedBy { it.position.slotIndex }.mapNotNull { ref ->
            val card = TarotDeck.findById(ref.cardId) ?: return null
            DrawnCard(card = card, isReversed = ref.isReversed, position = ref.position)
        }
        if (drawn.size != 3) return null
        return buildReading(
            drawnCards = drawn,
            intention = record.intention,
            id = record.id,
            timestampMillis = record.timestampMillis,
            userNote = record.userNote,
        )
    }

    private fun computeElementalBalance(
        drawnCards: List<DrawnCard>,
        majorCount: Int,
        uprightCount: Int,
    ): ElementalBalance {
        var fire = 0.15f
        var water = 0.15f
        var air = 0.15f
        var earth = 0.15f

        drawnCards.forEachIndexed { idx, drawn ->
            val weight = when (idx) {
                1 -> 0.38f
                2 -> 0.34f
                else -> 0.28f
            } * if (drawn.card.isMajor) 1.25f else 1.0f

            when (drawn.card.tarotElement()) {
                TarotElement.FIRE -> fire += weight
                TarotElement.WATER -> water += weight
                TarotElement.AIR -> air += weight
                TarotElement.EARTH -> earth += weight
                TarotElement.AETHER -> {
                    fire += weight * 0.25f
                    water += weight * 0.25f
                    air += weight * 0.25f
                    earth += weight * 0.25f
                }
            }
        }

        val maxVal = maxOf(fire, water, air, earth, 0.01f)
        val distinctElements = drawnCards.map { it.card.tarotElement() }.distinct().size
        val resonanceBase = 68 + majorCount * 7 + uprightCount * 3 + (4 - distinctElements) * 4
        val resonance = resonanceBase.coerceIn(64, 99)

        return ElementalBalance(
            fire = (fire / maxVal).coerceIn(0.2f, 1f),
            water = (water / maxVal).coerceIn(0.2f, 1f),
            air = (air / maxVal).coerceIn(0.2f, 1f),
            earth = (earth / maxVal).coerceIn(0.2f, 1f),
            lunarResonance = resonance,
        )
    }

    private fun buildPositionHeadline(drawn: DrawnCard, intention: ReadingIntention): String {
        val dir = if (drawn.isReversed) "역방향" else "정방향"
        val key = drawn.activeKeywords.firstOrNull().orEmpty()
        return "${intention.positionLabel(drawn.position)} · $key ($dir)"
    }

    private fun buildCardInterpretation(drawn: DrawnCard, intention: ReadingIntention): String {
        val c = drawn.card
        val rev = drawn.isReversed
        val coreMeaning = c.meaning(rev)
        val deepLore = TarotDeepLore.buildDeepDomainSentence(c, rev, intention)
        val positionLead = when (intention) {
            ReadingIntention.GENERAL -> when (drawn.position) {
                SpreadPosition.PAST -> "과거의 자리에는 '${c.name}' 카드가 놓여 있습니다. "
                SpreadPosition.PRESENT -> "현재의 자리에는 '${c.name}'의 기운이 비칩니다. "
                SpreadPosition.FUTURE -> "다가올 미래에는 '${c.name}'의 흐름이 기다립니다. "
            }
            ReadingIntention.LOVE -> when (drawn.position) {
                SpreadPosition.PAST -> "지금 나의 마음을 비추는 자리에는 '${c.name}' 카드가 놓였습니다. "
                SpreadPosition.PRESENT -> "상대의 마음자리에는 '${c.name}'의 신호가 머물고 있습니다. "
                SpreadPosition.FUTURE -> "두 사람 사이 관계의 흐름에는 '${c.name}' 카드가 떴습니다. "
            }
            ReadingIntention.WORK -> when (drawn.position) {
                SpreadPosition.PAST -> "현재 내가 선 자리를 비추는 카드는 '${c.name}'입니다. "
                SpreadPosition.PRESENT -> "잡아볼 기회의 자리에는 '${c.name}'의 빛이 드리웁니다. "
                SpreadPosition.FUTURE -> "이 흐름 끝에 맺힐 결실의 자리에는 '${c.name}' 카드가 놓였습니다. "
            }
            ReadingIntention.WEALTH -> when (drawn.position) {
                SpreadPosition.PAST -> "지금의 금전 흐름을 비추는 자리에는 '${c.name}' 카드가 놓였습니다. "
                SpreadPosition.PRESENT -> "다가올 수입 기회의 자리에는 '${c.name}'의 신호가 빛납니다. "
                SpreadPosition.FUTURE -> "앞으로의 재정 전망에는 '${c.name}' 카드가 기다립니다. "
            }
        }
        val slotClose = when (intention) {
            ReadingIntention.GENERAL -> when (drawn.position) {
                SpreadPosition.PAST -> "지금까지 쌓아 온 경험과 감정의 결이 현재 선택의 밑바탕으로 이어지고 있습니다."
                SpreadPosition.PRESENT -> "지금 이 순간 내가 어떤 태도를 취하느냐에 따라 이어질 방향이 선명히 갈립니다."
                SpreadPosition.FUTURE -> "앞으로 펼쳐질 시간 속에서 이 기운을 의식하며 발걸음을 맞추면 한층 편안해집니다."
            }
            ReadingIntention.LOVE -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "감정을 억누르거나 앞서 걱정하기보다 내 진심이 무엇을 원하는지 먼저 솔직하게 들여다보세요." else "상대에게 닿고 싶은 사랑의 진심을 조심스럽지만 분명하게 확인하게 됩니다."
                SpreadPosition.PRESENT -> if (rev) "상대 역시 선뜻 속내를 드러내지 못한 채 타이밍과 거리를 재고 있을 수 있습니다." else "상대의 시선과 태도 속에 따뜻한 호감과 진심이 차분히 스며들고 있음을 보여 줍니다."
                SpreadPosition.FUTURE -> if (rev) "속도를 조금 늦추고 오해가 쌓이지 않도록 솔직하지만 부드러운 대화를 먼저 건네 보세요." else "두 사람이 같은 마음을 바라보며 자연스럽게 더 깊은 애정으로 이어질 수 있는 흐름입니다."
            }
            ReadingIntention.WORK -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "지금 맡은 일의 기반과 우선순위를 한 번 더 점검하면 불필요한 흔들림을 줄일 수 있습니다." else "그동안 쌓아 온 노력과 실력이 현재 자리에서 분명한 버팀목이 되어 주고 있습니다."
                SpreadPosition.PRESENT -> if (rev) "겉으로 보이는 조건만 좇기보다 실속과 타이밍을 꼼꼼히 가늠하며 다음 문을 여세요." else "준비된 역량을 드러내고 새로운 제안이나 결실로 연결하기 좋은 창구가 열립니다."
                SpreadPosition.FUTURE -> if (rev) "기대한 성과가 더디게 보이더라도 과정 속 빈틈을 먼저 보완하면 결과의 완성도가 높아집니다." else "그동안 기울여 온 준비가 눈에 보이는 성과와 보상으로 이어질 수 있음을 비춥니다."
            }
            ReadingIntention.WEALTH -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "들어오고 나가는 현금 흐름에 새는 부분이 없는지 지출 내역을 먼저 가볍게 살펴보세요." else "현재 가진 자원과 재정의 기반이 차분하게 자리를 잡아 가고 있음을 비춥니다."
                SpreadPosition.PRESENT -> if (rev) "당장 큰 수익을 기대하기보다 조건이 분명하고 검증된 기회부터 신중히 고르는 편이 좋습니다." else "노력의 보상이나 새로운 수입 경로로 이어질 수 있는 실속 있는 금전 기회가 다가옵니다."
                SpreadPosition.FUTURE -> if (rev) "충동적인 소비나 무리한 투자는 잠시 미루고 현금 여유를 지켜 두는 태도가 자산을 보호해 줍니다." else "꾸준한 관리가 결실을 맺으며 재정적 안정감과 풍요의 여유가 한결 두터워지는 흐름입니다."
            }
        }
        return "$positionLead$coreMeaning\n\n$deepLore $slotClose"
    }

    private fun buildSlotAdvice(drawn: DrawnCard, intention: ReadingIntention): String {
        val label = intention.positionLabel(drawn.position)
        val key = drawn.activeKeywords.firstOrNull() ?: drawn.card.name
        val rev = drawn.isReversed
        return when (intention) {
            ReadingIntention.GENERAL -> if (rev) {
                "[$label] '${key}'의 흐름이 안쪽으로 접혀 있으니 서두르기보다 관련 일정이나 마음을 하루만 차분히 다시 점검해 보세요."
            } else {
                "[$label] '${key}'의 밝은 기운을 믿고, 오늘 떠오른 작은 생각 하나를 바로 행동으로 옮겨 보세요."
            }
            ReadingIntention.LOVE -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "내 안의 불안이나 자존심을 한 겹 내려놓고 솔직한 감정부터 인정해 보세요." else "느껴지는 호감과 고마움을 작은 말이나 다정한 안부로 먼저 건네 보세요."
                SpreadPosition.PRESENT -> if (rev) "상대의 겉표정만으로 단정 짓지 말고 여유를 두고 한 번 더 다가가 보세요." else "상대가 보내는 작은 관심의 신호에 따뜻하게 화답해 주면 거리가 금세 가까워집니다."
                SpreadPosition.FUTURE -> if (rev) "결론을 급히 내리기보다 서로 편히 웃을 수 있는 가벼운 대화 자리를 만들어 보세요." else "함께 걷고 싶은 마음과 진심을 자연스럽게 공유하며 다음 단계로 나아가 보세요."
            }
            ReadingIntention.WORK -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "지금 진행 중인 일의 우선순위 3가지를 다시 적어 불필요한 소모를 줄여 보세요." else "현재 가진 강점과 성과를 정리해 주변에 분명히 드러내는 편이 유리합니다."
                SpreadPosition.PRESENT -> if (rev) "좋아 보이는 제안일수록 기한·역할·대가 조건을 문서로 명확히 확인하세요." else "망설이던 제안이나 지원, 새로운 시도가 있다면 이번 주 안에 먼저 손을 들어 보세요."
                SpreadPosition.FUTURE -> if (rev) "완벽주의로 미루기보다 작은 마감 단위부터 완료하며 완성도를 끌어올리세요." else "마무리 점검과 감사의 피드백을 더하면 예상보다 더 큰 신뢰와 결실을 얻습니다."
            }
            ReadingIntention.WEALTH -> when (drawn.position) {
                SpreadPosition.PAST -> if (rev) "최근 일주일의 고정비·구독·소액 결제 내역을 한 번 훑어 누수를 막아 보세요." else "현재 안정적인 재정 흐름을 유지할 수 있도록 저축·예산 루틴을 그대로 지켜 가세요."
                SpreadPosition.PRESENT -> if (rev) "수익성보다 원금 안전성과 유동성을 먼저 확인한 뒤 움직이세요." else "부수입, 정산, 조건 협상 등 작더라도 실익이 보이는 기회에 적극적으로 응해 보세요."
                SpreadPosition.FUTURE -> if (rev) "비상금 여유를 확보하고 큰 결제는 하루 이상 숙고한 뒤 결정하세요." else "얻은 여유를 단기 소비로 흩뿌리지 말고 장기 목표 자산으로 차곡차곡 옮겨 두세요."
            }
        }
    }

    private fun buildReadingTitle(
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        majorCount: Int,
    ): String {
        if (majorCount >= 2) {
            return when (intention) {
                ReadingIntention.GENERAL -> "깊은 궤도가 바뀌는 밤"
                ReadingIntention.LOVE -> "두 마음이 깊어지는 궤도"
                ReadingIntention.WORK -> "높은 탑을 다시 세우는 시간"
                ReadingIntention.WEALTH -> "황금빛 풍요가 모이는 밤"
            }
        }
        val futureKey = future.activeKeywords.firstOrNull() ?: future.card.name
        val presentKey = present.activeKeywords.firstOrNull() ?: present.card.name
        return "$presentKey 너머, ${futureKey}의 달빛"
    }

    private fun buildArcSummary(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        majorCount: Int,
        uprightCount: Int,
        dominantElement: TarotElement,
    ): String {
        val arcLine = when {
            majorCount == 3 -> "세 장 모두 메이저 아르카나가 등장해, 사소한 일상보다 삶의 깊은 방향 전환이 일어나는 시기임을 비춥니다."
            majorCount == 2 -> "두 장의 메이저 아르카나가 흐르며, 바깥의 변화와 내면의 선택이 동시에 맞물려 움직이고 있습니다."
            majorCount == 1 -> "한 장의 메이저 아르카나가 중심축을 잡아 주며, 일상의 작은 선택들이 의미 있는 흐름으로 모입니다."
            else -> "일상의 결을 짚어 주는 마이너 카드들이 모여, 오늘 당장 손에 잡히는 작은 실천이 흐름을 바꿈을 알려 줍니다."
        }

        val flowLine = when (intention) {
            ReadingIntention.GENERAL -> when {
                past.isReversed && !future.isReversed ->
                    "지난날의 망설임(${past.card.name})을 지나 '${future.card.name}'의 맑은 빛으로 천천히 열리는 상승 곡선입니다."
                !past.isReversed && future.isReversed ->
                    "힘차게 걸어온 흐름을 '${future.card.name}'의 자리에서 한 박자 고르며 내실을 다지면 오히려 단단해집니다."
                uprightCount == 3 ->
                    "세 장 모두 정방향으로 놓여 시야가 맑고 막힘이 적어, 마음이 향하는 쪽으로 부드럽게 걸어가기 좋습니다."
                uprightCount == 0 ->
                    "세 장이 모두 역방향으로 놓여, 바깥에서 답을 찾기보다 조용히 마음을 정돈하고 숨을 고를 때 빛이 돌아옵니다."
                else ->
                    "'${past.card.name}'에서 시작된 이야기가 '${present.card.name}'를 거쳐 '${future.card.name}'의 균형으로 이어집니다."
            }
            ReadingIntention.LOVE -> when {
                past.isReversed && !future.isReversed ->
                    "내 안의 조심스러움(${past.card.name})이 있었더라도 '${future.card.name}'의 흐름 속에서 두 사람 사이가 서서히 열립니다."
                !past.isReversed && future.isReversed ->
                    "나의 마음(${past.card.name})과 상대의 마음(${present.card.name})이 닿아 있으니 '${future.card.name}'의 조언처럼 속도만 부드럽게 맞추면 됩니다."
                uprightCount == 3 ->
                    "나의 마음, 상대의 마음, 관계의 흐름 모두 정방향으로 놓여 감정의 결이 맑고 진심이 닿기 좋은 밤입니다."
                uprightCount == 0 ->
                    "세 자리 모두 역방향으로 놓여, 겉으로 드러난 말보다 서로의 숨은 속마음을 차분히 헤아릴 때 관계가 편안해집니다."
                else ->
                    "나의 마음(${past.card.name})과 상대의 마음(${present.card.name})이 마주 서며 '${future.card.name}'의 관계 흐름으로 이어집니다."
            }
            ReadingIntention.WORK -> when {
                future.isReversed ->
                    "현재(${past.card.name})와 기회(${present.card.name})의 결이 움직이고 있으니 '${future.card.name}'가 보여 주는 결실의 조건만 꼼꼼히 다듬으면 단단해집니다."
                uprightCount == 3 ->
                    "현재·기회·결실 세 자리 모두 정방향이라 방향 감각이 또렷하고 준비한 만큼 탄탄한 성과로 이어지기 좋습니다."
                uprightCount == 0 ->
                    "세 자리 모두 역방향으로 놓여, 무리한 확장보다 기반 재정비와 리스크 관리에 집중할 때 실익을 지킬 수 있습니다."
                else ->
                    "현재의 기반(${past.card.name}) 위에서 '${present.card.name}'의 기회를 잡아 '${future.card.name}'의 결실로 이어 가는 흐름입니다."
            }
            ReadingIntention.WEALTH -> when {
                past.isReversed && !future.isReversed ->
                    "잠시 막혀 있던 금전 흐름(${past.card.name})이 서서히 풀리며 '${future.card.name}'의 안정된 전망으로 이어지는 회복 곡선입니다."
                !past.isReversed && future.isReversed ->
                    "금전 흐름(${past.card.name})과 기회(${present.card.name})의 결이 움직이고 있으니 '${future.card.name}'가 짚어 주는 지출·리스크만 관리하면 실속을 지킬 수 있습니다."
                uprightCount == 3 ->
                    "금전 흐름·수입 기회·재정 전망 세 자리 모두 정방향이라 재물 기운이 막힘없이 순환하는 길한 밤입니다."
                uprightCount == 0 ->
                    "세 자리 모두 역방향으로 놓여, 무리한 확장이나 성급한 투자보다 가진 자산을 단단히 지키는 편이 유리합니다."
                else ->
                    "현재의 금전 흐름(${past.card.name}) 위에서 '${present.card.name}'의 기회를 읽고 '${future.card.name}'의 재정 균형으로 이어 가는 흐름입니다."
            }
        }

        val elementNote = "오늘 밤 가장 짙게 감도는 기운은 '${dominantElement.koreanName}(${dominantElement.poeticEssence})'입니다."
        return "$arcLine $flowLine $elementNote"
    }

    private fun buildConnectionAnalysis(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        majorCount: Int,
        uprightCount: Int,
    ): String {
        val s0 = intention.positionLabel(SpreadPosition.PAST)
        val s1 = intention.positionLabel(SpreadPosition.PRESENT)
        val s2 = intention.positionLabel(SpreadPosition.FUTURE)

        val e0 = past.card.tarotElement()
        val e1 = present.card.tarotElement()
        val e2 = future.card.tarotElement()

        val bridgeLine = "먼저 '$s0'의 ${past.card.name}(${e0.koreanName})에서 시작된 기운이 '$s1'의 ${present.card.name}(${e1.koreanName})와 맞물리며 '$s2'의 ${future.card.name}(${e2.koreanName})로 이어지는 3단계 서사를 이루고 있습니다."

        val suitCounts = listOfNotNull(past.card.suit, present.card.suit, future.card.suit)
            .groupingBy { it }
            .eachCount()
        val dominantSuitEntry = suitCounts.maxByOrNull { it.value }
        val suitLine = when {
            dominantSuitEntry != null && dominantSuitEntry.value >= 2 -> when (dominantSuitEntry.key) {
                TarotSuit.WANDS ->
                    "완드(불) 계열 카드가 ${dominantSuitEntry.value}장 겹쳐 등장해, 생각에 머물기보다 직접 부딪치고 행동으로 옮기는 열정적 에너지가 이번 리딩 전체를 견인하고 있습니다."
                TarotSuit.CUPS ->
                    "컵(물) 계열 카드가 ${dominantSuitEntry.value}장 모여 있어, 이성적 계산보다 감정의 진심·사람 간의 온기와 직관적인 공감이 결과를 좌우합니다."
                TarotSuit.SWORDS ->
                    "소드(바람) 계열 카드가 ${dominantSuitEntry.value}장 나타나, 모호함을 걷어 내는 명확한 결단과 객관적인 사실 점검이 핵심 분기점이 됩니다."
                TarotSuit.PENTACLES ->
                    "펜타클(흙) 계열 카드가 ${dominantSuitEntry.value}장 자리 잡아, 추상적인 기대보다 눈으로 확인되는 현실 조건·시간·꾸준한 실천이 결실을 만듭니다."
            }
            majorCount >= 2 ->
                "메이저 아르카나가 ${majorCount}장이나 배치되어 사소한 하루의 사건을 넘어 삶의 태도와 방향 자체가 한 단계 성숙해지는 굵직한 전환기임을 보여 줍니다."
            else ->
                "서로 다른 원소와 수트가 고르게 섞여 있어, 감정(${TarotElement.WATER.koreanName})·행동(${TarotElement.FIRE.koreanName})·판단(${TarotElement.AIR.koreanName})·현실(${TarotElement.EARTH.koreanName}) 중 어느 한쪽에 치우치지 않는 입체적인 조율이 중요합니다."
        }

        val rankList = listOfNotNull(past.card.rank, present.card.rank, future.card.rank)
        val courtCount = rankList.count { it in 11..14 }
        val numberMatch = listOf(past.card.numericRank(), present.card.numericRank(), future.card.numericRank())
            .groupingBy { it }.eachCount().entries.firstOrNull { it.value >= 2 }

        val patternLine = when {
            numberMatch != null ->
                "또한 숫자 '${numberMatch.key}'의 공명이 겹쳐 나타나, 지금 비슷한 선택의 주제가 다른 모습으로 반복되고 있으니 이번에는 한 단계 더 성숙한 태도로 답할 때임을 일깨워 줍니다."
            courtCount >= 2 ->
                "인물(코트) 카드가 ${courtCount}장 등장해 상황 자체만큼이나 나와 연결된 핵심 인물의 성향·소통 방식이 흐름을 크게 바꾸게 됩니다."
            uprightCount == 3 ->
                "세 장 모두 정방향으로 정렬되어 에너지의 막힘이나 왜곡이 적어, 스스로 내린 판단을 믿고 부드럽게 걸어가기 좋은 맑은 배치입니다."
            uprightCount == 0 ->
                "세 장이 모두 역방향으로 놓여 바깥에서 억지로 답을 끌어내기보다 내면의 불안·지연 원인을 먼저 다독여 풀고 나아갈 때 훨씬 탄탄한 길이 열립니다."
            else ->
                "정방향과 역방향이 함께 놓여 있어, 잘 풀리는 지점은 과감히 밀고 막히거나 거꾸로 놓인 자리(${
                    listOf(past, present, future).filter { it.isReversed }.joinToString("·") { intention.positionLabel(it.position) }
                })만 한 박자 살펴 보완하면 전체 균형이 완벽히 살아납니다."
        }

        val combinationStory = TarotCombinationEngine.buildPairCombinationStory(past, present, future, intention)
        return "$bridgeLine $combinationStory\n\n$suitLine $patternLine"
    }

    private fun buildActionChecklist(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        dominantElement: TarotElement,
    ): List<String> {
        val s0 = intention.positionLabel(SpreadPosition.PAST)
        val s1 = intention.positionLabel(SpreadPosition.PRESENT)
        val s2 = intention.positionLabel(SpreadPosition.FUTURE)

        val step1 = when (intention) {
            ReadingIntention.GENERAL ->
                "$s0(${past.card.name})에서 이어진 감정의 찌꺼기나 미뤄 둔 작은 일 한 가지를 오늘 가볍게 정리하세요."
            ReadingIntention.LOVE ->
                "$s0(${past.card.name})이 비추는 내 진심('${past.activeKeywords.firstOrNull().orEmpty()}')을 스스로 인정하고 불필요한 억측은 내려놓으세요."
            ReadingIntention.WORK ->
                "$s0(${past.card.name})의 기반을 점검해 지금 가장 우선순위가 높은 핵심 과제 하나만 전면에 두세요."
            ReadingIntention.WEALTH ->
                "$s0(${past.card.name})을 기준으로 최근 일주일의 고정·변동 지출을 가볍게 확인해 흐름을 눈에 띄게 만드세요."
        }

        val step2 = when (intention) {
            ReadingIntention.GENERAL ->
                "$s1(${present.card.name})의 핵심 키워드인 '${present.activeKeywords.firstOrNull().orEmpty()}'을 의식하며 오늘 한 번만 평소와 다른 선택을 시도해 보세요."
            ReadingIntention.LOVE ->
                "$s1(${present.card.name})이 가리키는 상대의 속도와 온도('${present.activeKeywords.firstOrNull().orEmpty()}')를 존중하며 다정한 안부 한 마디를 건네 보세요."
            ReadingIntention.WORK ->
                "$s1(${present.card.name})의 창구를 열기 위해 준비한 자료·아이디어·연락 한 건을 오늘 바로 실행에 옮기세요."
            ReadingIntention.WEALTH ->
                "$s1(${present.card.name})의 기회 앞에서는 조건·기한·수익 구조를 메모로 정리한 뒤 검증된 것부터 선택하세요."
        }

        val elementMicroAction = when (dominantElement) {
            TarotElement.FIRE -> "오늘 밤 잠들기 전 내일 바로 움직일 행동 1가지를 10분 분량으로 정해 두세요."
            TarotElement.WATER -> "감정이 맑아지는 조용한 산책·샤워·음악과 함께 오늘의 기분을 한 줄 남겨 보세요."
            TarotElement.AIR -> "머릿속에 맴도는 복잡한 생각들을 3줄 이내의 문장으로 종이에 정리해 보세요."
            TarotElement.EARTH -> "책상 정리, 건강한 식사, 지출 정산처럼 손에 만져지는 현실 루틴 하나로 기운을 다지세요."
            TarotElement.AETHER -> "조급한 결론을 내리기 전 10분간 숨을 고르며 큰 그림을 조용히 바라보세요."
        }
        val step3 = "$s2(${future.card.name})의 방향을 향해 $elementMicroAction"
        return listOf(step1, step2, step3)
    }

    private fun buildCautionSummary(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        uprightCount: Int,
        dominantElement: TarotElement,
    ): String {
        val reversedCards = listOf(past, present, future).filter { it.isReversed }
        val revNote = if (reversedCards.isNotEmpty()) {
            val revNames = reversedCards.joinToString(", ") {
                "${intention.positionLabel(it.position)}의 '${it.card.name}'"
            }
            "역방향으로 놓인 ${revNames} 자리는 속도 조절과 재점검이 필요한 구간입니다. "
        } else {
            "세 카드 모두 순방향이지만 순조로울수록 확인 없는 안주는 피하는 편이 좋습니다. "
        }

        val thirdCaution = TarotDeepLore.buildCautionNote(future.card, future.isReversed, intention)
        val shadowTip = when (dominantElement) {
            TarotElement.FIRE -> "열정이 조급함이나 성급한 말로 번지지 않게 한 템포만 쉬어 가세요."
            TarotElement.WATER -> "지나친 눈치나 감정 이입으로 내 중심이 흔들리지 않게 선을 지켜 두세요."
            TarotElement.AIR -> "끝없는 생각의 꼬리물기가 결단을 막지 않도록 사실만 남기고 생각을 접으세요."
            TarotElement.EARTH -> "현실적 안전만 따지다 다가온 새 기회의 문까지 지나치지 않도록 유연함을 열어 두세요."
            TarotElement.AETHER -> "이상적인 그림만큼 오늘 당장 챙겨야 할 현실 약속도 놓치지 마세요."
        }
        return "$revNote$thirdCaution $shadowTip"
    }

    private fun buildSynthesisGuidance(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        dominantElement: TarotElement,
        uprightCount: Int,
    ): String {
        val numberMatch = listOf(past.card.numericRank(), present.card.numericRank(), future.card.numericRank())
            .groupingBy { it }.eachCount().any { it.value >= 2 }
        val numNote = if (numberMatch) {
            "같은 숫자의 카드가 겹쳐 등장해, 지금 반복되고 있는 선택의 패턴을 알아차리라는 분명한 신호가 닿았습니다. "
        } else {
            ""
        }

        val elementAdvice = when (dominantElement) {
            TarotElement.FIRE -> "작더라도 마음의 불씨를 움직이는 행동 하나를 오늘 안에 가볍게 실행해 보세요."
            TarotElement.WATER -> "논리로 다 재단하려 하지 말고, 오늘 유독 마음이 편해지는 사람과 감정을 믿어 보세요."
            TarotElement.AIR -> "머릿속을 맴도는 생각을 짧은 문장으로 적어 내려가면 엉켰던 실타래가 단번에 풀립니다."
            TarotElement.EARTH -> "큰 도약보다 오늘의 식사, 산책, 정리 정돈처럼 손에 만져지는 일상이 가장 큰 행운을 부릅니다."
            TarotElement.AETHER -> "조급한 결론을 내리지 않아도 달빛 아래 제자리를 찾아갈 시간입니다."
        }

        val intentionClose = when (intention) {
            ReadingIntention.GENERAL -> "${future.card.meaning(future.isReversed)} 세 카드가 그려낸 이 궤도는 당신이 이미 올바른 질문을 던졌음을 알려 주며, 오늘의 작은 정돈이 내일의 큰 흐름을 부드럽게 바꾸어 줄 것입니다."
            ReadingIntention.LOVE -> if (uprightCount >= 2) "다정한 안부 한 마디와 솔직한 눈맞춤이 두 사람 사이의 거리를 금세 좁혀 주며, 서로의 진심이 자연스럽게 이어질 것입니다." else "상대의 속도를 기다려 주는 고요한 여유와 다정한 배려가 결국 닫혀 있던 마음의 문을 부드럽게 움직입니다."
            ReadingIntention.WORK -> if (uprightCount >= 2) "준비해 둔 구상을 작게라도 세상에 내어놓을 때 반가운 호응이 따르며, 오늘 다진 기반이 다음 성취의 발판이 됩니다." else "완벽한 타이밍을 기다리기보다 지금 손볼 수 있는 한 가지 디테일부터 다듬을 때 흔들리지 않는 성과가 쌓입니다."
            ReadingIntention.WEALTH -> if (uprightCount >= 2) "작은 기회라도 실행에 옮기고 수입과 지출의 결을 함께 살피면 풍요가 더 빨리 안정감 있게 자리 잡습니다." else "큰 수익을 서두르기보다 불필요한 지출 한 가지를 덜어내는 차분한 선택이 결국 재정 운을 단단히 지켜 줍니다."
        }

        return "$numNote$elementAdvice $intentionClose"
    }
}
