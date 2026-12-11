// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.voice.parser

/**
 * Spoken number words, scales and currency words. Speech recognizers write most amounts as digits in every
 * language, so the word lists are fullest for the Indian languages, where people often say amounts like
 * "dhai sau", and cover the scale and currency words for the rest.
 */
internal object NumberWords {
    val values: Map<String, Double> =
        buildMap {
            // English
            listOf(
                "one",
                "two",
                "three",
                "four",
                "five",
                "six",
                "seven",
                "eight",
                "nine",
                "ten",
                "eleven",
                "twelve",
                "thirteen",
                "fourteen",
                "fifteen",
                "sixteen",
                "seventeen",
                "eighteen",
                "nineteen",
            ).forEachIndexed { index, word -> put(word, index + 1.0) }
            listOf("twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
                .forEachIndexed { index, word -> put(word, (index + 2) * 10.0) }
            // Hindi in English letters
            putAll(
                mapOf(
                    "ek" to 1.0,
                    "teen" to 3.0,
                    "char" to 4.0,
                    "chaar" to 4.0,
                    "paanch" to 5.0,
                    "panch" to 5.0,
                    "chhe" to 6.0,
                    "chhah" to 6.0,
                    "saat" to 7.0,
                    "aath" to 8.0,
                    "nau" to 9.0,
                    "das" to 10.0,
                    "bees" to 20.0,
                    "pachees" to 25.0,
                    "pachis" to 25.0,
                    "tees" to 30.0,
                    "chalis" to 40.0,
                    "chalees" to 40.0,
                    "pachas" to 50.0,
                    "pachaas" to 50.0,
                    "sattar" to 70.0,
                    "assi" to 80.0,
                    "nabbe" to 90.0,
                    "dedh" to 1.5,
                    "dhai" to 2.5,
                    "dhaai" to 2.5,
                    "adhai" to 2.5,
                ),
            )
            // Hindi
            putAll(
                mapOf(
                    "एक" to 1.0,
                    "दो" to 2.0,
                    "तीन" to 3.0,
                    "चार" to 4.0,
                    "पांच" to 5.0,
                    "पाँच" to 5.0,
                    "छह" to 6.0,
                    "छः" to 6.0,
                    "सात" to 7.0,
                    "आठ" to 8.0,
                    "नौ" to 9.0,
                    "दस" to 10.0,
                    "बीस" to 20.0,
                    "पच्चीस" to 25.0,
                    "तीस" to 30.0,
                    "चालीस" to 40.0,
                    "पचास" to 50.0,
                    "साठ" to 60.0,
                    "सत्तर" to 70.0,
                    "अस्सी" to 80.0,
                    "नब्बे" to 90.0,
                    "डेढ़" to 1.5,
                    "डेढ" to 1.5,
                    "ढाई" to 2.5,
                ),
            )
            // Bengali
            putAll(
                mapOf(
                    "এক" to 1.0,
                    "দুই" to 2.0,
                    "দু" to 2.0,
                    "তিন" to 3.0,
                    "চার" to 4.0,
                    "পাঁচ" to 5.0,
                    "ছয়" to 6.0,
                    "সাত" to 7.0,
                    "আট" to 8.0,
                    "দশ" to 10.0,
                    "বিশ" to 20.0,
                    "কুড়ি" to 20.0,
                    "পঁচিশ" to 25.0,
                    "তিরিশ" to 30.0,
                    "ত্রিশ" to 30.0,
                    "চল্লিশ" to 40.0,
                    "পঞ্চাশ" to 50.0,
                    "ষাট" to 60.0,
                    "সত্তর" to 70.0,
                    "আশি" to 80.0,
                    "নব্বই" to 90.0,
                    "দেড়" to 1.5,
                    "আড়াই" to 2.5,
                    "একশো" to 100.0,
                    "দুশো" to 200.0,
                    "তিনশো" to 300.0,
                    "চারশো" to 400.0,
                    "পাঁচশো" to 500.0,
                    "ছশো" to 600.0,
                    "সাতশো" to 700.0,
                    "আটশো" to 800.0,
                    "নশো" to 900.0,
                ),
            )
            // Kannada
            putAll(
                mapOf(
                    "ಒಂದು" to 1.0,
                    "ಎರಡು" to 2.0,
                    "ಮೂರು" to 3.0,
                    "ನಾಲ್ಕು" to 4.0,
                    "ಐದು" to 5.0,
                    "ಆರು" to 6.0,
                    "ಏಳು" to 7.0,
                    "ಎಂಟು" to 8.0,
                    "ಒಂಬತ್ತು" to 9.0,
                    "ಹತ್ತು" to 10.0,
                    "ಇಪ್ಪತ್ತು" to 20.0,
                    "ಇಪ್ಪತ್ತೈದು" to 25.0,
                    "ಮೂವತ್ತು" to 30.0,
                    "ನಲವತ್ತು" to 40.0,
                    "ಐವತ್ತು" to 50.0,
                    "ಅರವತ್ತು" to 60.0,
                    "ಎಪ್ಪತ್ತು" to 70.0,
                    "ಎಂಬತ್ತು" to 80.0,
                    "ತೊಂಬತ್ತು" to 90.0,
                    "ಇನ್ನೂರು" to 200.0,
                    "ಮುನ್ನೂರು" to 300.0,
                    "ನಾನೂರು" to 400.0,
                    "ಐನೂರು" to 500.0,
                    "ಆರುನೂರು" to 600.0,
                    "ಏಳುನೂರು" to 700.0,
                    "ಎಂಟುನೂರು" to 800.0,
                    "ಒಂಬೈನೂರು" to 900.0,
                ),
            )
        }

    val hundreds: Set<String> =
        setOf(
            "hundred",
            "sau",
            "सौ",
            "শো",
            "শ",
            "ನೂರು",
            "ನೂರ",
            "వంద",
            "వందల",
            "நூறு",
            "સો",
            "ଶହ",
            "നൂറ്",
            "ਸੌ",
            "سو",
            "cien",
            "cent",
            "hundert",
            "cem",
            "сто",
            "百",
            "백",
        )

    val scales: Map<String, Double> =
        buildMap {
            listOf(
                "k",
                "thousand",
                "hazar",
                "hazaar",
                "hajar",
                "hajaar",
                "हज़ार",
                "हजार",
                "হাজার",
                "হাজাৰ",
                "ಸಾವಿರ",
                "ಸಾವಿರದ",
                "వేలు",
                "వెయ్యి",
                "ஆயிரம்",
                "હજાર",
                "ହଜାର",
                "ആയിരം",
                "ਹਜ਼ਾਰ",
                "ਹਜਾਰ",
                "ہزار",
                "mil",
                "mille",
                "tausend",
                "тысяча",
                "тысячи",
                "тысяч",
                "ألف",
                "الف",
                "آلاف",
                "bin",
                "千",
                "천",
            ).forEach { put(it, 1_000.0) }
            listOf("万", "萬", "만").forEach { put(it, 10_000.0) }
            listOf(
                "lakh",
                "lakhs",
                "lac",
                "lacs",
                "लाख",
                "লাখ",
                "ಲಕ್ಷ",
                "లక్ష",
                "லட்சம்",
                "લાખ",
                "ଲକ୍ଷ",
                "ലക്ഷം",
                "ਲੱਖ",
                "لاکھ",
            ).forEach { put(it, 100_000.0) }
            listOf(
                "million",
                "millions",
                "millón",
                "millones",
                "milhão",
                "milhões",
                "миллион",
                "миллиона",
                "миллионов",
                "milyon",
                "مليون",
            ).forEach { put(it, 1_000_000.0) }
            listOf(
                "crore",
                "crores",
                "करोड़",
                "करोड",
                "কোটি",
                "ಕೋಟಿ",
                "కోటి",
                "கோடி",
                "કરોડ",
                "କୋଟି",
                "കോടി",
                "ਕਰੋੜ",
                "کروڑ",
            ).forEach { put(it, 10_000_000.0) }
        }

    private val currencyWords =
        setOf(
            "rs",
            "rupee",
            "rupees",
            "rupaye",
            "rupaiye",
            "rupiya",
            "inr",
            "bucks",
            "रुपये",
            "रुपए",
            "रुपया",
            "रु",
            "টাকা",
            "টাকার",
            "রুপি",
            "ರೂಪಾಯಿ",
            "ರೂ",
            "రూపాయలు",
            "రూపాయి",
            "ரூபாய்",
            "ரூ",
            "રૂપિયા",
            "રૂ",
            "ଟଙ୍କା",
            "രൂപ",
            "ਰੁਪਏ",
            "টকা",
            "روپے",
            "روپیہ",
            "روپیے",
            "eur",
            "euro",
            "euros",
            "usd",
            "dollar",
            "dollars",
            "dólar",
            "dólares",
            "peso",
            "pesos",
            "real",
            "reais",
            "gbp",
            "pound",
            "pounds",
            "rub",
            "руб",
            "рубль",
            "рубля",
            "рублей",
            "lira",
            "tl",
            "try",
            "krw",
            "won",
            "yen",
            "yuan",
            "rmb",
            "dirham",
            "dirhams",
            "riyal",
            "riyals",
            "ريال",
            "درهم",
            "جنيه",
            "دولار",
            "يورو",
            "元",
            "块",
            "塊",
            "圆",
            "円",
            "人民币",
            "원",
            "えん",
        )
    private val currencyPrefixes =
        listOf(
            "रुपय",
            "रुपए",
            "টাকা",
            "ರೂಪಾಯಿ",
            "రూపాయ",
            "ரூபா",
            "રૂપિય",
            "ଟଙ୍କା",
            "രൂപ",
            "ਰੁਪ",
            "টকা",
            "روپ",
            "рубл",
            "ريال",
            "درهم",
            "دولار",
        )

    /** Words after a number that mean it is a date or a time, not money ("5th", "3 pm", "8 baje"). */
    val dateOrTimeSuffixes: Set<String> =
        setOf(
            "st",
            "nd",
            "rd",
            "th",
            "am",
            "pm",
            "baje",
            "बजे",
            "বাজে",
            "ಗಂಟೆಗೆ",
            "ಗಂಟೆ",
            "tarikh",
            "तारीख",
            "তারিখ",
            "uhr",
            "heures",
            "heure",
            "horas",
            "hora",
            "час",
            "часа",
            "часов",
            "時",
            "点",
            "号",
            "日",
            "시",
            "일",
        )

    private val cjkDigits =
        mapOf(
            '〇' to 0.0,
            '零' to 0.0,
            '一' to 1.0,
            '二' to 2.0,
            '两' to 2.0,
            '兩' to 2.0,
            '三' to 3.0,
            '四' to 4.0,
            '五' to 5.0,
            '六' to 6.0,
            '七' to 7.0,
            '八' to 8.0,
            '九' to 9.0,
        )
    private val cjkUnits = mapOf('十' to 10.0, '百' to 100.0, '千' to 1_000.0, '万' to 10_000.0, '萬' to 10_000.0)

    /** Reads a Chinese or Japanese number written in characters, such as "三百五十" (350), or returns null. */
    fun cjkValue(token: String): Double? {
        if (token.isEmpty() || token.any { it !in cjkDigits && it !in cjkUnits }) return null
        var total = 0.0
        var section = 0.0
        var digit = 0.0
        token.forEach { char ->
            val unit = cjkUnits[char]
            when {
                unit == null -> digit = cjkDigits.getValue(char)
                unit >= 10_000.0 -> {
                    total += (section + digit).takeIf { it > 0.0 }.let { (it ?: 1.0) * unit }
                    section = 0.0
                    digit = 0.0
                }
                else -> {
                    section += (if (digit == 0.0) 1.0 else digit) * unit
                    digit = 0.0
                }
            }
        }
        return total + section + digit
    }

    fun isCurrencyWord(token: String): Boolean = token in currencyWords || currencyPrefixes.any(token::startsWith)
}
