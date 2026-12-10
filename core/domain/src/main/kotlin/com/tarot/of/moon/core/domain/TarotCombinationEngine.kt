package com.tarot.of.moon.core.domain

internal object TarotCombinationEngine {

    private val stronglyPositiveIds = setOf(
        "major-1", "major-3", "major-6", "major-7", "major-10", "major-17", "major-19", "major-21",
        "cups-1", "cups-2", "cups-3", "cups-6", "cups-9", "cups-10",
        "wands-1", "wands-3", "wands-4", "wands-6",
        "pentacles-1", "pentacles-3", "pentacles-9", "pentacles-10",
        "swords-1",
    )

    private val challengingIds = setOf(
        "major-15", "major-16", "major-18",
        "swords-3", "swords-5", "swords-7", "swords-8", "swords-9", "swords-10",
        "cups-5", "cups-8",
        "pentacles-5",
        "wands-5", "wands-10",
    )

    private val releaseOnReverseIds = setOf(
        "major-15", "major-18", "swords-8", "swords-9", "swords-10", "wands-10", "pentacles-5",
    )

    fun cardPolarity(card: TarotCard, isReversed: Boolean): Int {
        val base = when (card.id) {
            in stronglyPositiveIds -> 2
            in challengingIds -> -2
            "major-0", "major-4", "major-5", "major-8", "major-11", "major-14", "major-20" -> 1
            "major-2", "major-9", "major-12", "major-13" -> 0
            else -> when (card.suit) {
                TarotSuit.CUPS, TarotSuit.PENTACLES, TarotSuit.WANDS -> 1
                TarotSuit.SWORDS -> 0
                null -> 0
            }
        }
        if (!isReversed) return base
        return when {
            card.id in releaseOnReverseIds -> 1
            base >= 2 -> -1
            base == 1 -> -1
            base == 0 -> -1
            else -> -2
        }
    }

    fun buildReversedLens(drawn: DrawnCard): String {
        if (!drawn.isReversed) return ""
        val card = drawn.card
        return when {
            card.id in releaseOnReverseIds ->
                "해방·반전 신호 — 본래 부담이 큰 카드가 역방향으로 놓여, 오히려 막혀 있던 불안이나 굴레에서 서서히 빠져나오는 국면을 뜻합니다."
            card.suit == TarotSuit.CUPS || card.id in setOf("major-2", "major-6", "major-9", "major-17") ->
                "감정의 내면화 — 마음이 아예 없다는 뜻이 아니라, 자존심·불안·눈치 때문에 진심을 겉으로 드러내지 못하고 안으로 삭이고 있는 상태입니다."
            card.suit == TarotSuit.PENTACLES || card.id in setOf("major-3", "major-4", "major-10", "major-12") ->
                "에너지 지연 — 흐름이 완전히 무산된 것이 아니라 현실 조건과 타이밍이 아직 덜 익어 속도가 늦춰진 구간입니다. 조급히 밀면 손해를 봅니다."
            else ->
                "과잉과 마찰 — 의지나 생각이 한쪽으로 과하게 쏠려 균형이 흐트러진 상태입니다. 강하게 밀어붙일수록 반발이 커지니 힘을 빼고 방향부터 잡아야 합니다."
        }
    }

    fun resolveFlowSignal(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        majorCount: Int,
    ): ReadingFlowSignal {
        val p0 = cardPolarity(past.card, past.isReversed)
        val p1 = cardPolarity(present.card, present.isReversed)
        val p2 = cardPolarity(future.card, future.isReversed)
        val total = p0 + p1 + p2

        return when {
            p0 <= -1 && p2 >= 1 -> ReadingFlowSignal.TURNING_POINT
            p0 >= 1 && p2 <= -2 -> ReadingFlowSignal.CAUTIOUS
            total >= 3 && p2 >= 1 -> ReadingFlowSignal.FAVORABLE
            total <= -2 || p2 <= -2 -> ReadingFlowSignal.CAUTIOUS
            majorCount >= 2 && p2 >= 0 -> ReadingFlowSignal.TURNING_POINT
            else -> ReadingFlowSignal.MEASURED
        }
    }

