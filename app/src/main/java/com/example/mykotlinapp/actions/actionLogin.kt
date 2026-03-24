package com.example.mykotlinapp.actions

import com.example.mykotlinapp.ApiClient.api
import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.example.mykotlinapp.Credentials

suspend fun actionLogin(context: Context): String? {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    try {
        val response = api.login(
            body = Credentials(email = "test@example.com", password = "123456")
        )

        prefs.edit { putString("token", response?.token) }
        val token = prefs.getString("token", null)
        Log.d("----------------login token", token ?: "no res")
        return response?.token ?: ""
    } catch (e: Exception) {
        Log.d("----------------login", e.message ?: "exception")
        return null
    }
}
