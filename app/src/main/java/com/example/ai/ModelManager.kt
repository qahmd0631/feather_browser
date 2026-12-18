package com.example.ai

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ModelCompatibility(
    val isCompatible: Boolean,
    val message: String,
    val estimatedRamBytes: Long,
    val availableRamBytes: Long,
    val freeStorageBytes: Long
)

sealed class ModelStatus {
    data object NotDownloaded : ModelStatus()
    data class Downloading(val downloadedBytes: Long, val totalBytes: Long) : ModelStatus()
    data object Verifying : ModelStatus()
    data object Ready : ModelStatus()
    data class Error(val message: String) : ModelStatus()
}

class ModelManager(private val context: Context) {
    companion object {
        const val MODEL_NAME = "SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task"
        const val MODEL_URL =
            "https://huggingface.co/litert-community/SmolLM-135M-Instruct/resolve/main/" +
            "SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task"
        const val MIN_FREE_STORAGE_BYTES = 700L * 1024 * 1024
        const val MIN_AVAILABLE_RAM_BYTES = 1_500L * 1024 * 1024
        const val EXPECTED_MODEL_SIZE_BYTES = 166_754_726L
    }

    private val modelDir: File = File(context.filesDir, "models").apply { mkdirs() }
    val modelFile: File = File(modelDir, MODEL_NAME)
    private val tempFile: File = File(modelDir, "$MODEL_NAME.part")

    private val _status = MutableStateFlow<ModelStatus>(if (isInstalled()) ModelStatus.Ready else ModelStatus.NotDownloaded)
    val status: StateFlow<ModelStatus> = _status.asStateFlow()

    fun isInstalled(): Boolean = modelFile.isFile && modelFile.length() == EXPECTED_MODEL_SIZE_BYTES

    fun installedSizeBytes(): Long =
        if (modelFile.isFile) modelFile.length() else 0L

    fun compatibility(): ModelCompatibility {
        val memory = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memory)
        val stat = StatFs(modelDir.absolutePath)
        val freeStorage = stat.availableBytes
        val is64Bit = Build.SUPPORTED_64_BIT_ABIS.isNotEmpty()
        val compatibleAbi = Build.SUPPORTED_ABIS.any { it in setOf("arm64-v8a", "x86_64") }
        val message = when {
            !is64Bit -> "This model requires a 64-bit Android device."
            !compatibleAbi -> "This device ABI is not supported by the local runtime."
            memory.availMem < MIN_AVAILABLE_RAM_BYTES -> "This device does not currently have enough available RAM."
            freeStorage < MIN_FREE_STORAGE_BYTES -> "More free storage is required to download and verify the model."
            else -> "Compatible. The model runs entirely on this device."
        }
        return ModelCompatibility(
            isCompatible = is64Bit && compatibleAbi &&
                memory.availMem >= MIN_AVAILABLE_RAM_BYTES &&
                freeStorage >= MIN_FREE_STORAGE_BYTES,
            message = message,
            estimatedRamBytes = 400L * 1024 * 1024,
            availableRamBytes = memory.availMem,
            freeStorageBytes = freeStorage
        )
    }

    suspend fun download(onDownloaded: () -> Unit = {}) = withContext(Dispatchers.IO) {
        val compatibility = compatibility()
        if (!compatibility.isCompatible) {
            _status.value = ModelStatus.Error(compatibility.message)
            return@withContext
        }
        tempFile.delete()
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 60_000
                instanceFollowRedirects = true
            }
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Model download failed with HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0 }
                ?: 166_754_726L
            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(256 * 1024)
                    var downloaded = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        _status.value = ModelStatus.Downloading(downloaded, total)
                    }
                }
            }
            val downloadedSize = tempFile.length()
            if (downloadedSize != EXPECTED_MODEL_SIZE_BYTES) {
                throw IllegalStateException(
                    "Downloaded model failed verification: expected $EXPECTED_MODEL_SIZE_BYTES bytes, got $downloadedSize."
                )
            }
            _status.value = ModelStatus.Verifying
            if (!tempFile.renameTo(modelFile)) {
                modelFile.delete()
                if (!tempFile.renameTo(modelFile)) throw IllegalStateException("Unable to install the downloaded model.")
            }
            _status.value = ModelStatus.Ready
            onDownloaded()
        } catch (error: Throwable) {
            tempFile.delete()
            _status.value = ModelStatus.Error(error.message ?: "Model download failed.")
        } finally {
            connection?.disconnect()
        }
    }

    fun delete(): Boolean {
        tempFile.delete()
        val deleted = modelFile.delete()
        _status.value = ModelStatus.NotDownloaded
        return deleted || !modelFile.exists()
    }
}