    fun buildCandidVerdict(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        signal: ReadingFlowSignal,
    ): String {
        val s1 = intention.positionLabel(SpreadPosition.PRESENT)
        val s2 = intention.positionLabel(SpreadPosition.FUTURE)
        return when (signal) {
            ReadingFlowSignal.FAVORABLE -> when (intention) {
                ReadingIntention.GENERAL ->
                    "망설일 이유가 적은 맑은 흐름입니다. '${present.card.name}'의 기세를 타고 미뤄 둔 결정을 실행에 옮기면 '${future.card.name}'의 결실로 자연스럽게 이어집니다."
                ReadingIntention.LOVE ->
                    "두 사람의 결이 긍정적으로 맞물려 있습니다. 재고 따지며 타이밍을 흘려보내기보다, 지금 가벼운 진심과 호감을 먼저 표현하는 쪽이 관계를 한 단계 끌어올립니다."
                ReadingIntention.WORK ->
                    "추진해도 좋은 확실한 탄력이 붙어 있습니다. 지금 준비한 실력과 카드를 숨기지 말고 제안·지원·실행으로 먼저 승부를 거는 편이 유리합니다."
                ReadingIntention.WEALTH ->
                    "재정 기운이 막힘없이 순환하는 편입니다. 검증된 수입 기회나 조건 협상이라면 지나치게 주저하지 말고 실속 있게 챙겨 두세요."
            }
            ReadingFlowSignal.TURNING_POINT -> when (intention) {
                ReadingIntention.GENERAL ->
                    "초반의 답답함(${past.card.name})을 지나 '${future.card.name}'에서 흐름이 돌아서는 전환점입니다. 지금 당장의 흔들림만 보고 성급히 포기하지 마세요."
                ReadingIntention.LOVE ->
                    "엇갈림이나 조심스러움(${past.card.name})이 있었지만 '$s2'의 '${future.card.name}'가 반전의 실마리를 비춥니다. 단, 예전과 똑같은 방식이 아니라 태도를 한 끗 바꿔야 흐름이 열립니다."
                ReadingIntention.WORK ->
                    "정체돼 보이던 흐름이 '$s1'의 '${present.card.name}'를 계기로 방향을 트는 국면입니다. 기존 방식을 고집하기보다 새 조건에 빠르게 올라타는 쪽이 승기를 잡습니다."
                ReadingIntention.WEALTH ->
                    "막혀 있던 금전 흐름(${past.card.name})이 바닥을 다지고 회복으로 돌아서는 변곡점입니다. 새는 지출만 정리하면 '$s2'의 안정세가 빠르게 살아납니다."
            }
            ReadingFlowSignal.MEASURED -> when (intention) {
                ReadingIntention.GENERAL ->
                    "무조건 낙관할 흐름도, 접어야 할 흐름도 아닙니다. 핵심 변수인 '${present.card.name}'의 조건과 타이밍을 냉정히 확인한 뒤 움직여야 손실 없이 원하는 결과를 얻습니다."
                ReadingIntention.LOVE ->
                    "감정만으로 밀어붙이면 엇박자가 나기 쉬운 구간입니다. 상대(${present.card.name})의 속도와 신호를 먼저 확인하고, 내 페이스를 유지하며 거리를 조율하세요."
                ReadingIntention.WORK ->
                    "기회는 열려 있지만 세부 조건에 빈틈이 숨어 있을 수 있습니다. 겉으로 보이는 명분보다 역할·기한·보상을 문서로 확인한 뒤 결정하는 편이 안전합니다."
                ReadingIntention.WEALTH ->
                    "수익과 리스크가 반반씩 섞여 있습니다. 한 번에 크게 베팅하기보다 현금 여유를 확보한 상태에서 확실한 조건만 분할로 접근하세요."
            }
            ReadingFlowSignal.CAUTIOUS -> when (intention) {
                ReadingIntention.GENERAL ->
                    "솔직히 지금 당장 무리해서 밀어붙이면 에너지만 소모하기 쉽습니다. '${future.card.name}'가 경고하는 변수부터 정리하고 한 템포 멈춰 판을 다시 짜는 편이 훨씬 유리합니다."
                ReadingIntention.LOVE ->
                    "희망만 앞세워 먼저 매달리면 오히려 주도권과 마음을 다치기 쉬운 배치입니다. 지금은 상대의 반응을 억지로 끌어내기보다 기대치를 낮추고 내 중심을 지키는 거리 두기가 먼저입니다."
                ReadingIntention.WORK ->
                    "지금 조건 그대로 밀고 가면 예상치 못한 마찰이나 피로가 커질 가능성이 높습니다. 무리한 확장·이직·계약은 잠시 보류하고, 내 실속과 방어선부터 점검하세요."
                ReadingIntention.WEALTH ->
                    "공격적인 투자나 충동 지출은 손실로 이어지기 쉬운 경고 흐름입니다. 당장은 수익을 노리기보다 지출 차단과 원금 방어에 집중하는 것이 가장 큰 이득입니다."
            }
        }
    }

