// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.voice.parser

/** Spoken number words, scales and currency words in English, Hindi, Bengali and Kannada. */
internal object NumberWords {

    val values: Map<String, Double> = buildMap {
        // English
        listOf(
            "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
            "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen",
        ).forEachIndexed { index, word -> put(word, index + 1.0) }
        listOf("twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
            .forEachIndexed { index, word -> put(word, (index + 2) * 10.0) }
        // Hindi in English letters
        putAll(
            mapOf(
                "ek" to 1.0, "teen" to 3.0, "char" to 4.0, "chaar" to 4.0, "paanch" to 5.0, "panch" to 5.0,
                "chhe" to 6.0, "chhah" to 6.0, "saat" to 7.0, "aath" to 8.0, "nau" to 9.0, "das" to 10.0,
                "bees" to 20.0, "pachees" to 25.0, "pachis" to 25.0, "tees" to 30.0, "chalis" to 40.0,
                "chalees" to 40.0, "pachas" to 50.0, "pachaas" to 50.0, "sattar" to 70.0, "assi" to 80.0,
                "nabbe" to 90.0, "dedh" to 1.5, "dhai" to 2.5, "dhaai" to 2.5, "adhai" to 2.5,
            ),
        )
        // Hindi
        putAll(
            mapOf(
                "एक" to 1.0, "दो" to 2.0, "तीन" to 3.0, "चार" to 4.0, "पांच" to 5.0, "पाँच" to 5.0, "छह" to 6.0,
                "छः" to 6.0, "सात" to 7.0, "आठ" to 8.0, "नौ" to 9.0, "दस" to 10.0, "बीस" to 20.0, "पच्चीस" to 25.0,
                "तीस" to 30.0, "चालीस" to 40.0, "पचास" to 50.0, "साठ" to 60.0, "सत्तर" to 70.0, "अस्सी" to 80.0,
                "नब्बे" to 90.0, "डेढ़" to 1.5, "डेढ" to 1.5, "ढाई" to 2.5,
            ),
        )
        // Bengali
        putAll(
            mapOf(
                "এক" to 1.0, "দুই" to 2.0, "দু" to 2.0, "তিন" to 3.0, "চার" to 4.0, "পাঁচ" to 5.0, "ছয়" to 6.0,
                "সাত" to 7.0, "আট" to 8.0, "দশ" to 10.0, "বিশ" to 20.0, "কুড়ি" to 20.0, "পঁচিশ" to 25.0,
                "তিরিশ" to 30.0, "ত্রিশ" to 30.0, "চল্লিশ" to 40.0, "পঞ্চাশ" to 50.0, "ষাট" to 60.0, "সত্তর" to 70.0,
                "আশি" to 80.0, "নব্বই" to 90.0, "দেড়" to 1.5, "আড়াই" to 2.5, "একশো" to 100.0, "দুশো" to 200.0,
                "তিনশো" to 300.0, "চারশো" to 400.0, "পাঁচশো" to 500.0, "ছশো" to 600.0, "সাতশো" to 700.0,
                "আটশো" to 800.0, "নশো" to 900.0,
            ),
        )
        // Kannada
        putAll(
            mapOf(
                "ಒಂದು" to 1.0, "ಎರಡು" to 2.0, "ಮೂರು" to 3.0, "ನಾಲ್ಕು" to 4.0, "ಐದು" to 5.0, "ಆರು" to 6.0,
                "ಏಳು" to 7.0, "ಎಂಟು" to 8.0, "ಒಂಬತ್ತು" to 9.0, "ಹತ್ತು" to 10.0, "ಇಪ್ಪತ್ತು" to 20.0,
                "ಇಪ್ಪತ್ತೈದು" to 25.0, "ಮೂವತ್ತು" to 30.0, "ನಲವತ್ತು" to 40.0, "ಐವತ್ತು" to 50.0, "ಅರವತ್ತು" to 60.0,
                "ಎಪ್ಪತ್ತು" to 70.0, "ಎಂಬತ್ತು" to 80.0, "ತೊಂಬತ್ತು" to 90.0, "ಇನ್ನೂರು" to 200.0,
                "ಮುನ್ನೂರು" to 300.0, "ನಾನೂರು" to 400.0, "ಐನೂರು" to 500.0, "ಆರುನೂರು" to 600.0, "ಏಳುನೂರು" to 700.0,
                "ಎಂಟುನೂರು" to 800.0, "ಒಂಬೈನೂರು" to 900.0,
            ),
        )
    }

    val hundreds: Set<String> = setOf("hundred", "sau", "सौ", "শো", "শ", "ನೂರು", "ನೂರ")

    val scales: Map<String, Double> = buildMap {
        listOf("k", "thousand", "hazar", "hazaar", "hajar", "hajaar", "हज़ार", "हजार", "হাজার", "ಸಾವಿರ", "ಸಾವಿರದ")
            .forEach { put(it, 1_000.0) }
        listOf("lakh", "lakhs", "lac", "lacs", "लाख", "লাখ", "ಲಕ್ಷ").forEach { put(it, 100_000.0) }
    }

    private val currencyWords = setOf(
        "rs", "rupee", "rupees", "rupaye", "rupaiye", "rupiya", "inr", "bucks",
        "रुपये", "रुपए", "रुपया", "रु", "টাকা", "টাকার", "রুপি", "ರೂಪಾಯಿ", "ರೂ",
    )
    private val currencyPrefixes = listOf("रुपय", "रुपए", "টাকা", "ರೂಪಾಯಿ")

    /** Words after a number that mean it is a date or a time, not money ("5th", "3 pm", "8 baje"). */
    val dateOrTimeSuffixes: Set<String> = setOf(
        "st", "nd", "rd", "th", "am", "pm", "baje", "बजे", "বাজে", "ಗಂಟೆಗೆ", "ಗಂಟೆ", "tarikh", "तारीख", "তারিখ",
    )

    fun isCurrencyWord(token: String): Boolean =
        token in currencyWords || currencyPrefixes.any(token::startsWith)
}
