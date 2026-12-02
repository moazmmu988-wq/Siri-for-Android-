package com.kittyai.models

enum class Quantization(val label: String) {
    UD_IQ2_XXS("UD-IQ2_XXS"),
    IQ3_M("IQ3_M"),
    Q5_K_M("Q5_K_M"),
    Q4_K_M("Q4_K_M")
}

enum class ModelTier(val label: String) {
    LIGHT("خفيف جدًا"),
    BALANCED("متوسط"),
    POWERFUL("قوي")
}

data class AiModel(
    val id: String,
    val name: String,
    val description: String,
    val parameterCount: String,
    val quantization: Quantization,
    val tier: ModelTier,
    val downloadUrl: String?,
    val fileName: String,
    val sizeBytes: Long?,
    val minimumRamMb: Int,
    val recommendedRamMb: Int,
    val sha256: String?,
    val contextLength: Int
) {
    val isDownloadConfigured: Boolean
        get() = !downloadUrl.isNullOrBlank() &&
            sizeBytes != null && sizeBytes > 0 &&
            !sha256.isNullOrBlank()
}