    fun buildPairCombinationStory(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
    ): String {
        val e0 = past.card.tarotElement()
        val e1 = present.card.tarotElement()
        val e2 = future.card.tarotElement()
        val p0 = cardPolarity(past.card, past.isReversed)
        val p2 = cardPolarity(future.card, future.isReversed)

        val trajectoryNote = when {
            p0 <= -1 && p2 >= 1 ->
                "앞자리의 부담(${past.card.name})이 끝자리(${future.card.name})에서 풀리며 반전되는 상승 서사입니다. 과거의 시행착오가 오히려 지금의 해답을 만드는 밑거름이 됩니다."
            p0 >= 1 && p2 <= -1 ->
                "초반 기세(${past.card.name})는 좋았지만 끝자리(${future.card.name})로 갈수록 방심이나 조건 누락으로 힘이 빠질 수 있는 조합입니다. 막판 디테일 관리가 성패를 가릅니다."
            p0 <= -1 && p2 <= -1 ->
                "앞선 고민(${past.card.name})이 해결되지 않은 채 다음 자리(${future.card.name})까지 이어지는 구조입니다. 같은 대응을 반복하면 결과도 같으니 판 자체를 잠시 멈추고 방식을 바꿔야 합니다."
            else ->
                "'${past.card.name}'의 원인이 '${present.card.name}'에서 구체적인 선택으로 드러나며 '${future.card.name}'의 결과로 차분히 이어지는 흐름입니다."
        }

        val elementPair = setOf(e0, e1, e2).filter { it != TarotElement.AETHER }.toSet()
        val chemistryNote = when {
            TarotElement.FIRE in elementPair && TarotElement.WATER in elementPair ->
                "불(행동)과 물(감정)이 함께 놓여 마음은 급하게 앞서는데 속마음은 쉽게 흔들리는 '증기 조합'입니다. 감정적 말실수만 피하면 뜨거운 추진력으로 바뀝니다."
            TarotElement.AIR in elementPair && TarotElement.WATER in elementPair ->
                "바람(이성)과 물(감정)이 맞물려 머릿속 계산과 마음의 끌림이 줄다리기하는 조합입니다. 모호한 추측 대신 짧은 사실 확인 한 번이 갈등을 끊어 줍니다."
            TarotElement.FIRE in elementPair && TarotElement.AIR in elementPair ->
                "불(추진)과 바람(결단)이 겹쳐 전개 속도가 매우 빠른 조합입니다. 돌파력은 뛰어나지만 상대나 주변의 속도를 놓치지 않도록 한 박자만 숨을 고르세요."
            TarotElement.WATER in elementPair && TarotElement.EARTH in elementPair ->
                "물(신뢰)과 흙(현실)이 만나 감정적 진심이 실제 약속과 안정된 결과로 뿌리내리는 탄탄한 조합입니다. 꾸준함이 가장 큰 무기가 됩니다."
            TarotElement.AIR in elementPair && TarotElement.EARTH in elementPair ->
                "바람(판단)과 흙(조건)이 지배적이라 감상보다 현실적 손익·기준·약속 이행 여부가 결과를 가릅니다. 냉정하고 투명한 기준을 세울수록 유리합니다."
            TarotElement.FIRE in elementPair && TarotElement.EARTH in elementPair ->
                "불(의지)과 흙(실행)이 조화를 이루어 머릿속 계획을 눈에 보이는 성과와 보상으로 끌어올리는 실전형 조합입니다."
            else -> ""
        }

        val domainHint = if (intention == ReadingIntention.LOVE && (present.card.suit == TarotSuit.SWORDS || present.card.suit == TarotSuit.PENTACLES)) {
            " 특히 상대 자리(${present.card.name})에 이성·현실 계열 카드가 놓여 감정 표현보다 현실 상황과 계산이 앞서 움직이고 있습니다."
        } else {
            ""
        }

        return listOf(trajectoryNote, chemistryNote).filter { it.isNotBlank() }.joinToString(" ") + domainHint
    }

