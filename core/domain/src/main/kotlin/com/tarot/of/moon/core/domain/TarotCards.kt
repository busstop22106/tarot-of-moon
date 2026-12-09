package com.tarot.of.moon.core.domain

/** 78장 타로 덱의 정적 데이터. 순수 코틀린, 안드로이드 의존성 없음.
 *
 *  문구는 타로별(taro-star)의 카드 데이터를 그대로 옮긴 것이다. 카드의 뜻을
 *  바꾸는 수정은 이 파일에서만 하고, 뜻을 새로 쓸 때는 카드마다 정방향·역방향
 *  한 줄씩을 함께 다듬는다. 해석은 규칙 기반으로 합성되며 LLM을 쓰지 않는다.
 */

enum class TarotSuit(
    val koreanName: String,
    val englishName: String,
    val glyph: String,
    val element: String
) {
    WANDS("완드", "Wands", "✦", "불"),
    CUPS("컵", "Cups", "◍", "물"),
    SWORDS("소드", "Swords", "†", "바람"),
    PENTACLES("펜타클", "Pentacles", "●", "땅");
}

data class TarotCard(
    val id: String,
    val name: String,
    val englishName: String,
    val roman: String?,
    val suit: TarotSuit?,
    val rank: Int?,
    val keywords: List<String>,
    val upright: String,
    val reversed: String
) {
    val isMajor: Boolean get() = suit == null
    val arcana: String get() = if (isMajor) "메이저 아르카나" else "마이너 아르카나"
    val element: String? get() = suit?.element
    val rankLabel: String
        get() = when (rank) {
            1 -> "Ace"
            11 -> "페이지"
            12 -> "나이트"
            13 -> "퀸"
            14 -> "킹"
            null -> ""
            else -> rank.toString()
        }
    /** 카드 얼굴에 크게 그리는 기호. 메이저는 로마 숫자, 마이너는 수트 기호. */
    val symbol: String get() = roman ?: suit?.glyph.orEmpty()
    fun meaning(reversed: Boolean): String = if (reversed) this.reversed else upright
}

