package com.example.mykotlinapp.actions

import com.example.mykotlinapp.ApiClient.api
import android.content.Context
import android.util.Log
import com.example.mykotlinapp.IDENT
import com.example.mykotlinapp.ORDER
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

    if(scanBody is ScanBody.ScanOrderBody ){
         if (!scanBody.data.trim().startsWith(ORDER)) {
            setErrorMessage("Scanned object is not order");
            return null;
        }
    }

    if(scanBody is ScanBody.ScanIdentBody ){
        if (!scanBody.data.trim().startsWith(IDENT)) {
            setErrorMessage("Scanned object is not ident");
            return null;
        }
    }

    if(scanBody is ScanBody.ScanHomeBody ){
        if (!scanBody.data.trim().startsWith(IDENT) && !scanBody.data.trim().startsWith(ORDER)) {
            setErrorMessage("Incorrect scan data ${scanBody.data.trim()}");
            return null;
        }
    }

    if(scanBody is ScanBody.ScanInstallBodyN ){
        if (!scanBody.data.trim().startsWith(IDENT)) {
            setErrorMessage("Scanned object is not ident");
            return null;
        }
    }

    //prefs.edit { putString("token", "incorrect token") }
    try {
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
                    is ScanBody.IdentAssignBodyN-> api.scanAssign(
                        body = scanBody,
                        token = "Bearer $token"
                    )
                    is ScanBody.ScanInstallBodyN -> api.scanInstall(
                        body = scanBody,
                        token = "Bearer $token"
                    )

                    is ScanBody.BatchBody -> api.batch(
                        body = scanBody,
                        token = "Bearer $token"
                    )
                    is ScanBody.SNBody -> api.addSN(
                        body = scanBody,
                        token = "Bearer $token"
                    )
                    is ScanBody.TestBody -> api.test(
                        body = scanBody,
                        token = "Bearer $token"
                    )

                }

                if(resultResponse.isSuccessful) {
                    Log.d("----------------scan =body", scanBody.toString() ?: "no scan")
                    val response = resultResponse.body()
                    Log.d("----------------scan res", response?.toString() ?: "no scan")

                    val result = convertScanResultToResult(response, setErrorMessage)
                    Log.d("----------------scan res1",result.toString() ?: "no scan")
                    if(result ==  null) {
                       setErrorMessage("Can not apply scan data")
                    }
                    return result;
                } else {
                    val status = resultResponse.code()
                    val errorBody = resultResponse.errorBody()?.string() ?: "Unknown error"
                    Log.d("----------------scan err", "status $status")

                    if (status == 401 || status == 403) {
                        actionLogin(context)
                    } else {
                        val data: String? = when (scanBody) {
                            is ScanBody.IdentAssignBodyN -> null
                            is ScanBody.ScanOrderBody -> scanBody.data
                            is ScanBody.ScanIdentBody -> scanBody.data
                            is ScanBody.ScanHomeBody -> scanBody.data
                            is ScanBody.ScanInstallBodyN -> scanBody.data
                            is ScanBody.BatchBody -> null
                            is ScanBody.SNBody -> null
                            is ScanBody.TestBody -> null
                        }

                        if (data != null) {
                            saveScanToLocal(data, prefs)
                        }

                        setErrorMessage(errorBody)
                        return null

                    }
                }

        }
    } catch (it: Exception) {
        Log.d("----------------scan catch", it.toString())
        setErrorMessage("Can not apply scan data " + it.toString())
        return null
    }
    setErrorMessage("Can not apply scan data")
    return null
}
