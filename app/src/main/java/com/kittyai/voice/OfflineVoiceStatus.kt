package com.kittyai.voice

import android.content.Context
import android.speech.SpeechRecognizer

data class VoiceStatus(
    val recognitionAvailable: Boolean,
    val offlineEngineIntegrated: Boolean,
    val ttsEngineIntegrated: Boolean,
    val message: String
)

object OfflineVoiceStatus {
    fun check(context: Context): VoiceStatus {
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        return VoiceStatus(
            recognitionAvailable = available,
            offlineEngineIntegrated = false,
            ttsEngineIntegrated = false,
            message = if (available) {
                "خدمة التعرف موجودة، لكن التشغيل دون إنترنت لم يتم التحقق منه بعد"
            } else {
                "لا توجد خدمة تعرف على الكلام متاحة على الجهاز"
            }
        )
    }
}