object TarotDeckData {
    val allCards: List<TarotCard> = listOf(
        TarotCard("major-0", "바보", "The Fool", "0", null, null, listOf("시작", "순수", "모험"), "새로운 시작이에요. 두려움보다 설렘이 앞서는 길이에요.", "무모해 보여요. 한 번 더 확인하고 나서 출발하세요."),
        TarotCard("major-1", "마법사", "The Magician", "I", null, null, listOf("의지", "재능", "실현"), "필요한 도구가 다 있어요. 의지를 현실로 옮길 때예요.", "재능을 숨기고 있어요. 속임수에는 주의하세요."),
        TarotCard("major-2", "여사제", "The High Priestess", "II", null, null, listOf("직감", "비밀", "내면"), "조용히 들리는 직감이 답이에요. 서두르지 마세요.", "내면의 소리를 외면하고 있어요. 잠시 멈춰 들어보세요."),
        TarotCard("major-3", "여황제", "The Empress", "III", null, null, listOf("풍요", "돌봄", "창조"), "풍요롭게 자라나요. 돌봄과 창조가 열매를 맺어요.", "돌봄이 과하거나 부족해요. 자기 돌봄부터 챙기세요."),
        TarotCard("major-4", "황제", "The Emperor", "IV", null, null, listOf("권위", "질서", "기반"), "기반이 단단해요. 원칙대로 밀고 나가면 돼요.", "통제가 지나쳐요. 유연함을 조금 허락해 보세요."),
        TarotCard("major-5", "교황", "The Hierophant", "V", null, null, listOf("전통", "신념", "가르침"), "오래된 지혜를 따를 때예요. 배움에서 답을 찾으세요.", "관습에 갇혔어요. 자기 신념을 다시 물어보세요."),
        TarotCard("major-6", "연인", "The Lovers", "VI", null, null, listOf("사랑", "선택", "조화"), "마음이 통하고 선택이 맞아요. 솔직하게 다가가세요.", "관계가 어긋나거나 선택이 흔들려요. 진심을 확인하세요."),
        TarotCard("major-7", "전차", "The Chariot", "VII", null, null, listOf("승리", "의지", "전진"), "의지로 승리해요. 방향만 잃지 말고 나아가세요.", "방향을 잃고 힘만 쓰고 있어요. 잠시 멈춰 재정비하세요."),
        TarotCard("major-8", "힘", "Strength", "VIII", null, null, listOf("용기", "인내", "온유함"), "부드러운 힘이 이겨요. 인내가 용기가 되는 때예요.", "자신감이 떨어졌어요. 작은 성공부터 쌓아 보세요."),
        TarotCard("major-9", "은둔자", "The Hermit", "IX", null, null, listOf("성찰", "고독", "탐구"), "혼자 생각할 시간이 필요해요. 답은 안에 있어요.", "고립이 길어졌어요. 세상과 다시 연결해 보세요."),
        TarotCard("major-10", "운명의 수레바퀴", "Wheel of Fortune", "X", null, null, listOf("전환", "운", "순환"), "바퀴가 돌아가요. 좋은 전환이 다가오고 있어요.", "운이 더디 돌아요. 흐름을 거스르지 말고 기다리세요."),
        TarotCard("major-11", "정의", "Justice", "XI", null, null, listOf("공정", "균형", "진실"), "공정하게 판단할 때예요. 사실이 편을 들어줘요.", "불공정함이 보여요. 감정보다 사실을 보세요."),
        TarotCard("major-12", "매달린 사람", "The Hanged Man", "XII", null, null, listOf("멈춤", "관점", "희생"), "멈추면 다르게 보여요. 관점을 바꾸면 길이 열려요.", "헛된 희생이에요. 멈춤이 길어지면 움직이세요."),
        TarotCard("major-13", "죽음", "Death", "XIII", null, null, listOf("끝", "변화", "새출발"), "끝이 곧 시작이에요. 낡은 것을 보내면 새것이 와요.", "변화를 미루고 있어요. 놓아야 할 것을 붙잡고 있어요."),
        TarotCard("major-14", "절제", "Temperance", "XIV", null, null, listOf("조화", "균형", "절제"), "균형이 맞아요. 서두르지 않고 섞으면 좋은 결과가 와요.", "균형이 깨졌어요. 과한 쪽을 조금 덜어내세요."),
        TarotCard("major-15", "악마", "The Devil", "XV", null, null, listOf("집착", "유혹", "속박"), "집착이 보여요. 사슬은 생각보다 쉽게 풀려요.", "속박에서 벗어나고 있어요. 자유를 향해 한 걸음 더 가세요."),
        TarotCard("major-16", "탑", "The Tower", "XVI", null, null, listOf("충격", "붕괴", "각성"), "갑작스러운 변화예요. 무너진 자리에서 진실이 보여요.", "붕괴를 미루고 있어요. 피할 수 없으면 받아들이세요."),
        TarotCard("major-17", "별", "The Star", "XVII", null, null, listOf("희망", "치유", "영감"), "희망이 빛나요. 치유되고 있다는 신호예요.", "희망이 희미해요. 작은 빛부터 다시 찾아보세요."),
        TarotCard("major-18", "달", "The Moon", "XVIII", null, null, listOf("불안", "환상", "무의식"), "불확실한 시기예요. 보이는 게 전부는 아니에요.", "안개가 걷혀요. 불안의 정체가 드러나고 있어요."),
        TarotCard("major-19", "태양", "The Sun", "XIX", null, null, listOf("기쁨", "성공", "활력"), "맑게 갠 날이에요. 기쁨과 성공이 찾아와요.", "기쁨이 잠시 가렸어요. 구름은 곧 걷혀요."),
        TarotCard("major-20", "심판", "Judgement", "XX", null, null, listOf("각성", "소명", "부활"), "깨어나는 순간이에요. 부름에 응답할 때예요.", "자책에 머물고 있어요. 용서가 먼저예요."),
        TarotCard("major-21", "세계", "The World", "XXI", null, null, listOf("완성", "통합", "성취"), "한 바퀴를 완성했어요. 성취를 충분히 누리세요.", "마무리가 조금 남았어요. 마지막 한 걸음이 필요해요."),
        TarotCard("wands-1", "완드의 에이스", "Ace of Wands", null, TarotSuit.WANDS, 1, listOf("시작", "열정"), "새로운 열정이 시작돼요. 하고 싶던 일을 지금 시작해 보세요.", "의욕이 식었어요. 억지로 밀어붙이기보다 잠시 쉬어 가세요."),
        TarotCard("wands-2", "완드의 2", "Two of Wands", null, TarotSuit.WANDS, 2, listOf("선택", "방향"), "두 갈래 길에서 방향을 정할 때예요.", "결정을 미루고 있어요. 작은 것부터 정해 보세요."),
        TarotCard("wands-3", "완드의 3", "Three of Wands", null, TarotSuit.WANDS, 3, listOf("전망", "기다림"), "기다리던 일에 진전이 보여요. 시야를 넓게 가져보세요.", "기다림이 길어져 지쳤어요. 계획을 다시 점검해 보세요."),
        TarotCard("wands-4", "완드의 4", "Four of Wands", null, TarotSuit.WANDS, 4, listOf("안정", "축하"), "기반이 단단해졌어요. 작은 성취를 축하해도 좋아요.", "안정이 흔들려요. 기본으로 돌아가 보세요."),
        TarotCard("wands-5", "완드의 5", "Five of Wands", null, TarotSuit.WANDS, 5, listOf("경쟁", "갈등"), "의견이 부딪혀요. 경쟁은 실력을 키워줘요.", "싸움이 소모적이에요. 한 발 물러나 보세요."),
        TarotCard("wands-6", "완드의 6", "Six of Wands", null, TarotSuit.WANDS, 6, listOf("승리", "인정"), "노력이 인정받아요. 당당히 기뻐해도 좋아요.", "인정이 늦어져 속상해요. 과정을 믿어 보세요."),
        TarotCard("wands-7", "완드의 7", "Seven of Wands", null, TarotSuit.WANDS, 7, listOf("방어", "고수"), "자기 입장을 지킬 때예요. 버티면 길이 열려요.", "지쳐서 버티기 힘들어요. 도움을 받아도 돼요."),
        TarotCard("wands-8", "완드의 8", "Eight of Wands", null, TarotSuit.WANDS, 8, listOf("속도", "소식"), "일이 빠르게 진행돼요. 흐름을 타 보세요.", "너무 빨라서 놓치는 게 있어요. 속도를 늦춰 보세요."),
        TarotCard("wands-9", "완드의 9", "Nine of Wands", null, TarotSuit.WANDS, 9, listOf("인내", "경계"), "마지막 고비예요. 조금만 더 버텨 보세요.", "경계심이 과해졌어요. 긴장을 조금 풀어 보세요."),
        TarotCard("wands-10", "완드의 10", "Ten of Wands", null, TarotSuit.WANDS, 10, listOf("부담", "책임"), "짐이 무거워요. 내려놓을 것을 골라 보세요.", "짐을 혼자 지고 있어요. 나눠도 괜찮아요."),
        TarotCard("wands-11", "완드의 페이지", "Page of Wands", null, TarotSuit.WANDS, 11, listOf("호기심", "소식"), "새로운 소식이 와요. 호기심을 따라가 보세요.", "소식이 늦거나 산만해요. 한 가지에 집중해 보세요."),
        TarotCard("wands-12", "완드의 나이트", "Knight of Wands", null, TarotSuit.WANDS, 12, listOf("추진", "돌진"), "거침없이 나아가요. 지금이 행동할 때예요.", "너무 앞서 나가고 있어요. 방향을 확인해 보세요."),
        TarotCard("wands-13", "완드의 퀸", "Queen of Wands", null, TarotSuit.WANDS, 13, listOf("자신감", "따뜻함"), "따뜻하고 당당해요. 자기 색을 믿어 보세요.", "자신감이 흔들려요. 작은 성공부터 쌓아 보세요."),
        TarotCard("wands-14", "완드의 킹", "King of Wands", null, TarotSuit.WANDS, 14, listOf("리더십", "추진력"), "이끄는 자리에 있어요. 책임감 있게 밀어붙여 보세요.", "고집이 세졌어요. 다른 의견도 들어 보세요."),
        TarotCard("cups-1", "컵의 에이스", "Ace of Cups", null, TarotSuit.CUPS, 1, listOf("사랑", "시작"), "마음이 열려요. 새로운 감정이 시작돼요.", "감정이 메말랐어요. 자기 마음을 먼저 돌봐 주세요."),
        TarotCard("cups-2", "컵의 2", "Two of Cups", null, TarotSuit.CUPS, 2, listOf("연결", "파트너십"), "마음이 통하는 사람을 만나요.", "관계가 어긋났어요. 솔직하게 이야기해 보세요."),
        TarotCard("cups-3", "컵의 3", "Three of Cups", null, TarotSuit.CUPS, 3, listOf("우정", "기쁨"), "함께 기뻐할 일이 있어요. 좋은 사람들과 나누세요.", "무리에서 소외됐어요. 혼자만의 시간도 필요해요."),
        TarotCard("cups-4", "컵의 4", "Four of Cups", null, TarotSuit.CUPS, 4, listOf("권태", "성찰"), "지금 가진 것에 시큰둥해요. 마음을 돌아볼 때예요.", "기회를 외면하고 있어요. 다시 한번 살펴보세요."),
        TarotCard("cups-5", "컵의 5", "Five of Cups", null, TarotSuit.CUPS, 5, listOf("상실", "후회"), "잃은 것에 마음이 가 있어요. 남은 것을 봐 주세요.", "슬픔에서 벗어나기 시작했어요. 천천히 앞으로 가 보세요."),
        TarotCard("cups-6", "컵의 6", "Six of Cups", null, TarotSuit.CUPS, 6, listOf("추억", "향수"), "그리운 기억이 떠올라요. 따뜻함을 나눠 보세요.", "과거에 머물고 있어요. 지금으로 돌아와 보세요."),
        TarotCard("cups-7", "컵의 7", "Seven of Cups", null, TarotSuit.CUPS, 7, listOf("환상", "선택"), "꿈이 많아서 고르기 어려워요. 하나씩 현실로 가져와 보세요.", "환상에 빠졌어요. 발을 땅에 붙여 보세요."),
        TarotCard("cups-8", "컵의 8", "Eight of Cups", null, TarotSuit.CUPS, 8, listOf("떠남", "탐색"), "익숙한 것을 떠나 더 큰 의미를 찾아요.", "떠나지 못하고 망설여요. 정말 원하는 게 뭔지 물어보세요."),
        TarotCard("cups-9", "컵의 9", "Nine of Cups", null, TarotSuit.CUPS, 9, listOf("만족", "소원"), "바라던 만족이 와요. 충분히 누려도 좋아요.", "만족이 겉돌아요. 진짜 원하는 걸 찾아보세요."),
        TarotCard("cups-10", "컵의 10", "Ten of Cups", null, TarotSuit.CUPS, 10, listOf("행복", "가족"), "마음이 충만한 행복이에요. 소중한 사람과 함께하세요.", "가족·관계에 금이 갔어요. 대화를 다시 시작해 보세요."),
        TarotCard("cups-11", "컵의 페이지", "Page of Cups", null, TarotSuit.CUPS, 11, listOf("감수성", "설렘"), "설레는 소식이 와요. 순수한 마음을 따라가 보세요.", "감정에 휘둘려요. 한 템포 쉬어 보세요."),
        TarotCard("cups-12", "컵의 나이트", "Knight of Cups", null, TarotSuit.CUPS, 12, listOf("낭만", "제안"), "마음을 담은 제안이 와요. 받아들여도 좋아요.", "말만 앞서고 행동이 없어요. 진심을 확인해 보세요."),
        TarotCard("cups-13", "컵의 퀸", "Queen of Cups", null, TarotSuit.CUPS, 13, listOf("공감", "돌봄"), "따뜻하게 공감해 줘요. 자기 마음도 돌봐 주세요.", "남만 챙기다 지쳤어요. 경계가 필요해요."),
        TarotCard("cups-14", "컵의 킹", "King of Cups", null, TarotSuit.CUPS, 14, listOf("감정 조절", "신뢰"), "감정을 차분히 다스려요. 믿음직한 조언자예요.", "감정을 억누르고 있어요. 속마음을 꺼내 보세요."),
        TarotCard("swords-1", "소드의 에이스", "Ace of Swords", null, TarotSuit.SWORDS, 1, listOf("명료함", "결단"), "머릿속이 맑아졌어요. 결단을 내릴 때예요.", "생각이 꼬였어요. 잠시 거리를 둬 보세요."),
        TarotCard("swords-2", "소드의 2", "Two of Swords", null, TarotSuit.SWORDS, 2, listOf("교착", "선택 회피"), "결정을 미루고 있어요. 눈을 뜨고 봐야 해요.", "막힌 선택이 풀려요. 직감을 믿어 보세요."),
        TarotCard("swords-3", "소드의 3", "Three of Swords", null, TarotSuit.SWORDS, 3, listOf("아픔", "진실"), "아픈 진실을 마주해요. 인정하면 치유가 시작돼요.", "아픔이 가시고 있어요. 회복을 서두르지 마세요."),
        TarotCard("swords-4", "소드의 4", "Four of Swords", null, TarotSuit.SWORDS, 4, listOf("휴식", "회복"), "쉬어야 해요. 멈추는 것도 진행이에요.", "휴식만 길어졌어요. 천천히 다시 시작해 보세요."),
        TarotCard("swords-5", "소드의 5", "Five of Swords", null, TarotSuit.SWORDS, 5, listOf("갈등", "승패"), "이긴 것 같아도 남은 게 없어요. 싸울 가치가 있는지 보세요.", "패배를 인정하기 힘들어요. 내려놓으면 편해져요."),
        TarotCard("swords-6", "소드의 6", "Six of Swords", null, TarotSuit.SWORDS, 6, listOf("이동", "회복"), "힘든 곳을 떠나 더 나은 곳으로 가요.", "떠나지 못해 제자리예요. 작은 이동부터 해 보세요."),
        TarotCard("swords-7", "소드의 7", "Seven of Swords", null, TarotSuit.SWORDS, 7, listOf("전략", "은밀함"), "조용히 전략을 짜요. 혼자 할 수 있는 일을 챙기세요.", "꼼수가 들통날 수 있어요. 정직하게 가 보세요."),
        TarotCard("swords-8", "소드의 8", "Eight of Swords", null, TarotSuit.SWORDS, 8, listOf("속박", "두려움"), "스스로 가둔 느낌이에요. 눈을 가린 천을 벗으면 보여요.", "속박에서 벗어나고 있어요. 한 걸음만 내디뎌 보세요."),
        TarotCard("swords-9", "소드의 9", "Nine of Swords", null, TarotSuit.SWORDS, 9, listOf("걱정", "불면"), "걱정이 밤을 지배해요. 아침이면 다르게 보여요.", "걱정의 터널 끝이 보여요. 도움을 청해도 돼요."),
        TarotCard("swords-10", "소드의 10", "Ten of Swords", null, TarotSuit.SWORDS, 10, listOf("끝", "바닥"), "바닥까지 왔어요. 이제 올라갈 일만 남았어요.", "끝난 줄 알았는데 여운이 남아요. 마무리를 확실히 해 보세요."),
        TarotCard("swords-11", "소드의 페이지", "Page of Swords", null, TarotSuit.SWORDS, 11, listOf("호기심", "말"), "새로운 생각을 말해요. 배움을 시작해 보세요.", "말이 앞서서 실수할 수 있어요. 한 번 더 생각해 보세요."),
        TarotCard("swords-12", "소드의 나이트", "Knight of Swords", null, TarotSuit.SWORDS, 12, listOf("돌진", "논쟁"), "빠르게 밀고 나가요. 논리로 승부할 때예요.", "성급해서 부딪혀요. 브레이크가 필요해요."),
        TarotCard("swords-13", "소드의 퀸", "Queen of Swords", null, TarotSuit.SWORDS, 13, listOf("냉철", "통찰"), "날카롭게 꿰뚫어 봐요. 솔직함이 힘이 돼요.", "날이 서서 상처를 줘요. 부드럽게 말해 보세요."),
        TarotCard("swords-14", "소드의 킹", "King of Swords", null, TarotSuit.SWORDS, 14, listOf("판단", "권위"), "공정하게 판단해요. 원칙대로 가면 돼요.", "독단적으로 보여요. 다른 관점도 들어 보세요."),
        TarotCard("pentacles-1", "펜타클의 에이스", "Ace of Pentacles", null, TarotSuit.PENTACLES, 1, listOf("기회", "현실"), "현실적인 기회가 와요. 손에 잡히는 것부터 시작하세요.", "기회를 놓쳤어요. 다음 기회는 준비된 사람에게 와요."),
        TarotCard("pentacles-2", "펜타클의 2", "Two of Pentacles", null, TarotSuit.PENTACLES, 2, listOf("균형", "조율"), "여러 일을 저울질해요. 우선순위를 정해 보세요.", "균형이 깨졌어요. 하나씩 내려놓아 보세요."),
        TarotCard("pentacles-3", "펜타클의 3", "Three of Pentacles", null, TarotSuit.PENTACLES, 3, listOf("기술", "협업"), "실력을 인정받아요. 함께 만들면 더 커져요.", "협업이 삐걱대요. 각자 역할을 분명히 해 보세요."),
        TarotCard("pentacles-4", "펜타클의 4", "Four of Pentacles", null, TarotSuit.PENTACLES, 4, listOf("소유", "고수"), "가진 것을 지키고 싶어요. 움켜쥐면 오히려 새요.", "집착이 강해졌어요. 나누면 돌아와요."),
        TarotCard("pentacles-5", "펜타클의 5", "Five of Pentacles", null, TarotSuit.PENTACLES, 5, listOf("부족", "고난"), "힘든 시기예요. 도움은 가까이에 있어요.", "고비가 지나가고 있어요. 손을 내밀어 보세요."),
        TarotCard("pentacles-6", "펜타클의 6", "Six of Pentacles", null, TarotSuit.PENTACLES, 6, listOf("나눔", "균형"), "주고받음이 균형을 이뤄요. 베풀면 돌아와요.", "한쪽으로 치우쳤어요. 조건을 다시 정해 보세요."),
        TarotCard("pentacles-7", "펜타클의 7", "Seven of Pentacles", null, TarotSuit.PENTACLES, 7, listOf("인내", "기다림"), "씨를 뿌렸으니 기다려요. 조급해하지 마세요.", "성과가 안 보여 답답해요. 과정을 점검해 보세요."),
        TarotCard("pentacles-8", "펜타클의 8", "Eight of Pentacles", null, TarotSuit.PENTACLES, 8, listOf("숙련", "노력"), "손끝에서 실력이 자라요. 꾸준히가 답이에요.", "반복에 지쳤어요. 작은 변화를 줘 보세요."),
        TarotCard("pentacles-9", "펜타클의 9", "Nine of Pentacles", null, TarotSuit.PENTACLES, 9, listOf("풍요", "자립"), "스스로 이룬 풍요예요. 충분히 누려도 좋아요.", "풍요가 외로워요. 나눌 사람을 찾아보세요."),
        TarotCard("pentacles-10", "펜타클의 10", "Ten of Pentacles", null, TarotSuit.PENTACLES, 10, listOf("가업", "유산"), "단단한 기반이 있어요. 오래갈 것을 생각해 보세요.", "기반이 흔들려요. 기본부터 다시 다져 보세요."),
        TarotCard("pentacles-11", "펜타클의 페이지", "Page of Pentacles", null, TarotSuit.PENTACLES, 11, listOf("배움", "기회"), "새로운 공부나 기회가 와요. 차근차근 시작하세요.", "기회를 흘려보냈어요. 다음엔 바로 잡아 보세요."),
        TarotCard("pentacles-12", "펜타클의 나이트", "Knight of Pentacles", null, TarotSuit.PENTACLES, 12, listOf("성실", "추진"), "묵묵히 밀고 나가요. 성실함이 무기예요.", "너무 느려서 답답해요. 속도를 조금 높여 보세요."),
        TarotCard("pentacles-13", "펜타클의 퀸", "Queen of Pentacles", null, TarotSuit.PENTACLES, 13, listOf("돌봄", "풍요"), "현실적으로 잘 돌봐요. 몸과 생활이 편안해요.", "남 챙기느라 자기 돌봄을 잊었어요. 먼저 쉬어 보세요."),
        TarotCard("pentacles-14", "펜타클의 킹", "King of Pentacles", null, TarotSuit.PENTACLES, 14, listOf("안정", "성취"), "믿음직한 성취예요. 책임지고 지켜내세요.", "고집으로 재물을 붙잡고 있어요. 흐름을 허락해 보세요."),
    )

    private val byId: Map<String, TarotCard> = allCards.associateBy { it.id }

    fun byId(id: String): TarotCard =
        byId[id] ?: error("Unknown tarot card id: $id")
}
