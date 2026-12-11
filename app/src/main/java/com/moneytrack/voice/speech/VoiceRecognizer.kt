// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.RequiresApi
import com.moneytrack.voice.parser.VoiceLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlinx.coroutines.flow.asStateFlow

/**
 * Wraps Android's built-in [SpeechRecognizer]. It prefers the on-device recognizer (Android 12 and later) so audio
 * stays on the phone, and falls back to the standard recognizer when the language pack isn't installed.
 *
 * On Android 14 and later, [start] with a null language lets the recognizer detect English, Hindi, Bengali or
 * Kannada by itself. On older phones the caller passes the language to listen in.
 *
 * Call every method on the main thread, and call [destroy] when the screen goes away.
 */
@Suppress("TooManyFunctions")
class VoiceRecognizer(context: Context) {

    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null
    private var usingOnDevice = false
    private var requestedLanguage: VoiceLanguage? = null
    private var detectedLanguage: VoiceLanguage? = null
    private var lastPartial = ""
    private var triedFallback = false

    private val _state = MutableStateFlow<VoiceListenState>(VoiceListenState.Idle)
    val state: StateFlow<VoiceListenState> = _state.asStateFlow()

    /** True when this phone can detect the spoken language by itself. */
    val canDetectLanguage: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    fun start(language: VoiceLanguage?) {
        requestedLanguage = language
        detectedLanguage = null
        lastPartial = ""
        triedFallback = false
        if (!SpeechRecognizer.isRecognitionAvailable(appContext) && !isOnDeviceAvailable()) {
            _state.value = VoiceListenState.Failed(VoiceFailure.UNAVAILABLE)
            return
        }
        listen(onDevice = isOnDeviceAvailable())
    }

    /** Stops listening and processes what was heard so far. */
    fun stop() {
        recognizer?.stopListening()
    }

    fun cancel() {
        recognizer?.cancel()
        _state.value = VoiceListenState.Idle
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
        _state.value = VoiceListenState.Idle
    }

    private fun listen(onDevice: Boolean) {
        recognizer?.destroy()
        // Some phones throw when the recognizer is created, so a failure here becomes a normal error state.
        val created = runCatching { createRecognizer(onDevice) }.getOrNull()
        if (created == null) {
            _state.value = VoiceListenState.Failed(VoiceFailure.UNAVAILABLE)
            return
        }
        recognizer = created
        usingOnDevice = onDevice
        created.setRecognitionListener(listener)
        _state.value = VoiceListenState.Listening(
            partialText = "",
            isOnDevice = onDevice,
            detectedLanguage = null,
        )
        runCatching { created.startListening(recognizerIntent()) }
            .onFailure { _state.value = VoiceListenState.Failed(VoiceFailure.OTHER) }
    }

    private fun createRecognizer(onDevice: Boolean): SpeechRecognizer =
        if (onDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
        } else {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }

    private fun isOnDeviceAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)

    private fun recognizerIntent(): Intent {
        val primary = requestedLanguage ?: VoiceLanguage.fromTag(Locale.getDefault().language)
            ?: VoiceLanguage.ENGLISH
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, primary.tag)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            if (requestedLanguage == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                addLanguageDetection(this)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun addLanguageDetection(intent: Intent) {
        val tags = ArrayList(VoiceLanguage.entries.map(VoiceLanguage::tag))
        intent.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_DETECTION, true)
        intent.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED_LANGUAGES, tags)
        intent.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH, RecognizerIntent.LANGUAGE_SWITCH_BALANCED)
        intent.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES, tags)
    }

    private fun onError(error: Int) {
        val needsPack = error == ERROR_LANGUAGE_NOT_SUPPORTED || error == ERROR_LANGUAGE_UNAVAILABLE
        val canFallBack = usingOnDevice && !triedFallback
        if (canFallBack && (needsPack || error == SpeechRecognizer.ERROR_CLIENT)) {
            // The on-device pack for this language is missing, so try Google's standard recognizer instead.
            triedFallback = true
            listen(onDevice = false)
            return
        }
        val failure = when (error) {
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> VoiceFailure.NOT_CAUGHT
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> VoiceFailure.NO_PERMISSION
            ERROR_LANGUAGE_NOT_SUPPORTED,
            ERROR_LANGUAGE_UNAVAILABLE,
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
            SpeechRecognizer.ERROR_SERVER,
            -> VoiceFailure.NEEDS_LANGUAGE_PACK
            else -> VoiceFailure.OTHER
        }
        val heardSomething = lastPartial.isNotBlank() && failure == VoiceFailure.NOT_CAUGHT
        _state.value = if (heardSomething) {
            VoiceListenState.Heard(text = lastPartial, detectedLanguage = detectedLanguage)
        } else {
            VoiceListenState.Failed(failure)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun onLanguageDetected(results: Bundle) {
        detectedLanguage = VoiceLanguage.fromTag(results.getString(SpeechRecognizer.DETECTED_LANGUAGE))
        val current = _state.value
        if (current is VoiceListenState.Listening) {
            _state.value = current.copy(detectedLanguage = detectedLanguage)
        }
    }

    private fun Bundle?.firstResult(): String =
        this?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit

        override fun onBeginningOfSpeech() = Unit

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _state.value = VoiceListenState.Processing(partialText = lastPartial)
        }

        override fun onError(error: Int) = this@VoiceRecognizer.onError(error)

        override fun onResults(results: Bundle?) {
            val text = results.firstResult().ifBlank { lastPartial }
            _state.value = if (text.isBlank()) {
                VoiceListenState.Failed(VoiceFailure.NOT_CAUGHT)
            } else {
                VoiceListenState.Heard(text = text, detectedLanguage = detectedLanguage)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults.firstResult()
            if (partial.isBlank()) return
            lastPartial = partial
            _state.value = VoiceListenState.Listening(
                partialText = partial,
                isOnDevice = usingOnDevice,
                detectedLanguage = detectedLanguage,
            )
        }

        override fun onLanguageDetection(results: Bundle) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                onLanguageDetected(results)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private companion object {
        // SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED and ERROR_LANGUAGE_UNAVAILABLE, added in Android 12.
        const val ERROR_LANGUAGE_NOT_SUPPORTED = 12
        const val ERROR_LANGUAGE_UNAVAILABLE = 13
    }
}
