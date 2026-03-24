package com.example.mykotlinapp.actions

import android.content.Context
import android.util.Log
import com.example.mykotlinapp.ApiClient.api
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.getSerialNumberResult

suspend fun actionDeleteSNAssignment(
    firstScanResult: Result?,
    context: Context,
    onDelete: () -> Unit,
    setErrorMessage: (String) -> Unit
) {
    val firstSerialNumberResult = getSerialNumberResult(firstScanResult)

    if (firstSerialNumberResult == null) {
        return
    }

    val id = firstSerialNumberResult.resultSerialNumber.id

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    if (token == null) {
        actionLogin(context)
    }

   for(i in 1..2){
        val response = api.deleteAssignment(id = id, token = "Bearer $token")
        Log.d("-----------delA", "deleted")

        if (response.isSuccessful) {
            onDelete()
            return;
        } else {
            val code = response.code();
            if(code == 401 || code == 403) {
                actionLogin(context)
            } else {
                setErrorMessage("Delete failed: ${code}")
                return;
            }
        }
   }
    setErrorMessage("Delete failed")
 1

}
