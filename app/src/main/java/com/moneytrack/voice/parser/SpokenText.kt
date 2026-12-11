// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/**
 * Text cleanup shared by the voice parser: native digits become ASCII digits, invisible joiners are removed,
 * digits are split from the words they are stuck to ("250rs", "₹250", "1.5k") and everything is lower case.
 */
internal object SpokenText {

    private val nativeDigitZeros = charArrayOf(
        '\u0966', // Devanagari ०
        '\u09E6', // Bengali ০
        '\u0CE6', // Kannada ೦
    )
    private val digitWordBoundary = Regex("(?<=\\d)(?=[^\\d.,])|(?<=[^\\d.,])(?=\\d)")
    private val thousandsSeparator = Regex("(?<=\\d),(?=\\d)")
    private val spaces = Regex("\\s+")
    private const val DIGITS_IN_A_SCRIPT = 10

    fun normalize(text: String): String {
        val withAsciiDigits = buildString(text.length) {
            text.forEach { char -> append(toAsciiDigit(char)) }
        }
        return withAsciiDigits
            .replace("\u200C", "")
            .replace("\u200D", "")
            .replace("₹", " rs ")
            .replace(thousandsSeparator, "")
            .replace(digitWordBoundary, " ")
            .lowercase()
            .replace(spaces, " ")
            .trim()
    }

    /** Splits normalized text into words, dropping punctuation around them. */
    fun tokens(normalized: String): List<String> =
        normalized.split(' ')
            .map { token -> token.trim { char -> !char.isLetterOrDigit() && !isIndicMark(char) } }
            .filter(String::isNotEmpty)

    /**
     * True when [keyword] is in [normalized] as a word. Words in English letters must match whole words, with an
     * optional plural "s" (so "car" doesn't match "card"). Indic words must start a word and may carry a short
     * ending ("ಊಟಕ್ಕೆ", "খাবারের"), but not a long one, so "बिल" doesn't match "बिलकुल".
     */
    fun containsKeyword(normalized: String, keyword: String): Boolean {
        val key = normalize(keyword)
        if (key.isEmpty()) return false
        val text = " " + normalized.map { if (it.isLetterOrDigit() || isIndicMark(it)) it else ' ' }.joinToString("")
        val language = VoiceLanguage.fromScript(key)
        var from = text.indexOf(" $key")
        var found = false
        while (from >= 0 && !found) {
            val ending = text.substring(from + key.length + 1).substringBefore(' ')
            found = isAllowedEnding(ending, language)
            from = text.indexOf(" $key", from + 1)
        }
        return found
    }

    private fun isAllowedEnding(ending: String, language: VoiceLanguage): Boolean = when (language) {
        VoiceLanguage.ENGLISH -> ending.isEmpty() || ending == "s"
        VoiceLanguage.HINDI -> ending.isEmpty() || ending in hindiEndings
        VoiceLanguage.BENGALI -> ending.isEmpty() || ending in bengaliEndings
        VoiceLanguage.KANNADA -> ending.length <= MAX_KANNADA_ENDING
    }

    private val hindiEndings = setOf("ों", "ें", "े", "ो", "ी", "ा")
    private val bengaliEndings = setOf("ে", "র", "ের", "য়", "টা", "টি", "তে")

    private fun toAsciiDigit(char: Char): Char {
        nativeDigitZeros.forEach { zero ->
            val offset = char - zero
            if (offset in 0 until DIGITS_IN_A_SCRIPT) return '0' + offset
        }
        return char
    }

    private fun isIndicMark(char: Char): Boolean =
        Character.getType(char) == Character.NON_SPACING_MARK.toInt() ||
            Character.getType(char) == Character.COMBINING_SPACING_MARK.toInt()

    private const val MAX_KANNADA_ENDING = 6
}
