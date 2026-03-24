package com.example.mykotlinapp

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("scan")
    suspend fun scan(
        @Body body: ScanBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @DELETE("sn/{id}")
    suspend fun deleteAssignment(
        @Path("id") id: Int,
        @Header("Authorization") token: String?
    ): Response<Unit>

    @POST("login")
    suspend fun login(
        @Body body: Credentials
    ): Token?
}
