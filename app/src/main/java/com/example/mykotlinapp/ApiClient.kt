package com.example.mykotlinapp

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    /**
     * Use "10.0.2.2" to access the host machine's localhost from the Android emulator.
     * "localhost" or "127.0.0.1" inside the emulator refers to the emulator itself.
     */


    //private const val BASE_URL = "http://10.0.2.2:3000/"

    private const val BASE_URL = "https://unquote-stroller-pyromania.ngrok-free.dev/"


    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ApiService = retrofit.create(ApiService::class.java)
}
