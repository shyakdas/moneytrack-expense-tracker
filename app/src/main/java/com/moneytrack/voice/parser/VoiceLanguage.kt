// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/** Languages voice entry understands, with the speech recognizer tag used for each. */
enum class VoiceLanguage(val tag: String, val nativeName: String) {
    ENGLISH("en-IN", "English"),
    HINDI("hi-IN", "हिन्दी"),
    BENGALI("bn-IN", "বাংলা"),
    KANNADA("kn-IN", "ಕನ್ನಡ"),
    ;

    companion object {
        /** Maps a recognizer tag such as "bn-IN" or "kn" to a language, or null when it isn't one we support. */
        fun fromTag(tag: String?): VoiceLanguage? {
            val code = tag?.substringBefore('-')?.substringBefore('_')?.lowercase() ?: return null
            return entries.firstOrNull { it.tag.substringBefore('-') == code }
        }

        /**
         * Guesses the language from the script of [text]. Latin text counts as English, which also covers
         * Hinglish typed out in English letters.
         */
        fun fromScript(text: String): VoiceLanguage {
            var devanagari = 0
            var bengali = 0
            var kannada = 0
            text.forEach { char ->
                when (char) {
                    in '\u0900'..'\u097F' -> devanagari++
                    in '\u0980'..'\u09FF' -> bengali++
                    in '\u0C80'..'\u0CFF' -> kannada++
                }
            }
            val best = maxOf(devanagari, bengali, kannada)
            return when {
                best == 0 -> ENGLISH
                best == bengali -> BENGALI
                best == kannada -> KANNADA
                else -> HINDI
            }
        }
    }
}
