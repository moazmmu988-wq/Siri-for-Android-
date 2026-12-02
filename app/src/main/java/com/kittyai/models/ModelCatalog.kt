package com.kittyai.models

/**
 * Placeholder catalog: intentionally contains no fabricated download URLs,
 * file sizes, or hashes. Populate only with verified Hugging Face artifacts.
 */
object ModelCatalog {
    val models = listOf(
        AiModel(
            id = "sample-2b",
            name = "نموذج خفيف (2B)",
            description = "عنصر توضيحي. أضف بيانات نموذج GGUF موثوقة قبل تفعيل التنزيل.",
            parameterCount = "2B",
            quantization = Quantization.UD_IQ2_XXS,
            tier = ModelTier.LIGHT,
            downloadUrl = null,
            fileName = "model-2b.gguf",
            sizeBytes = null,
            minimumRamMb = 2500,
            recommendedRamMb = 4000,
            sha256 = null,
            contextLength = 2048
        ),
        AiModel(
            id = "sample-3b",
            name = "نموذج متوازن (3B)",
            description = "عنصر توضيحي. أضف بيانات نموذج GGUF موثوقة قبل تفعيل التنزيل.",
            parameterCount = "3B",
            quantization = Quantization.IQ3_M,
            tier = ModelTier.BALANCED,
            downloadUrl = null,
            fileName = "model-3b.gguf",
            sizeBytes = null,
            minimumRamMb = 4000,
            recommendedRamMb = 6000,
            sha256 = null,
            contextLength = 4096
        ),
        AiModel(
            id = "sample-4b",
            name = "نموذج قوي (4B)",
            description = "عنصر توضيحي. أضف بيانات نموذج GGUF موثوقة قبل تفعيل التنزيل.",
            parameterCount = "4B",
            quantization = Quantization.Q4_K_M,
            tier = ModelTier.POWERFUL,
            downloadUrl = null,
            fileName = "model-4b.gguf",
            sizeBytes = null,
            minimumRamMb = 6000,
            recommendedRamMb = 8000,
            sha256 = null,
            contextLength = 4096
        )
    )
}
