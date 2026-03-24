package com.example.mykotlinapp.actions

import com.example.mykotlinapp.ApiClient.api
import android.content.Context
import android.util.Log
import org.json.JSONArray
import androidx.core.content.edit
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.ScanResult
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.convertScanResultToResult
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.HttpException

suspend fun actionSendScan(
    scanBody: ScanBody,
    setErrorMessage: (String) -> Unit,
    context: Context
): Result? {
    Log.d("----------------scan no token", "start tok")
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    suspend fun saveScanToLocal(data: String) {
        val saved = prefs.getString("scans", "[]")
        val items = try {
            JSONArray(saved)
        } catch (e: Exception) {
            JSONArray()
        }

        items.put(data)
        prefs.edit { putString("scans", items.toString()) }
    }

    prefs.edit { putString("token", "incorrect token") }

    for(i in 1..2) {
        val token = prefs.getString("token", null)
        Log.d("----------------scan token", token ?: "no toke")

        val resultResponse = api.scan(
            body = scanBody,
            token = "Bearer $token"
        )

        if(resultResponse.isSuccessful) {
            val response = resultResponse.body();
            Log.d("----------------scan res", response?.toString() ?: "no scan")

            return convertScanResultToResult(response, setErrorMessage);
        } else {
            val status = resultResponse.code()
            Log.d("----------------scan err", "status $status")

            if (status == 401 || status == 403) {
                actionLogin(context)
            } else {
                saveScanToLocal(scanBody.data)
                setErrorMessage("Can not apply scan data")
                return null;
            }
        }
    }
    setErrorMessage("Can not apply scan data")
    return null;
}
