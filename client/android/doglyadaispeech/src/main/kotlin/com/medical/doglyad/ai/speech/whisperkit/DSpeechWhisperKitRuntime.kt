package com.medical.doglyad.ai.speech

import android.content.Context
import com.argmaxinc.whisperkit.ExperimentalWhisperKit
import com.argmaxinc.whisperkit.WhisperKit
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

@OptIn(
    ExperimentalWhisperKit::class,
)
class DSpeechWhisperKitRuntime
constructor(
    private val context: Context,
    private val directory: File,
) : DSpeechWhisperKitRuntimeInterface {
    private var model: WhisperKit? = null
    private var isInitialized = false
    private var onText: ((String) -> Unit)? = null
    private val transcription = DSpeechWhisperKitTranscription()

    override suspend fun prepare(
        onProgress: (DSpeechModelPreparationStatus) -> Unit,
    ) {
        currentCoroutineContext().ensureActive()
        if (!DSpeechWhisperKitModel.isSupported()) throw DSpeechError()
        val marker =
            File(
                directory,
                "verified.sha256",
            )
        if (marker.isFile && marker.readText() != fingerprint()) {
            if (!directory.deleteRecursively()) throw DSpeechError()
        }
        val sdk =
            model
                ?: WhisperKit.Builder()
                    .setApplicationContext(
                        context,
                    )
                    .setModel(
                        WhisperKit.Builder.OPENAI_BASE,
                    )
                    .setEncoderBackend(
                        WhisperKit.Builder.CPU_ONLY,
                    )
                    .setDecoderBackend(
                        WhisperKit.Builder.CPU_ONLY,
                    )
                    .setCallback { what, result ->
                        if (
                            what == WhisperKit.TextOutputCallback.MSG_TEXT_OUT ||
                                what == WhisperKit.TextOutputCallback.MSG_CLOSE
                        ) {
                            transcription.append(
                                result.text,
                            )
                            onText?.invoke(
                                transcription.rawText,
                            )
                        }
                    }
                    .build()
                    .also { model = it }
        onProgress(
            DSpeechModelPreparationStatus.Downloading(
                null,
            ),
        )
        sdk.loadModel().collect { progress ->
            val fraction =
                progress.fractionCompleted
                    .toDouble()
                    .coerceIn(
                        0.0,
                        1.0,
                    )
            onProgress(
                DSpeechModelPreparationStatus.Downloading(
                    fraction,
                ),
            )
        }
        currentCoroutineContext().ensureActive()
        onProgress(
            DSpeechModelPreparationStatus.Loading,
        )
        initialize(
            sdk,
        )
        currentCoroutineContext().ensureActive()
        val fingerprint = fingerprint() ?: throw DSpeechError()
        marker.writeText(
            fingerprint,
        )
    }

    override suspend fun start(
        onText: (String) -> Unit,
    ) {
        currentCoroutineContext().ensureActive()
        transcription.clear()
        this.onText = onText
        if (!isInitialized)
            initialize(
                model ?: throw DSpeechError(),
            )
    }

    override fun transcribe(
        audio: ByteArray,
    ) {
        if (!isInitialized || audio.isEmpty() || audio.size % 2 != 0) throw DSpeechError()
        if (
            (model ?: throw DSpeechError()).transcribe(
                audio,
            ) < 0
        )
            throw DSpeechError()
    }

    override fun stop(): String {
        if (!isInitialized) throw DSpeechError()
        try {
            model?.deinitialize()
            return transcription.rawText
        } finally {
            isInitialized = false
            onText = null
            transcription.clear()
        }
    }

    override fun cancel() {
        onText = null
        if (isInitialized) {
            try {
                model?.deinitialize()
            } finally {
                isInitialized = false
                transcription.clear()
            }
        }
    }

    private suspend fun initialize(
        sdk: WhisperKit,
    ) {
        currentCoroutineContext().ensureActive()
        try {
            sdk.init(
                16000,
                1,
                0,
            )
            isInitialized = true
        } catch (
        error: Exception,
        ) {
            runCatching { sdk.deinitialize() }
            throw error
        }
    }

    private fun fingerprint(): String? {
        val names =
            listOf(
                "config.json",
                "tokenizer.json",
                "MelSpectrogram.tflite",
                "AudioEncoder.tflite",
                "TextDecoder.tflite",
            )
        if (
            names.any {
                !File(
                        directory,
                        it,
                    )
                    .isFile ||
                    File(
                            directory,
                            it,
                        )
                        .length() == 0L
            }
        )
            return null
        return names.joinToString(
            "\n",
        ) { name ->
            val file =
                File(
                    directory,
                    name,
                )
            val digest =
                MessageDigest.getInstance(
                    "SHA-256",
                )
            file.inputStream().buffered().use { input ->
                val buffer =
                    ByteArray(
                        65536,
                    )
                while (true) {
                    val count =
                        input.read(
                            buffer,
                        )
                    if (count < 0) break
                    digest.update(
                        buffer,
                        0,
                        count,
                    )
                }
            }
            name +
                ":" +
                digest.digest().joinToString(
                    "",
                ) {
                    "%02x"
                        .format(
                            it,
                        )
                }
        }
    }
}
