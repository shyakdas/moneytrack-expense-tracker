// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/**
 * Picks a name for a new category when a spoken expense matches none of the user's categories, so "spent 50 on
 * cigarettes" can file the expense under a new "Cigarettes" category. It drops amounts, currency, payment and
 * day words and common filler, then prefers the words after "on" or "for" (or before "पर", "के लिए" and other
 * words that come after the noun), and falls back to the first words left.
 */
internal object NewCategoryName {
    private const val MAX_WORDS = 2
    private const val MAX_LENGTH = 24
    private const val MIN_LETTERS = 2

    fun suggest(normalized: String): String? {
        val language = VoiceLanguage.fromScript(normalized)
        if (language == VoiceLanguage.CHINESE || language == VoiceLanguage.JAPANESE) return null
        val tokens = SpokenText.tokens(normalized)
        val words = afterPreposition(tokens) ?: beforePostposition(tokens) ?: firstContentRun(tokens, 0)
        return words
            ?.map(::withoutCaseEnding)
            ?.joinToString(" ") { word -> word.replaceFirstChar(Char::titlecase) }
            ?.take(MAX_LENGTH)
            ?.trim()
            ?.takeIf { it.count(Char::isLetter) >= MIN_LETTERS }
    }

    private fun afterPreposition(tokens: List<String>): List<String>? =
        tokens.indices
            .filter { index -> tokens[index] in prepositions }
            .firstNotNullOfOrNull { index -> firstContentRun(tokens, index + 1, stopAtNonContent = true) }

    private fun beforePostposition(tokens: List<String>): List<String>? =
        tokens.indices
            .filter { index -> tokens[index] in postpositions }
            .firstNotNullOfOrNull { index ->
                val run = tokens.subList(0, index).takeLastWhile(::isContent).takeLast(MAX_WORDS)
                run.takeIf { it.isNotEmpty() }
            }

    private fun firstContentRun(
        tokens: List<String>,
        from: Int,
        stopAtNonContent: Boolean = false,
    ): List<String>? {
        val rest = tokens.drop(from).let { list -> if (stopAtNonContent) list.dropWhile(::isFiller) else list }
        val start = rest.indexOfFirst(::isContent)
        if (start < 0 || (stopAtNonContent && start > 0)) return null
        return rest.drop(start).takeWhile(::isContent).take(MAX_WORDS)
    }

    private fun isContent(token: String): Boolean =
        token.count(Char::isLetter) >= MIN_LETTERS &&
            !isFiller(token) &&
            !isNumberWord(token) &&
            !NumberWords.isCurrencyWord(token) &&
            !isPaymentOrDayWord(token)

    private fun isFiller(token: String): Boolean = token in fillers || token in prepositions || token in postpositions

    private fun isNumberWord(token: String): Boolean =
        token.any(Char::isDigit) ||
            token in NumberWords.values ||
            token in NumberWords.scales ||
            token in NumberWords.hundreds ||
            NumberWords.cjkValue(token) != null

    private fun isPaymentOrDayWord(token: String): Boolean =
        paymentAndDayWords.any { word ->
            if (word.endsWith('*')) token.startsWith(word.removeSuffix("*")) else token == word
        }

    private val paymentAndDayWords: Set<String> by lazy {
        val phrases =
            VoiceKeywords.paymentMethods.flatMap { it.second } +
                VoiceKeywords.relativeDays.map { it.first } +
                VoiceKeywords.weekdays.flatMap { it.second } +
                listOf(
                    "today",
                    "aaj",
                    "आज",
                    "আজ",
                    "ಇವತ್ತು",
                    "hoy",
                    "aujourd",
                    "hui",
                    "heute",
                    "hoje",
                    "сегодня",
                    "bugün",
                )
        phrases.flatMap { phrase -> SpokenText.normalize(phrase).split(' ') }.filter(String::isNotEmpty).toSet()
    }

    /** Strips a Bengali or Assamese case ending ("সিগারেটে" becomes "সিগারেট") when enough of the word is left. */
    private fun withoutCaseEnding(word: String): String {
        if (MatchRule.of(word) != MatchRule.BENGALI) return word
        val ending =
            bengaliEndings.firstOrNull { ending ->
                word.endsWith(ending) && word.length - ending.length >= MIN_STEM
            }
        return ending?.let(word::removeSuffix) ?: word
    }

    private const val MIN_STEM = 3
    private val bengaliEndings = listOf("ের", "তে", "ে", "ত")

    private val prepositions =
        setOf(
            "on",
            "for",
            "at",
            "in",
            "into",
            "en",
            "para",
            "por",
            "pour",
            "für",
            "fur",
            "auf",
            "em",
            "no",
            "na",
            "nos",
            "nas",
            "на",
            "за",
            "в",
            "على",
            "في",
            "لل",
        )

