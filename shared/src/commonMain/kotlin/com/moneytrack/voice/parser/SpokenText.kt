// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/**
 * Text cleanup shared by the voice parser: native digits become ASCII digits, invisible joiners are removed,
 * digits are split from the words they are stuck to ("250rs", "₹250", "1.5k", "50块") and everything is lower
 * case.
 */
internal object SpokenText {
    private val nativeDigitZeros =
        charArrayOf(
            '\u0966', // Devanagari ०
            '\u09E6', // Bengali and Assamese ০
            '\u0A66', // Gurmukhi ੦
            '\u0AE6', // Gujarati ૦
            '\u0B66', // Odia ୦
            '\u0BE6', // Tamil ௦
            '\u0C66', // Telugu ౦
            '\u0CE6', // Kannada ೦
            '\u0D66', // Malayalam ൦
            '\u0660', // Arabic ٠
            '\u06F0', // Urdu and Persian ۰
            '\uFF10', // Full width ０
        )
    private val currencySymbols =
        mapOf(
            "₹" to " rs ",
            "€" to " eur ",
            "$" to " usd ",
            "£" to " gbp ",
            "¥" to " yen ",
            "₽" to " rub ",
            "₺" to " try ",
            "₩" to " krw ",
            "R$" to " brl ",
        )
    private val digitWordBoundary = Regex("(?<=\\d)(?=[^\\d.,])|(?<=[^\\d.,])(?=\\d)")
    private val thousandsSeparator = Regex("(?<=\\d)[,\u066C](?=\\d)")
    private val cjkNumberRun = Regex("[〇零一二两兩三四五六七八九十百千万萬]+")
    private val cjkCurrency = Regex("[块塊元円圆]")
    private val koreanWonAfterNumber = Regex("(?<=[\\d천만백])원")
    private val koreanScaleAfterDigit = Regex("(?<=\\d)\\s?([천만백])")
    private val spaces = Regex("\\s+")
    private const val DIGITS_IN_A_SCRIPT = 10

    fun normalize(text: String): String {
        val withAsciiDigits =
            buildString(text.length) {
                text.forEach { char -> append(toAsciiDigit(char)) }
            }
        var cleaned =
            withAsciiDigits
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace('\u066B', '.')
        currencySymbols.forEach { (symbol, word) -> cleaned = cleaned.replace(symbol, word) }
        return cleaned
            .replace(thousandsSeparator, "")
            .replace(cjkNumberRun) { " ${it.value} " }
            .replace(cjkCurrency) { " ${it.value} " }
            .replace(koreanWonAfterNumber, " 원")
            .replace(koreanScaleAfterDigit) { " ${it.groupValues[1]} " }
            .replace(digitWordBoundary, " ")
            .lowercase()
            .replace(spaces, " ")
            .trim()
    }

    /** Splits normalized text into words, dropping punctuation around them. */
    fun tokens(normalized: String): List<String> =
        normalized
            .split(' ')
            .map { token -> token.trim { char -> !char.isLetterOrDigit() && !isMark(char) } }
            .filter(String::isNotEmpty)

    /**
     * True when [keyword] is in [normalized] as a word. Words in Latin letters must match whole words, with an
     * optional plural ending (so "car" doesn't match "card"). Words in other scripts must start a word and may
     * carry a short grammatical ending ("ಊಟಕ್ಕೆ", "খাবারের", "커피에", "обеда"), but not a long one, so "बिल"
     * doesn't match "बिलकुल". Chinese and Japanese don't put spaces between words, so they match anywhere. A
     * keyword that ends in "*" is a stem and takes any short ending ("yemek*" matches "yemeğe" too).
     */
    fun containsKeyword(
        normalized: String,
        keyword: String,
    ): Boolean {
        val isStem = keyword.endsWith('*')
        val key = normalize(keyword.removeSuffix("*"))
        val rule = MatchRule.of(key)
        return when {
            key.isEmpty() -> false
            rule == MatchRule.ANYWHERE -> normalized.replace(" ", "").contains(key.replace(" ", ""))
            else -> {
                val text =
                    " " +
                        normalized
                            .map { if (it.isLetterOrDigit() || isMark(it)) it else ' ' }
                            .joinToString("")
                rule.prefixes.any { prefix -> hasWordWithEnding(text, prefix + key, rule, isStem) }
            }
        }
    }

