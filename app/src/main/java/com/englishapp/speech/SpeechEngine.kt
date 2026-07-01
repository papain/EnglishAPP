package com.englishapp.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Thin wrapper around Android's on-device (offline) speech recognizer.
 *
 * Uses the phone's built-in offline English recognition, so no large model is
 * bundled and audio never leaves the device. Precise phoneme-level pronunciation
 * scoring (design doc 03) is a later phase; for now we surface a coarse
 * "clarity" score derived from recognition confidence.
 */
class SpeechEngine(
    private val context: Context,
    private val onState: (Boolean) -> Unit,
    private val onPartial: (String) -> Unit,
    private val onResult: (String, Int?) -> Unit,
    private val onError: (String) -> Unit,
) {
    private var recognizer: SpeechRecognizer? = null

    private fun ensure(): SpeechRecognizer? {
        recognizer?.let { return it }
        recognizer = try {
            when {
                Build.VERSION.SDK_INT >= 31 &&
                    SpeechRecognizer.isOnDeviceRecognitionAvailable(context) ->
                    SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                SpeechRecognizer.isRecognitionAvailable(context) ->
                    SpeechRecognizer.createSpeechRecognizer(context)
                else -> null
            }
        } catch (e: Exception) {
            null
        }
        recognizer?.setRecognitionListener(listener)
        return recognizer
    }

    fun start() {
        val r = ensure()
        if (r == null) {
            onError("这台手机的离线语音识别不可用。请到系统设置下载英文离线语音包后重试。")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        try {
            onState(true)
            r.startListening(intent)
        } catch (e: Exception) {
            onState(false)
            onError("启动录音失败：${e.message}")
        }
    }

    fun stop() {
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
        onState(false)
    }

    fun destroy() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
            onState(false)
            onError(errorText(error))
        }

        override fun onResults(results: Bundle?) {
            onState(false)
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            val conf = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
            val clarity = conf
                ?.takeIf { it.isNotEmpty() }
                ?.let { (it.average() * 100).toInt().coerceIn(0, 100) }
            if (text.isBlank()) onError("没听清，请再说一遍。") else onResult(text, clarity)
        }

        override fun onPartialResults(partialResults: Bundle?) {
            partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.let { onPartial(it) }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun errorText(code: Int): String = when (code) {
        SpeechRecognizer.ERROR_AUDIO -> "录音出错"
        SpeechRecognizer.ERROR_CLIENT -> "识别客户端错误"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "缺少麦克风权限"
        SpeechRecognizer.ERROR_NETWORK -> "网络错误（请确保已安装英文离线语音包）"
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "网络超时"
        SpeechRecognizer.ERROR_NO_MATCH -> "没听清，请再说一遍"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "识别器忙，请稍候再试"
        SpeechRecognizer.ERROR_SERVER -> "服务端错误"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "没有检测到说话"
        else -> "识别失败（错误码 $code）。若持续失败，请到系统设置下载英文离线语音包。"
    }
}
