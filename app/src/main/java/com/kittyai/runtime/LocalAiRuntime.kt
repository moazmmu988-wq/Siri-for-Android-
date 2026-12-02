package com.kittyai.runtime

import java.io.File

enum class RuntimeState {
    NOT_INSTALLED,
    MODEL_MISSING,
    READY,
    RUNNING,
    ERROR
}

data class RuntimeStatus(
    val state: RuntimeState,
    val message: String
)

interface LocalAiRuntime {
    fun status(modelFile: File?): RuntimeStatus
    suspend fun generate(modelFile: File, prompt: String, maxTokens: Int): String
}

/**
 * Honest placeholder until a tested llama.cpp Android/JNI engine is integrated.
 * This class deliberately does not pretend to generate AI responses.
 */
class UnavailableLocalAiRuntime : LocalAiRuntime {
    override fun status(modelFile: File?): RuntimeStatus {
        return if (modelFile == null || !modelFile.exists()) {
            RuntimeStatus(RuntimeState.MODEL_MISSING, "حمّل نموذج GGUF أولاً")
        } else {
            RuntimeStatus(RuntimeState.NOT_INSTALLED, "محرك الذكاء المحلي لم يتم تثبيته بعد")
        }
    }

    override suspend fun generate(modelFile: File, prompt: String, maxTokens: Int): String {
        throw UnsupportedOperationException("محرك الذكاء المحلي غير موصول حتى الآن")
    }
}
