package com.renjian.liuyingpu.network

import android.content.Context

class AuthTokenStore(context: Context) {
    private val preferences = context.getSharedPreferences("rjlp_auth", Context.MODE_PRIVATE)

    fun accessToken(): String {
        return preferences.getString(KEY_ACCESS_TOKEN, "").orEmpty()
    }

    fun refreshToken(): String {
        return preferences.getString(KEY_REFRESH_TOKEN, "").orEmpty()
    }

    fun save(accessToken: String, refreshToken: String) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}
