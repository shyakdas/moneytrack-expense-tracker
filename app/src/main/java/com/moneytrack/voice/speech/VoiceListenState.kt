// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.speech

import com.moneytrack.voice.parser.VoiceLanguage

/** Where speech recognition is, as shown on the listening sheet. */
sealed interface VoiceListenState {
    data object Idle : VoiceListenState

    data class Listening(
        val partialText: String,
        val isOnDevice: Boolean,
        val detectedLanguage: VoiceLanguage?,
    ) : VoiceListenState

    data class Processing(val partialText: String) : VoiceListenState

    data class Heard(
        val text: String,
        val detectedLanguage: VoiceLanguage?,
    ) : VoiceListenState

    data class Failed(val reason: VoiceFailure) : VoiceListenState
}

enum class VoiceFailure {
    /** Nothing was understood, or the user stayed quiet. */
    NOT_CAUGHT,

    /** The microphone permission isn't granted. */
    NO_PERMISSION,

    /** The phone has no speech recognizer. */
    UNAVAILABLE,

    /** The recognizer needs a language pack or internet that isn't there. */
    NEEDS_LANGUAGE_PACK,

    /** The phone is locked and the microphone permission has to be granted after unlocking. */
    NEEDS_UNLOCK,

    /** The recognizer is busy or failed for another reason. */
    OTHER,
}
