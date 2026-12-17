package com.example.ai

import android.app.ActivityManager
import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import java.io.File

class LocalLlmRuntime(private val context: Context) : AutoCloseable {
    private val lock = Any()
    private var inference: LlmInference? = null
    private var session: LlmInferenceSession? = null
    @Volatile private var stopped = false

    fun isLoaded(): Boolean = synchronized(lock) { inference != null && session != null }

    fun load(modelFile: File): String? = synchronized(lock) {
        if (!modelFile.isFile || modelFile.length() != ModelManager.EXPECTED_MODEL_SIZE_BYTES) {
            return "The downloaded model is missing or incomplete."
        }
        val memory = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memory)
        if (memory.availMem < 1_500L * 1024 * 1024) {
            return "Insufficient available memory. Close other apps and try again."
        }
        try {
            closeLocked()
            stopped = false
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelFile.absolutePath)
                .setMaxTokens(1024)
                .setMaxTopK(40)
                .setPreferredBackend(LlmInference.Backend.CPU)
                .build()
            inference = LlmInference.createFromOptions(context, options)
            val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
                .setTopK(40)
                .setTopP(0.9f)
                .setTemperature(0.7f)
                .setRandomSeed(System.currentTimeMillis().toInt())
                .build()
            session = LlmInferenceSession.createFromOptions(inference!!, sessionOptions)
            null
        } catch (error: Throwable) {
            closeLocked()
            "Unable to load the local model: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    fun generate(
        prompt: String,
        onPartial: (String) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        val activeSession = synchronized(lock) { session }
        if (activeSession == null) {
            onError("Load the local model before starting AI.")
            return
        }
        stopped = false
        try {
            activeSession.addQueryChunk(prompt)
            activeSession.generateResponseAsync { partial, done ->
                if (stopped) return@generateResponseAsync
                if (!partial.isNullOrBlank()) onPartial(partial)
                if (done) onComplete()
            }
        } catch (error: Throwable) {
            if (!stopped) onError("Generation failed: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    fun stop() {
        synchronized(lock) {
            stopped = true
            runCatching { session?.cancelGenerateResponseAsync() }
        }
    }

    private fun closeLocked() {
        runCatching { session?.close() }
        session = null
        runCatching { inference?.close() }
        inference = null
    }

    override fun close() = synchronized(lock) {
        stopped = true
        closeLocked()
    }
}
