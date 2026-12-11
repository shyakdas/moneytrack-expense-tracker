// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import com.moneytrack.expense.domain.model.PaymentMethod
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Voice entry in every language the app speaks, beyond the English, Hindi, Bengali and Kannada cases. */
class VoiceLanguagesParserTest {

    private val timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val parser = VoiceExpenseParser(timeZone)
    private val categories = listOf(
        "Food", "Transport", "Shopping", "Bills", "Rent", "Health",
        "Entertainment", "Education", "Subscription", "Others",
    )

    // Thursday, 10 December 2026, 14:30 in India.
    private val now: Long = Calendar.getInstance(timeZone).apply {
        clear()
        set(2026, Calendar.DECEMBER, 10, 14, 30)
    }.timeInMillis

    private data class Expected(
        val amount: Double,
        val category: String?,
        val payment: PaymentMethod? = null,
        val daysBack: Int = 0,
        val language: VoiceLanguage? = null,
    )

    private fun check(text: String, expected: Expected) {
        val draft = parser.parse(text, categories, now)
        assertEquals(text, expected.amount, draft.amount ?: -1.0, 0.0)
        assertEquals(text, expected.category, draft.categoryName)
        assertEquals(text, expected.payment, draft.paymentMethod)
        val millisPerDay = 24L * 60 * 60 * 1000
        assertEquals(text, expected.daysBack, ((now - draft.occurredAtEpochMillis) / millisPerDay).toInt())
        expected.language?.let { assertEquals(text, it, draft.language) }
    }

    @Test
    fun indianLanguages() {
        check("काल जेवणासाठी 250 रुपये फोनपे", Expected(250.0, "Food", PaymentMethod.PHONEPE, 1, VoiceLanguage.HINDI))
        check(
            "నిన్న భోజనం కోసం 300 రూపాయలు క్యాష్",
            Expected(300.0, "Food", PaymentMethod.CASH, 1, VoiceLanguage.TELUGU),
        )
        check(
            "நேற்று ஆட்டோவுக்கு 120 ரூபாய் கூகுள் பே",
            Expected(120.0, "Transport", PaymentMethod.GPAY, 1, VoiceLanguage.TAMIL),
        )
        check(
            "ગઈકાલે દવા માટે 450 રૂપિયા રોકડ",
            Expected(450.0, "Health", PaymentMethod.CASH, 1, VoiceLanguage.GUJARATI),
        )
        check("کل کھانے پر 500 روپے نقد", Expected(500.0, "Food", PaymentMethod.CASH, 1, VoiceLanguage.URDU))
        check("ഇന്നലെ ഓട്ടോയ്ക്ക് 80 രൂപ", Expected(80.0, "Transport", null, 1, VoiceLanguage.MALAYALAM))
        check("ଗତକାଲି ଔଷଧ ପାଇଁ 200 ଟଙ୍କା ନଗଦ", Expected(200.0, "Health", PaymentMethod.CASH, 1, VoiceLanguage.ODIA))
        check(
            "ਕੱਲ੍ਹ ਪੈਟਰੋਲ 1000 ਰੁਪਏ ਕਾਰਡ",
            Expected(1000.0, "Transport", PaymentMethod.CARD, 1, VoiceLanguage.PUNJABI),
        )
        check("কালি চাহৰ বাবে ২০০ টকা ক্যাশ", Expected(200.0, "Food", PaymentMethod.CASH, 1, VoiceLanguage.ASSAMESE))
    }

    @Test
    fun indianLanguages_nativeDigitsAndScaleWords() {
        check("అద్దె ౧౫౦౦౦", Expected(15_000.0, "Rent"))
        check("வாடகை 15 ஆயிரம்", Expected(15_000.0, "Rent"))
        check("ભાડું ૨ હજાર", Expected(2_000.0, "Rent"))
        check("ਸਕੂਲ ਫੀਸ ੫੦੦੦", Expected(5_000.0, "Education"))
        check("سینما ٹکٹ ۳۰۰ روپے", Expected(300.0, "Entertainment"))
        check("ഡോക്ടർ ഫീസ് 1 ലക്ഷം", Expected(100_000.0, "Health"))
    }

