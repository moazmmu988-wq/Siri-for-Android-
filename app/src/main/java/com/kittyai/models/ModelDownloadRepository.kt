package com.kittyai.models

import android.content.Context
import android.os.StatFs
import java.io.File
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

class ModelDownloadRepository(context: Context) {
    private val directory = File(context.filesDir, "models").apply { mkdirs() }

    fun availableBytes(): Long = StatFs(directory.absolutePath).availableBytes

    fun modelFile(model: AiModel): File {
        val safeName = model.fileName.substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        require(safeName.endsWith(".gguf", ignoreCase = true)) {
            "Only GGUF files are accepted"
        }
        return File(directory, safeName)
    }

    fun hasEnoughSpace(model: AiModel, reserveBytes: Long = 256L * 1024 * 1024): Boolean {
        val size = model.sizeBytes ?: return availableBytes() > reserveBytes
        return size > 0 && availableBytes() >= size + reserveBytes
    }

    fun isPresent(model: AiModel): Boolean {
        val file = modelFile(model)
        return file.isFile && file.length() > 0L &&
            (model.sizeBytes == null || file.length() == model.sizeBytes)
    }

    fun delete(model: AiModel): Boolean {
        val finalFile = modelFile(model)
        val partialFile = File(directory, finalFile.name + ".part")
        return (!finalFile.exists() || finalFile.delete()) &&
            (!partialFile.exists() || partialFile.delete())
    }

    fun startDownload(
        model: AiModel,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
        onComplete: (Result<File>) -> Unit
    ): DownloadTask {
        val url = requireNotNull(model.downloadUrl) { "رابط التنزيل غير متوفر" }
        val destination = modelFile(model)
        val partial = File(directory, destination.name + ".part")
        val task = DownloadTask()

        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "KittyAI-Android")
                    if (partial.exists() && partial.length() > 0L) {
                        setRequestProperty("Range", "bytes=${partial.length()}-")
                    }
                }

                val response = connection.responseCode
                if (response != HttpURLConnection.HTTP_OK &&
                    response != HttpURLConnection.HTTP_PARTIAL
                ) {
                    error("فشل التنزيل: HTTP $response")
                }

                val existingBytes =
                    if (response == HttpURLConnection.HTTP_PARTIAL) partial.length() else 0L
                if (response == HttpURLConnection.HTTP_OK && partial.exists()) {
                    partial.delete()
                }

                val responseLength = connection.getHeaderFieldLong("Content-Length", -1L)
                val totalBytes = if (responseLength >= 0L) {
                    responseLength + existingBytes
                } else {
                    model.sizeBytes
                }

                if (totalBytes != null &&
                    availableBytes() < (totalBytes - existingBytes).coerceAtLeast(0L) +
                    256L * 1024 * 1024
                ) {
                    error("المساحة المتاحة غير كافية")
                }

                connection.inputStream.use { input ->
                    RandomAccessFile(partial, "rw").use { output ->
                        output.seek(existingBytes)
                        val buffer = ByteArray(128 * 1024)
                        var downloaded = existingBytes
                        while (true) {
                            if (task.isCancelled()) {
                                onComplete(Result.failure(InterruptedException("تم إلغاء التنزيل")))
                                return@Thread
                            }
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            downloaded += count
                            onProgress(downloaded, totalBytes)
                        }
                    }
                }

                if (model.sizeBytes != null && partial.length() != model.sizeBytes) {
                    error("حجم الملف لا يطابق الحجم المتوقع")
                }
                if (totalBytes != null && partial.length() != totalBytes) {
                    error("التنزيل غير مكتمل")
                }
                if (partial.length() <= 0L) error("الملف الذي تم تنزيله فارغ")

                if (destination.exists()) destination.delete()
                if (!partial.renameTo(destination)) error("تعذر حفظ الملف النهائي")
                onComplete(Result.success(destination))
            } catch (e: Exception) {
                onComplete(Result.failure(e))
            } finally {
                connection?.disconnect()
            }
        }.start()

        return task
    }

    class DownloadTask {
        private val cancelled = AtomicBoolean(false)
        fun cancel() {
            cancelled.set(true)
        }
        fun isCancelled(): Boolean = cancelled.get()
    }
}
