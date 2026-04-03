package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getSerialNumberResult


suspend fun actionAssignIdentToOrder (
    setErrorMessage: (String) ->Unit,
    clearNotAssignedPositions: () -> Unit,
    onIdentAssignedToOrder: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    isFirstOrderResult: Boolean,
    identAssignBody: ScanBody.IdentAssignBody,
    context: Context): Result.IdentResult?
{
    val responseScanData : Result?= actionSendScan(
        identAssignBody,
        setErrorMessage = setErrorMessage,
        context = context
    )

    if(responseScanData != null) {
        clearNotAssignedPositions()

        val identResult: Result.IdentResult? =
            getSerialNumberResult(responseScanData)

        if (identResult != null) {
            onIdentAssignedToOrder(identResult.serialNumberDB.sn)

            if (isFirstOrderResult) {
                // if we Start Scan from Order - renew it
                setFirstScanResult(identResult.orderResult.copy())
            } else {
                setFirstScanResult(identResult);
                //!!!!
            }
            return identResult;
        }
     }

     //setErrorMessage("Can not assign ident to order")
     return null;
}