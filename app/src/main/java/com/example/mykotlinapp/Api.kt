package com.example.mykotlinapp

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("scan/order")
    suspend fun scanOrder(
       @Body body: ScanBody.ScanOrderBody,
       @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("scan/ident")
    suspend fun scanIdent(
        @Body body: ScanBody.ScanIdentBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("scan/home")
    suspend fun scanHome(
        @Body body: ScanBody.ScanHomeBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("scan/assign")
    suspend fun scanAssign(
        @Body body: ScanBody.IdentAssignBodyN,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("scan/install")
    suspend fun scanInstall(
        @Body body: ScanBody.ScanInstallBodyN,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>
    @DELETE("sn/assign/{serialNumber}")
    suspend fun deleteAssignment(
        @Path("serialNumber") serialNumber: String,
        @Header("Authorization") token: String?
    ): Response<Unit>

    @DELETE("sn/install/{serialNumber}")
    suspend fun deleteInstall(
        @Path("serialNumber") serialNumber: String,
        @Header("Authorization") token: String?
    ): Response<Unit>
    @POST("sn/batch")
    suspend fun batch(
        @Body body: ScanBody.BatchBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("sn/addSN")
    suspend fun addSN(
        @Body body: ScanBody.SNBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>

    @POST("sn/test")
    suspend fun test(
        @Body body: ScanBody.TestBody,
        @Header("Authorization") token: String?
    ): Response<ScanResult?>


    @POST("login")
    suspend fun login(
        @Body body: Credentials
    ): Token?
}
