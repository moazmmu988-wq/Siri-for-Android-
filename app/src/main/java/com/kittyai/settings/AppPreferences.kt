package com.kittyai.settings

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("kitty_settings", Context.MODE_PRIVATE)

    var selectedCharacter: String
        get() = prefs.getString("selected_character", "KITTY") ?: "KITTY"
        set(value) { prefs.edit().putString("selected_character", value).apply() }

    var selectedModel: String
        get() = prefs.getString("selected_model", "qwen-0.5b-q5-k-m") ?: "qwen-0.5b-q5-k-m"
        set(value) { prefs.edit().putString("selected_model", value).apply() }

    var voiceEnabled: Boolean
        get() = prefs.getBoolean("voice_enabled", false)
        set(value) { prefs.edit().putBoolean("voice_enabled", value).apply() }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) { prefs.edit().putBoolean("sound_enabled", value).apply() }

    var contextLength: Int
        get() = prefs.getInt("context_length", 2048)
        set(value) { prefs.edit().putInt("context_length", value.coerceIn(512, 8192)).apply() }

    fun clear() = prefs.edit().clear().apply()
}
