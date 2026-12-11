// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/** Languages voice entry understands, with the speech recognizer tag used for each. */
enum class VoiceLanguage(
    val tag: String,
    val nativeName: String,
) {
    ENGLISH("en-IN", "English"),
    HINDI("hi-IN", "हिन्दी"),
    BENGALI("bn-IN", "বাংলা"),
    KANNADA("kn-IN", "ಕನ್ನಡ"),
    MARATHI("mr-IN", "मराठी"),
    TELUGU("te-IN", "తెలుగు"),
    TAMIL("ta-IN", "தமிழ்"),
    GUJARATI("gu-IN", "ગુજરાતી"),
    URDU("ur-IN", "اردو"),
    MALAYALAM("ml-IN", "മലയാളം"),
    ODIA("or-IN", "ଓଡ଼ିଆ"),
    PUNJABI("pa-IN", "ਪੰਜਾਬੀ"),
    ASSAMESE("as-IN", "অসমীয়া"),
    SPANISH("es-ES", "Español"),
    FRENCH("fr-FR", "Français"),
    GERMAN("de-DE", "Deutsch"),
    PORTUGUESE("pt-BR", "Português"),
    RUSSIAN("ru-RU", "Русский"),
    ARABIC("ar-SA", "العربية"),
    CHINESE("zh-CN", "中文"),
    JAPANESE("ja-JP", "日本語"),
    KOREAN("ko-KR", "한국어"),
    TURKISH("tr-TR", "Türkçe"),
    ;

    companion object {
        /** Maps a recognizer tag such as "bn-IN" or "kn" to a language, or null when it isn't one we support. */
        fun fromTag(tag: String?): VoiceLanguage? {
            val code = tag?.substringBefore('-')?.substringBefore('_')?.lowercase() ?: return null
            return entries.firstOrNull { it.tag.substringBefore('-') == code }
        }

        /**
         * Guesses the language from the script of [text]. Latin text counts as English, which also covers
         * Hinglish typed out in English letters, unless it has letters only another language uses ("ñ", "ß").
         * Devanagari counts as Hindi, since Marathi is written in the same script.
         */
        fun fromScript(text: String): VoiceLanguage {
            val counts = IntArray(entries.size)
            text.forEach { char -> scriptOf(char)?.let { counts[it.ordinal]++ } }
            val best = counts.indices.maxByOrNull { counts[it] }?.takeIf { counts[it] > 0 }
            val bestLanguage = best?.let { entries[it] } ?: return latinLanguage(text)
            return refine(bestLanguage, text, counts)
        }

        private fun refine(
            language: VoiceLanguage,
            text: String,
            counts: IntArray,
        ): VoiceLanguage =
            when {
                language == BENGALI && text.any { it in ASSAMESE_ONLY_LETTERS } -> ASSAMESE
                language == ARABIC && text.any { it in URDU_ONLY_LETTERS } -> URDU
                language == CHINESE && counts[JAPANESE.ordinal] > 0 -> JAPANESE
                else -> language
            }

        @Suppress("CyclomaticComplexMethod")
        private fun scriptOf(char: Char): VoiceLanguage? =
            when (char) {
                in 'ऀ'..'ॿ' -> HINDI
                in 'ঀ'..'৿' -> BENGALI
                in '਀'..'੿' -> PUNJABI
                in '઀'..'૿' -> GUJARATI
                in '଀'..'୿' -> ODIA
                in '஀'..'௿' -> TAMIL
                in 'ఀ'..'౿' -> TELUGU
                in 'ಀ'..'೿' -> KANNADA
                in 'ഀ'..'ൿ' -> MALAYALAM
                in '؀'..'ۿ' -> ARABIC
                in 'Ѐ'..'ӿ' -> RUSSIAN
                in '぀'..'ヿ' -> JAPANESE
                in '一'..'鿿' -> CHINESE
                in '가'..'힯', in 'ᄀ'..'ᇿ', in '㄰'..'㆏' -> KOREAN
                else -> null
            }

        private fun latinLanguage(text: String): VoiceLanguage {
            val lower = text.lowercase()
            return LATIN_HINTS.firstOrNull { (_, letters) -> lower.any { it in letters } }?.first ?: ENGLISH
        }

        /** Letters Assamese has and Bengali doesn't (ৰ, ৱ). */
        private const val ASSAMESE_ONLY_LETTERS = "ৰৱ"

        /** Letters Urdu uses and Arabic doesn't (ٹ ڈ ڑ ں ے ۓ ھ ک گ ی پ چ). */
        private const val URDU_ONLY_LETTERS = "ٹڈڑںےۓھکگیپچ"

        /** Letters that only one of the Latin-script languages uses, checked in this order. */
        private val LATIN_HINTS =
            listOf(
                TURKISH to "ğışİ",
                GERMAN to "ßäöü",
                SPANISH to "ñ¿¡",
                PORTUGUESE to "ãõ",
                FRENCH to "œèêëîûù",
            )
    }
}