    @Test
    fun worldLanguages() {
        check("ayer gasté 25 euros en comida con tarjeta", Expected(25.0, "Food", PaymentMethod.CARD, 1))
        check("avant-hier 40 euros au restaurant en espèces", Expected(40.0, "Food", PaymentMethod.CASH, 2))
        check("gestern 30 Euro für Benzin mit Karte", Expected(30.0, "Transport", PaymentMethod.CARD, 1))
        check(
            "ontem gastei 60 reais no almoço no cartão",
            Expected(60.0, "Food", PaymentMethod.CARD, 1, VoiceLanguage.PORTUGUESE),
        )
        check(
            "вчера потратил 500 рублей на такси картой",
            Expected(500.0, "Transport", PaymentMethod.CARD, 1, VoiceLanguage.RUSSIAN),
        )
        check("أمس دفعت 50 ريال على الغداء نقدا", Expected(50.0, "Food", PaymentMethod.CASH, 1, VoiceLanguage.ARABIC))
        check("dün yemeğe 150 lira nakit", Expected(150.0, "Food", PaymentMethod.CASH, 1, VoiceLanguage.TURKISH))
    }

    @Test
    fun chineseJapaneseAndKorean() {
        check("昨天午饭花了35块", Expected(35.0, "Food", null, 1, VoiceLanguage.CHINESE))
        check("交房租两千块", Expected(2_000.0, "Rent", null, 0, VoiceLanguage.CHINESE))
        check("看电影三百五十元", Expected(350.0, "Entertainment"))
        check("昨日ランチに1200円", Expected(1_200.0, "Food", null, 1, VoiceLanguage.JAPANESE))
        check("タクシーで千円", Expected(1_000.0, "Transport", null, 0, VoiceLanguage.JAPANESE))
        check("어제 점심 9000원 카드", Expected(9_000.0, "Food", PaymentMethod.CARD, 1, VoiceLanguage.KOREAN))
        check("택시비 1만 5천원 현금", Expected(15_000.0, "Transport", PaymentMethod.CASH, 0, VoiceLanguage.KOREAN))
    }

    @Test
    fun weekdaysInOtherLanguages() {
        // 10 December 2026 is a Thursday, so last Monday is 3 days back.
        check("lunes 20 euros taxi", Expected(20.0, "Transport", null, 3))
        check("в понедельник 300 рублей метро", Expected(300.0, "Transport", null, 3))
        check("星期一地铁10块", Expected(10.0, "Transport", null, 3))
    }

    @Test
    fun unknownCategory_suggestsANewOne() {
        assertEquals("Cigarettes", suggestion("spent 50 on cigarettes by cash"))
        assertEquals("Cigarette", suggestion("cigarette pe 40 rupees"))
        assertEquals("सिगरेट", suggestion("सिगरेट पर 50 रुपये खर्च किए"))
        assertEquals("সিগারেট", suggestion("সিগারেটে ৫০ টাকা"))
        assertEquals("Cigarrillos", suggestion("gasté 20 euros en cigarrillos"))
        assertEquals("Сигареты", suggestion("потратил 300 рублей на сигареты"))
        assertEquals("Sharma Store", suggestion("spent 200 at sharma store yesterday"))
    }

    @Test
    fun unknownCategory_noSuggestionWhenNothingIsLeft() {
        assertNull(suggestion("500 rupees today by gpay"))
        assertNull(suggestion("bought something nice"))
        assertNull(suggestion("买烟花了20块"))
        assertNull(suggestion("spent 250 on lunch"))
    }

    @Test
    fun scriptDetection() {
        assertEquals(VoiceLanguage.ENGLISH, VoiceLanguage.fromScript("spent 250"))
        assertEquals(VoiceLanguage.SPANISH, VoiceLanguage.fromScript("añadir"))
        assertEquals(VoiceLanguage.GERMAN, VoiceLanguage.fromScript("Straße"))
        assertEquals(VoiceLanguage.JAPANESE, VoiceLanguage.fromScript("昨日ランチ"))
        assertEquals(VoiceLanguage.CHINESE, VoiceLanguage.fromScript("昨天"))
        assertEquals(VoiceLanguage.URDU, VoiceLanguage.fromScript("کھانا"))
        assertEquals(VoiceLanguage.ARABIC, VoiceLanguage.fromScript("طعام"))
        assertEquals(VoiceLanguage.ASSAMESE, VoiceLanguage.fromScript("ভাড়াৰ"))
        assertEquals(VoiceLanguage.BENGALI, VoiceLanguage.fromScript("ভাড়ার"))
        VoiceLanguage.entries.forEach { language ->
            assertEquals(language, VoiceLanguage.fromTag(language.tag))
        }
    }

    private fun suggestion(text: String): String? = parser.parse(text, categories, now).newCategoryName
}
