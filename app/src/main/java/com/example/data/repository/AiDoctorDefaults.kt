package com.example.data.repository

internal object AiDoctorDefaults {
    const val SERVICE_NAME: String = "Kiyara Router"
    const val ENDPOINT: String = "https://kiyararouter.web.id/v1/chat/completions"
    // No provider key ships with the app. Empty means the user must enter
    // their own key in AI Doctor (stored encrypted on-device).
    const val API_KEY: String = ""
    const val MODEL: String = "deepseek-ai/deepseek-v4.1-flash"

    data class ModelPreset(val id: String, val label: String)

    val modelPresets: List<ModelPreset> = listOf(
        ModelPreset("deepseek-ai/deepseek-v4.1-flash", "DeepSeek V4.1 Flash"),
        ModelPreset("deepseek-ai/deepseek-v4-pro-0813", "DeepSeek V4 Pro"),
        ModelPreset("z-ai/glm-5.3-flash", "GLM 5.3 Flash"),
        ModelPreset("qwen/qwen3.8-flash", "Qwen3.8 Flash"),
        ModelPreset("openai/gpt-6-luna", "GPT-6 Luna"),
        ModelPreset("anthropic/claude-sonnet-5.5", "Claude Sonnet 5.5"),
        ModelPreset("nvidia/nemotron-3-ultra-550b-a55b:free", "Nemotron Ultra (Free)")
    )

    // Meta Muse (api.meta.ai) models announced on dev.meta.ai. No key ships
    // with the app: the user creates their own key there (shown once) and
    // pays Meta per token (Spark ~$1.25/$4.25 per 1M input/output tokens,
    // Ember ~$0.07/$0.35, Wonder preview ~$4/$20).
    const val META_MODEL: String = "muse-spark-1.3"

    val metaModelPresets: List<ModelPreset> = listOf(
        ModelPreset("muse-spark-1.3", "Muse Spark 1.3"),
        ModelPreset("muse-spark-1.2", "Muse Spark 1.2"),
        ModelPreset("muse-spark-1.1", "Muse Spark 1.1"),
        ModelPreset("muse-ember-1.1", "Muse Ember 1.1"),
        ModelPreset("muse-wonder-1.0", "Muse Wonder 1.0 (معاينة)")
    )
}
