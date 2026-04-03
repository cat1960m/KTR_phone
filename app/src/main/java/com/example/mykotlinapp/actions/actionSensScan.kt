package com.example.mykotlinapp.actions

import com.example.mykotlinapp.ApiClient.api
import android.content.Context
import android.util.Log
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanResult
import com.example.mykotlinapp.convertScanResultToResult
import com.example.mykotlinapp.saveScanToLocal
import retrofit2.Response

suspend fun actionSendScan(
    scanBody: ScanBody,
    setErrorMessage: (String) -> Unit,
    context: Context,
 ): Result? {
    Log.d("----------------scan no token", "start tok")
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    //prefs.edit { putString("token", "incorrect token") }

    for(i in 1..2) {
        var token = prefs.getString("token", null)
        if (token == null) {
            token = actionLogin(context)
        }
        Log.d("----------------scan token", token ?: "no toke")

        val resultResponse:  Response<ScanResult?> = when(scanBody) {
            is ScanBody.ScanOrderBody -> api.scanOrder(
                body = scanBody,
                token = "Bearer $token"
            )
            is ScanBody.ScanIdentBody -> api.scanIdent(
                body = scanBody,
                token = "Bearer $token"
            )
            is ScanBody.ScanHomeBody-> api.scanHome(
                body = scanBody,
                token = "Bearer $token"
            )
            is ScanBody.IdentAssignBody-> api.scanAssign(
                body = scanBody,
                token = "Bearer $token"
            )
            is ScanBody.ScanInstallBody -> api.scanInstall(
                body = scanBody,
                token = "Bearer $token"
            )
        }

        if(resultResponse.isSuccessful) {
            val response = resultResponse.body()
            Log.d("----------------scan res", response?.toString() ?: "no scan")

            return convertScanResultToResult(response, setErrorMessage)
        } else {
            val status = resultResponse.code()
            Log.d("----------------scan err", "status $status")

            if (status == 401 || status == 403) {
                actionLogin(context)
            } else {
                val data: String? = when(scanBody) {
                     is ScanBody.IdentAssignBody -> null
                     is ScanBody.ScanOrderBody -> scanBody.data
                     is ScanBody.ScanIdentBody -> scanBody.data
                     is ScanBody.ScanHomeBody -> scanBody.data
                     is ScanBody.ScanInstallBody -> scanBody.data
                }

                if (data != null) {
                    saveScanToLocal(data, prefs)
                    setErrorMessage("Can not apply scan data")
                    return null
                }
            }
        }
    }
    setErrorMessage("Can not apply scan data")
    return null
}