    fun buildInnerVsOuterNote(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
    ): String {
        val p0 = cardPolarity(past.card, past.isReversed)
        val p1 = cardPolarity(present.card, present.isReversed)
        return when (intention) {
            ReadingIntention.LOVE -> {
                val myTemp = if (past.card.tarotElement() in setOf(TarotElement.FIRE, TarotElement.WATER) && !past.isReversed) "적극적" else "신중·방어적"
                val theirTemp = if (present.card.tarotElement() in setOf(TarotElement.FIRE, TarotElement.WATER) && !present.isReversed) "열린 편" else "계산·관망 중"
                when {
                    myTemp == "적극적" && theirTemp == "계산·관망 중" ->
                        "나는 '${past.card.name}'처럼 감정이 먼저 움직이고 있지만, 상대('${present.card.name}')는 겉으로 감정을 아끼며 현실 조건·자존심·타이밍을 재고 있는 온도차가 보입니다. 먼저 확인받으려 다그치면 상대가 뒤로 물러설 수 있으니 여유를 남기세요."
                    myTemp == "신중·방어적" && theirTemp == "열린 편" ->
                        "상대('${present.card.name}')는 의외로 호감의 문을 열고 있는데, 오히려 내 쪽('${past.card.name}')에서 상처받을까 봐 방어벽을 치거나 지레짐작하고 있을 수 있습니다. 한 겹만 경계를 낮춰 반응해 보세요."
                    p0 >= 1 && p1 >= 1 ->
                        "나의 마음('${past.card.name}')과 상대의 마음('${present.card.name}') 모두 같은 방향을 향하고 있습니다. 겉으로만 눈치 보며 시간을 끌기보다 가벼운 약속이나 다정한 연락으로 물꼬를 트기 좋은 타이밍입니다."
                    else ->
                        "두 사람 모두 겉으로 내색하는 태도와 진짜 속마음 사이에 간극이 있습니다. 상대의 짧은 말투나 SNS 반응에 의미를 부여하기보다, 실제 시간과 행동을 쓰는지를 기준으로 차분히 지켜보세요."
                }
            }
            ReadingIntention.WORK -> when {
                p0 >= 1 && p1 <= 0 ->
                    "겉으로 보이는 역량과 기반('${past.card.name}')은 충분하지만, 눈앞의 기회('${present.card.name}')에는 숨은 업무량이나 불명확한 조건이 섞여 있을 수 있습니다. 겉포장보다 실속 조건을 따져 보세요."
                p0 <= 0 && p1 >= 1 ->
                    "스스로는 아직 준비가 부족하다고 느낄 수 있지만('${past.card.name}'), 바깥에서 열리는 기회('${present.card.name}')는 의외로 당신의 가능성을 높게 평가하고 있습니다. 과소평가로 기회를 흘려보내지 마세요."
                else ->
                    "겉으로 드러나는 성과만큼이나 내부 우선순위('${past.card.name}')와 실제 실행 창구('${present.card.name}')의 합을 맞추는 것이 이번 성취의 핵심 변수입니다."
            }
            ReadingIntention.WEALTH -> when {
                p1 >= 1 && future.isReversed ->
                    "겉으로는 수익 기회('${present.card.name}')가 매력적으로 보이지만, 뒤따르는 전망('${future.card.name}')이 역방향이라 숨은 비용이나 변동성을 놓치기 쉽습니다. 이익보다 빠져나갈 구멍부터 계산하세요."
                p0 <= 0 && p1 >= 1 ->
                    "지금 체감하는 자금 여유는 빡빡해도('${past.card.name}'), 새 수입·정산·협상의 실마리('${present.card.name}')가 열리고 있습니다. 작은 실익부터 챙기면 흐름이 바뀝니다."
                else ->
                    "겉으로 들어오는 금액보다 실제로 내 손에 남는 순흐름('${past.card.name}' → '${future.card.name}')을 기준으로 소비와 투자 비중을 나누는 태도가 재정을 지켜 줍니다."
            }
            ReadingIntention.GENERAL -> when {
                present.isReversed ->
                    "겉으로 보이는 상황보다 '${present.card.name}'(역방향)가 가리키는 내면의 피로·미뤄 둔 감정이 실제 판단에 더 큰 영향을 주고 있습니다. 바깥을 탓하기 전에 내 컨디션과 진짜 욕구부터 분리해 보세요."
                else ->
                    "눈앞의 현상('${present.card.name}')이 곧장 결론이 아니라 '${past.card.name}'에서 쌓인 습관이 '${future.card.name}'로 이어지는 과정입니다. 겉모습에 흔들리지 말고 핵심 패턴을 붙잡으세요."
            }
        }
    }