    private fun hasWordWithEnding(
        text: String,
        key: String,
        rule: MatchRule,
        isStem: Boolean,
    ): Boolean {
        var from = text.indexOf(" $key")
        while (from >= 0) {
            val ending = text.substring(from + key.length + 1).substringBefore(' ')
            if (isAllowedEnding(ending, rule, isStem)) return true
            from = text.indexOf(" $key", from + 1)
        }
        return false
    }

    private fun isAllowedEnding(
        ending: String,
        rule: MatchRule,
        isStem: Boolean,
    ): Boolean =
        when {
            ending.isEmpty() -> true
            isStem -> ending.length <= MAX_STEM_ENDING
            else -> rule.allows(ending)
        }

    private fun toAsciiDigit(char: Char): Char {
        nativeDigitZeros.forEach { zero ->
            val offset = char - zero
            if (offset in 0 until DIGITS_IN_A_SCRIPT) return '0' + offset
        }
        return char
    }

    fun isMark(char: Char): Boolean =
        char.category == CharCategory.NON_SPACING_MARK || char.category == CharCategory.COMBINING_SPACING_MARK

    private const val MAX_STEM_ENDING = 8
}

/** How a keyword may be followed by grammatical endings, by the script it is written in. */
@Suppress("MagicNumber")
internal enum class MatchRule(
    val prefixes: List<String> = listOf(""),
) {
    LATIN {
        override fun allows(ending: String) = ending == "s" || ending == "es"
    },
    DEVANAGARI {
        override fun allows(ending: String) = ending in devanagariEndings
    },
    BENGALI {
        override fun allows(ending: String) = ending in bengaliEndings
    },
    SHORT_ENDINGS {
        override fun allows(ending: String) = ending.length <= 4
    },
    LONG_ENDINGS {
        override fun allows(ending: String) = ending.length <= 6
    },
    KOREAN {
        override fun allows(ending: String) = ending.length <= 3
    },
    CYRILLIC {
        override fun allows(ending: String) = ending.length <= 3
    },
    ARABIC(prefixes = listOf("", "ال", "وال", "بال", "لل", "ب", "و", "ل")) {
        override fun allows(ending: String) = ending.length <= 2
    },
    ANYWHERE {
        override fun allows(ending: String) = true
    },
    ;

    abstract fun allows(ending: String): Boolean

    companion object {
        fun of(key: String): MatchRule =
            when (VoiceLanguage.fromScript(key)) {
                VoiceLanguage.HINDI, VoiceLanguage.MARATHI -> DEVANAGARI
                VoiceLanguage.BENGALI, VoiceLanguage.ASSAMESE -> BENGALI
                VoiceLanguage.PUNJABI, VoiceLanguage.GUJARATI, VoiceLanguage.ODIA -> SHORT_ENDINGS
                VoiceLanguage.KANNADA,
                VoiceLanguage.TAMIL,
                VoiceLanguage.TELUGU,
                VoiceLanguage.MALAYALAM,
                -> LONG_ENDINGS
                VoiceLanguage.KOREAN -> KOREAN
                VoiceLanguage.RUSSIAN -> CYRILLIC
                VoiceLanguage.ARABIC, VoiceLanguage.URDU -> ARABIC
                VoiceLanguage.CHINESE, VoiceLanguage.JAPANESE -> ANYWHERE
                else -> LATIN
            }

        // Hindi and Marathi case endings ("खाने", "जेवणाला", "किराणासाठी").
        private val devanagariEndings =
            setOf(
                "ों",
                "ें",
                "े",
                "ो",
                "ी",
                "ा",
                "ला",
                "ाला",
                "ात",
                "ाचा",
                "ाची",
                "ाचे",
                "साठी",
                "ासाठी",
            )

        // Bengali and Assamese case endings ("খাবারের", "ভাড়াত", "খাদ্যলৈ").
        private val bengaliEndings = setOf("ে", "র", "ের", "য়", "টা", "টি", "তে", "ৰ", "ত", "লৈ")
    }
}
