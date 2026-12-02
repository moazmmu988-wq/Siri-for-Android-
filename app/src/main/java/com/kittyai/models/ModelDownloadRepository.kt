package com.kittyai.models

import android.content.Context
import android.os.StatFs
import java.io.File

class ModelDownloadRepository(context: Context) {
    private val directory = File(context.filesDir, "models").apply {
        if (!exists()) mkdirs()
    }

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
        val size = model.sizeBytes ?: return false
        return size > 0 && availableBytes() >= size + reserveBytes
    }

    fun isPresent(model: AiModel): Boolean {
        val file = modelFile(model)
        val expected = model.sizeBytes ?: return false
        return file.isFile && file.length() == expected
    }

    fun delete(model: AiModel): Boolean {
        val file = modelFile(model)
        return !file.exists() || file.delete()
    }
}