    fun buildDoAndAvoidNow(
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        signal: ReadingFlowSignal,
    ): Pair<String, String> {
        val presentKey = present.activeKeywords.firstOrNull() ?: present.card.name
        return when (intention) {
            ReadingIntention.LOVE -> when (signal) {
                ReadingFlowSignal.FAVORABLE -> Pair(
                    "부담 없는 안부나 구체적인 만남 제안 하나를 오늘 먼저 가볍게 건네 보세요.",
                    "마음이 있는데도 자존심 때문에 차갑게 밀어내거나 답을 미루는 밀당은 피하세요.",
                )
                ReadingFlowSignal.CAUTIOUS -> Pair(
                    "연락 빈도나 감정의 초점을 상대가 아닌 내 일상 루틴으로 잠시 되돌려 주도권을 지키세요.",
                    "답장이 늦다고 연달아 연락하거나, 지금 당장 관계의 결론을 따져 묻는 행동은 절대 피하세요.",
                )
                else -> Pair(
                    "'$presentKey'의 결을 살려 상대의 실제 행동 패턴을 관찰하며 짧은 다정함만 유지하세요.",
                    "확인되지 않은 추측으로 서운함을 쏟아내거나 혼자 시나리오를 단정 짓는 행동은 피하세요.",
                )
            }
            ReadingIntention.WORK -> when (signal) {
                ReadingFlowSignal.FAVORABLE -> Pair(
                    "준비한 결과물·제안·지원 중 가장 자신 있는 1건을 오늘 바로 실행해 눈에 보이게 드러내세요.",
                    "더 완벽해질 때까지 기다리겠다며 결정적인 타이밍을 스스로 미루는 행동은 피하세요.",
                )
                ReadingFlowSignal.CAUTIOUS -> Pair(
                    "진행 중인 일의 핵심 1순위만 남기고, 계약·일정·역할의 빈틈을 문서로 먼저 정리하세요.",
                    "감정적으로 일을 덮거나 충분한 검토 없이 새로운 책임·무리한 약속을 떠안는 것은 피하세요.",
                )
                else -> Pair(
                    "'${present.card.name}'가 비추는 기회를 잡기 전에 핵심 조건(기한·보상·역할) 3가지만 먼저 확인하세요.",
                    "남의 속도에 휘둘려 내 기준 없이 급하게 승낙하거나 반대로 아무 질문 없이 넘기는 태도는 피하세요.",
                )
            }
            ReadingIntention.WEALTH -> when (signal) {
                ReadingFlowSignal.FAVORABLE -> Pair(
                    "들어올 정산·부수입·조건 협상 등 실익이 보이는 1건을 바로 정리하고 일부는 저축으로 분리하세요.",
                    "기분이 좋아졌다고 계획에 없던 보상 소비로 모인 여유를 한 번에 흩뿌리는 행동은 피하세요.",
                )
                ReadingFlowSignal.CAUTIOUS -> Pair(
                    "이번 주 고정비·구독·소액 지출 중 당장 줄일 수 있는 1가지를 끊고 현금 방어선을 지키세요.",
                    "단기 수익을 노린 충동 투자, 남의 추천만 믿는 결제, 감정적 쇼핑은 오늘 절대 피하세요.",
                )
                else -> Pair(
                    "큰 결제는 하루만 보류하고, '${future.card.name}'의 흐름에 맞춰 수입·지출 균형표를 5분만 점검하세요.",
                    "세부 수수료나 약관을 읽지 않고 '괜찮겠지' 하며 감으로 결제·계약하는 행동은 피하세요.",
                )
            }
            ReadingIntention.GENERAL -> when (signal) {
                ReadingFlowSignal.FAVORABLE -> Pair(
                    "오늘 가장 끌리는 작은 실행 1가지를 10분 안에 바로 시작해 흐름에 불을 붙이세요.",
                    "주변 눈치를 보느라 이미 정한 좋은 방향을 스스로 의심하며 멈춰 서는 행동은 피하세요.",
                )
                ReadingFlowSignal.CAUTIOUS -> Pair(
                    "새로운 일을 벌이기보다 이미 얽힌 일정·감정 중 부담이 큰 1가지를 덜어내 숨통을 틔우세요.",
                    "답답함을 풀려고 같은 고민을 반복 검색하거나 성급한 말로 관계를 건드리는 행동은 피하세요.",
                )
                else -> Pair(
                    "'$presentKey'을 기준으로 오늘 꼭 끝낼 1가지와 내일로 미룰 일을 명확히 나눠 두세요.",
                    "모든 일을 한 번에 해결하려다 에너지를 분산시키거나, 피곤한 상태에서 중요한 결정을 내리는 것은 피하세요.",
                )
            }
        }
    }

