package com.neurostyle.app.prefs

import android.content.Context
import com.neurostyle.app.model.NeuroProvider

const val PREFS_NAME = "neuro_prefs"
const val KEY_API = "api_key"
const val KEY_PROVIDER = "provider"
const val KEY_CUSTOM_STYLE = "custom_style"

class Prefs(context: Context) {
    private val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveKey(key: String) = p.edit().putString(KEY_API, key.trim()).apply()
    fun getKey(): String? = p.getString(KEY_API, null)

    fun saveProvider(provider: NeuroProvider) = p.edit().putString(KEY_PROVIDER, provider.name).apply()
    fun getProvider(): NeuroProvider? =
        p.getString(KEY_PROVIDER, null)?.let { NeuroProvider.valueOf(it) }

    fun saveCustomStyle(json: String) = p.edit().putString(KEY_CUSTOM_STYLE, json).apply()
    fun getCustomStyle(): String? = p.getString(KEY_CUSTOM_STYLE, null)

    fun clearAll() = p.edit().clear().apply()
}
