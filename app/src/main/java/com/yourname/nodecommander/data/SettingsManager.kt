package com.yourname.nodecommander.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SettingsManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "encrypted_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var vpsUrl: String
        get() = sharedPreferences.getString(KEY_VPS_URL, "") ?: ""
        set(value) = sharedPreferences.edit().putString(KEY_VPS_URL, value).apply()

    var piUrl: String
        get() = sharedPreferences.getString(KEY_PI_URL, "") ?: ""
        set(value) = sharedPreferences.edit().putString(KEY_PI_URL, value).apply()

    var apiKey: String
        get() = sharedPreferences.getString(KEY_API_KEY, "") ?: ""
        set(value) = sharedPreferences.edit().putString(KEY_API_KEY, value).apply()

    companion object {
        private const val KEY_VPS_URL = "vps_url"
        private const val KEY_PI_URL = "pi_url"
        private const val KEY_API_KEY = "api_key"
    }
}