    data class LuckyTalisman(
        val number: String,
        val numberNote: String,
        val item: String,
        val itemNote: String,
        val place: String,
        val time: String,
    )

    fun buildLuckyTalisman(
        past: DrawnCard,
        present: DrawnCard,
        future: DrawnCard,
        intention: ReadingIntention,
        dominantElement: TarotElement,
        balance: ElementalBalance,
    ): LuckyTalisman {
        val ranks = listOf(past.card.numericRank(), present.card.numericRank(), future.card.numericRank())
        val repeatedRank = ranks.groupingBy { it }.eachCount().entries
            .firstOrNull { it.value >= 2 && it.key > 0 }
            ?.key

        val reducedSum = run {
            var s = ranks.sum().coerceAtLeast(1)
            while (s > 9 && s != 11 && s != 22) {
                var next = 0
                var tmp = s
                while (tmp > 0) {
                    next += tmp % 10
                    tmp /= 10
                }
                s = next
            }
            s
        }

        val luckyNum = repeatedRank ?: reducedSum
        val numberNote = if (repeatedRank != null) {
            "두 카드에 겹쳐 나타난 공명의 수"
        } else {
            when (luckyNum) {
                1 -> "새 출발과 주도권을 여는 수"
                2 -> "조화와 인연을 이어 주는 수"
                3 -> "확장과 즐거운 표현의 수"
                4 -> "안정과 기반을 다지는 수"
                5 -> "변화와 돌파구를 여는 수"
                6 -> "애정과 균형을 부르는 수"
                7 -> "통찰과 집중력이 모이는 수"
                8 -> "실속과 결실이 모이는 수"
                9 -> "정리와 완성으로 이끄는 수"
                11 -> "직관과 영감이 깨어나는 마스터 수"
                22 -> "큰 구상을 현실로 세우는 마스터 수"
                else -> "세 카드의 수비학 합이 모이는 수"
            }
        }

        val weakestElement = listOf(
            TarotElement.FIRE to balance.fire,
            TarotElement.WATER to balance.water,
            TarotElement.AIR to balance.air,
            TarotElement.EARTH to balance.earth,
        ).minByOrNull { it.second }?.first ?: dominantElement

        // Deterministic seed from the 3 drawn cards + intention so archive reconstruction stays identical
        val seed = (past.card.id.hashCode() * 31 + present.card.id.hashCode() * 17 + future.card.id.hashCode() + intention.ordinal * 7)
            .let { if (it < 0) -it else it }

        val itemsPool = when (intention) {
            ReadingIntention.LOVE -> when (dominantElement) {
                TarotElement.FIRE -> listOf(
                    "우드·시트러스 향수" to "따뜻한 존재감과 매력 발산",
                    "골드 포인트 액세서리" to "자신감 있는 첫인상 보완",
                    "따뜻한 허브티 텀블러" to "조급함을 누그러뜨리는 온기",
                )
                TarotElement.WATER -> listOf(
                    "은빛 반지·이어링" to "감정의 결을 맑게 정돈",
                    "부드러운 손수건" to "섬세한 배려와 편안한 여운",
                    "잔잔한 향의 핸드크림" to "가까운 거리에서 남는 호감",
                )
                TarotElement.AIR -> listOf(
                    "짧은 손편지·메모 카드" to "오해를 푸는 솔직한 한 마디",
                    "가벼운 스카프·머플러" to "긴장된 대화를 부드럽게 전환",
                    "민트 캔디" to "대화 전 상쾌한 호흡 정돈",
                )
                TarotElement.EARTH -> listOf(
                    "깔끔한 가죽 카드지갑" to "신뢰감과 단정한 태도 강조",
                    "아날로그 손목시계" to "약속과 타이밍의 안정감",
                    "도자기 머그컵" to "편안한 일상 속 애정 축적",
                )
                TarotElement.AETHER -> listOf(
                    "초승달·별 모티프 소품" to "직관과 인연의 흐름 공명",
                    "은은한 무드등" to "밤 시간 마음의 안정 회복",
                )
            }
            ReadingIntention.WORK -> when (dominantElement) {
                TarotElement.FIRE -> listOf(
                    "필기감 좋은 메탈 펜" to "빠른 결단과 실행력 강화",
                    "붉은·코랄 포인트 소품" to "발표·협상 자리의 추진력",
                    "따뜻한 블랙커피·차" to "집중력과 돌파 에너지 보충",
                )
                TarotElement.WATER -> listOf(
                    "투명 유리 물병" to "감정 소모를 씻어 내는 맑음",
                    "노이즈 캔슬링 이어폰" to "몰입과 내면의 직관 보호",
                    "아쿠아·민트 톤 파우치" to "대인 협업 속 유연한 소통",
                )
                TarotElement.AIR -> listOf(
                    "작은 포켓 메모장" to "아이디어와 핵심 조건 정리",
                    "깨끗이 닦은 안경·렌즈" to "객관적 시야와 판단력 확보",
                    "인덱스 플래그·포스트잇" to "우선순위 3가지 시각화",
                )
                TarotElement.EARTH -> listOf(
                    "단정한 노트북 파우치" to "기반 정리와 프로페셔널함",
                    "아날로그 손목시계" to "마감 관리와 신뢰의 상징",
                    "책상 위 작은 화분" to "꾸준한 성취와 지구력 보완",
                )
                TarotElement.AETHER -> listOf(
                    "새 플래너·노트" to "큰 방향을 다시 그리는 기준점",
                    "천연 원석 키링" to "흔들리지 않는 중심 유지",
                )
            }
            ReadingIntention.WEALTH -> when (dominantElement) {
                TarotElement.FIRE -> listOf(
                    "골드·황동 키링" to "기회를 끌어당기는 활력",
                    "따뜻한 톤의 카드홀더" to "능동적인 수입 흐름 활성화",
                    "명함·목표 메모 카드" to "구체적 수익 목표 각인",
                )
                TarotElement.WATER -> listOf(
                    "유리컵에 담은 맑은 물" to "감정적 충동 소비 진정",
                    "네이비·민트 소품" to "차분한 판단과 누수 차단",
                    "영수증 정리 파우치" to "흘러나가는 소액 지출 파악",
                )
                TarotElement.AIR -> listOf(
                    "가계부·예산 메모장" to "숫자와 조건의 투명한 점검",
                    "얇은 클립·파일" to "계약서·정산 내역 깔끔 정리",
                    "볼펜 한 자루" to "결제 전 하루 숙고 체크",
                )
                TarotElement.EARTH -> listOf(
                    "깔끔히 비운 가죽 지갑" to "재물 기운이 머무는 단정한 그릇",
                    "동전·저축용 작은 파우치" to "작은 실익을 모으는 습관",
                    "도자기 소품·트레이" to "자산 안정과 현금 방어선",
                )
                TarotElement.AETHER -> listOf(
                    "금빛 북마크" to "장기 재정 원칙 상기",
                    "작은 천연석 팔찌" to "욕심과 불안의 균형 유지",
                )
            }
            ReadingIntention.GENERAL -> when (weakestElement) {
                TarotElement.FIRE -> listOf(
                    "따뜻한 아로마 캔들" to "부족한 활력과 불씨 보충",
                    "코랄·골드 포인트 소품" to "하루의 추진력 끌어올리기",
                    "가벼운 운동화" to "막힌 기운을 푸는 짧은 걸음",
                )
                TarotElement.WATER -> listOf(
                    "투명 물병·텀블러" to "마른 감정에 촉촉한 여유 공급",
                    "잔잔한 플레이리스트" to "마음의 긴장을 푸는 휴식",
                    "민트·블루 손수건" to "감정 순환과 정서적 환기",
                )
                TarotElement.AIR -> listOf(
                    "작은 다이어리·노트" to "복잡한 머릿속 3줄 정리",
                    "책 한 권" to "새로운 시선과 영감 환기",
                    "상쾌한 페퍼민트 티" to "흐린 판단을 맑게 정돈",
                )
                TarotElement.EARTH -> listOf(
                    "도자기 머그컵" to "들뜬 마음을 현실로 안착",
                    "책상 위 작은 식물" to "차분한 일상 루틴 회복",
                    "단정한 손목시계" to "하루의 리듬과 중심 잡기",
                )
                TarotElement.AETHER -> listOf(
                    "은은한 무드등" to "하루 끝 고요한 내면 정돈",
                    "달 모티프 키링" to "직관과 흐름에 대한 신뢰",
                )
            }
        }
        val (item, itemNote) = itemsPool[seed % itemsPool.size]

        val placesPool = when (dominantElement) {
            TarotElement.FIRE -> listOf("햇볕 드는 창가 카페", "탁 트인 루프탑·전망 산책로", "활기 있는 거리 산책")
            TarotElement.WATER -> listOf("강가·호수·물가 산책로", "조용한 음악이 흐르는 카페", "따뜻한 욕실·샤워 공간")
            TarotElement.AIR -> listOf("조용한 서점·도서관", "바람 통하는 공원 벤치", "창문을 연 책상 앞")
            TarotElement.EARTH -> listOf("깔끔히 정리된 내 방 책상", "나무가 많은 공원·식물원", "단골 밥집·따뜻한 식탁")
            TarotElement.AETHER -> listOf("별빛 보이는 밤 산책로", "조명을 낮춘 나만의 방", "한적한 전시·갤러리")
        }
        val place = placesPool[(seed / 3) % placesPool.size]

        val time = when (dominantElement) {
            TarotElement.FIRE -> "오전 10시 ~ 오후 2시"
            TarotElement.WATER -> "해 질 녘 6시 ~ 밤 9시"
            TarotElement.AIR -> "이른 오전 8시 ~ 11시"
            TarotElement.EARTH -> "오후 2시 ~ 5시"
            TarotElement.AETHER -> "밤 10시 이후 고요한 시간"
        }

        return LuckyTalisman(
            number = luckyNum.toString(),
            numberNote = numberNote,
            item = item,
            itemNote = itemNote,
            place = place,
            time = time,
        )
    }
}