    private val postpositions =
        setOf(
            "pe",
            "par",
            "ke",
            "liye",
            "ki",
            "पर",
            "पे",
            "के",
            "लिए",
            "लिये",
            "में",
            "साठी",
            "জন্য",
            "জন্যে",
            "বাবে",
            "ಗೆ",
            "ಕ್ಕೆ",
            "ಮೇಲೆ",
            "కి",
            "కోసం",
            "కు",
            "க்கு",
            "க்காக",
            "માટે",
            "પર",
            "પાછળ",
            "پر",
            "کے",
            "لیے",
            "لئے",
            "ਲਈ",
            "ਤੇ",
            "ପାଇଁ",
            "ପାଇ",
            "için",
            "에",
            "을",
            "를",
            "으로",
        )

    private val fillers =
        setOf(
            // English and Hinglish
            "i",
            "me",
            "my",
            "a",
            "an",
            "the",
            "of",
            "and",
            "to",
            "via",
            "using",
            "with",
            "by",
            "from",
            "spent",
            "spend",
            "paid",
            "pay",
            "bought",
            "buy",
            "got",
            "it",
            "was",
            "is",
            "just",
            "some",
            "today",
            "on",
            "rupee",
            "maine",
            "mene",
            "kharcha",
            "kharch",
            "kiya",
            "kiye",
            "diye",
            "diya",
            "liya",
            "ka",
            "se",
            "aaj",
            "ko",
            "hai",
            "tha",
            "google",
            "phone",
            "credit",
            "debit",
            "last",
            "this",
            "morning",
            "evening",
            "night",
            // Hindi and Marathi
            "मैंने",
            "मैने",
            "खर्च",
            "किया",
            "किए",
            "किये",
            "दिए",
            "दिये",
            "लिया",
            "का",
            "की",
            "से",
            "आज",
            "ने",
            "को",
            "है",
            "था",
            "मी",
            "केले",
            "केला",
            "दिले",
            "आणि",
            // Bengali and Assamese
            "আমি",
            "খরচ",
            "করেছি",
            "করলাম",
            "দিয়ে",
            "দিলাম",
            "দিয়েছি",
            "আজ",
            "এ",
            "মই",
            "খৰচ",
            "কৰিলোঁ",
            "আজি",
            "সকালে",
            // Kannada, Telugu, Tamil, Malayalam
            "ನಾನು",
            "ಖರ್ಚು",
            "ಮಾಡಿದೆ",
            "ಕೊಟ್ಟೆ",
            "ಇವತ್ತು",
            "నేను",
            "ఖర్చు",
            "చేశాను",
            "ఈరోజు",
            "నాకు",
            "நான்",
            "செலவு",
            "செய்தேன்",
            "இன்று",
            "ഞാൻ",
            "ചെലവ്",
            "ചെയ്തു",
            "ഇന്ന്",
            // Gujarati, Punjabi, Odia, Urdu
            "મેં",
            "ખર્ચ",
            "કર્યા",
            "આજે",
            "ਮੈਂ",
            "ਖਰਚ",
            "ਕੀਤੇ",
            "ਅੱਜ",
            "ମୁଁ",
            "ଖର୍ଚ୍ଚ",
            "କଲି",
            "ଆଜି",
            "میں",
            "نے",
            "خرچ",
            "کیے",
            "کئے",
            "دیے",
            "آج",
            "سے",
            // Spanish, Portuguese, French, German
            "gasté",
            "gaste",
            "pagué",
            "pague",
            "compré",
            "de",
            "del",
            "con",
            "el",
            "la",
            "los",
            "las",
            "un",
            "una",
            "y",
            "gastei",
            "paguei",
            "comprei",
            "do",
            "da",
            "com",
            "o",
            "os",
            "as",
            "um",
            "uma",
            "e",
            "j",
            "ai",
            "dépensé",
            "payé",
            "acheté",
            "des",
            "du",
            "le",
            "les",
            "une",
            "avec",
            "par",
            "et",
            "ich",
            "habe",
            "hab",
            "ausgegeben",
            "bezahlt",
            "gekauft",
            "mit",
            "den",
            "die",
            "das",
            "der",
            "ein",
            "eine",
            "und",
            // Russian, Turkish, Arabic, Korean
            "я",
            "потратил",
            "потратила",
            "заплатил",
            "заплатила",
            "купил",
            "купила",
            "с",
            "и",
            "harcadım",
            "ödedim",
            "aldım",
            "ile",
            "ve",
            "دفعت",
            "صرفت",
            "اشتريت",
            "من",
            "و",
            "썼어",
            "썼다",
            "샀어",
            "결제",
        )
}
