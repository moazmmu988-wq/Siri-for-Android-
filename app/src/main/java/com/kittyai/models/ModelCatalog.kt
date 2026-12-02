package com.kittyai.models

object ModelCatalog {
    val models = listOf(
        AiModel(
            id = "qwen-0.5b-q5-k-m",
            name = "Qwen 0.5B · مساعد خفيف",
            description = "نموذج صغير للمساعدة السريعة، وقدراته محدودة مقارنة بالنموذج الأساسي.",
            parameterCount = "0.5B",
            quantization = Quantization.Q5_K_M,
            tier = ModelTier.LIGHT,
            downloadUrl = "https://huggingface.co/second-state/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/Qwen2.5-0.5B-Instruct-Q5_K_M.gguf?download=true",
            fileName = "Qwen2.5-0.5B-Instruct-Q5_K_M.gguf",
            sizeBytes = null,
            minimumRamMb = 1800,
            recommendedRamMb = 3000,
            sha256 = null,
            contextLength = 2048
        ),
        AiModel(
            id = "qwen-1.5b-q4-k-m",
            name = "Qwen 1.5B · النموذج الأساسي",
            description = "نموذج تعليمات متوسط الحجم للاستخدام العام.",
            parameterCount = "1.5B",
            quantization = Quantization.Q4_K_M,
            tier = ModelTier.BALANCED,
            downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/qwen2.5-1.5b-instruct-q4_k_m.gguf?download=true",
            fileName = "qwen2.5-1.5b-instruct-q4_k_m.gguf",
            sizeBytes = null,
            minimumRamMb = 2500,
            recommendedRamMb = 4000,
            sha256 = null,
            contextLength = 4096
        )
    )
}
