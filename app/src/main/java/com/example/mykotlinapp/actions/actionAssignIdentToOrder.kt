package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getSerialNumberResult


suspend fun actionAssignIdentToOrder (
    setErrorMessage: (String) ->Unit,
    clearNotAssignedPositions: () -> Unit,
    setIdentAssignedNumber: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    isFirstOrderResult: Boolean,
    scaBody: ScanBody,
    context: Context)
{
    val responseScanData : Result?= actionSendScan(
        scaBody,
        setErrorMessage = setErrorMessage,
        context = context
    )

    if(responseScanData != null) {
        clearNotAssignedPositions()

        val identResult: Result.IdentResult? =
            getSerialNumberResult(responseScanData)

        if (identResult != null) {
            setIdentAssignedNumber(identResult.resultSerialNumber.sn)

            if (isFirstOrderResult) {
                // if we Start Scan from Order - renew it
                val orderResultNew = Result.OrderResult(
                    resultOrder = identResult.resultOrder.copy(),
                    assignedSerialNumberPositions = identResult.assignedSerialNumberPositions,
                    isIdentAddedToOrder = identResult.isIdentAddedToOrder
                )

                setFirstScanResult(orderResultNew)
            }
            return
        }
     }
     setErrorMessage("Can not assign ident to order")
}