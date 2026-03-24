package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getOrderResult
import com.example.mykotlinapp.getSerialNumberResult


suspend fun actionAssignIdentToOrder (
    setErrorMessage: (String) ->Unit,
    clearNotAssignedPositions: () -> Unit,
    setIdentAssignedNumber: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    firstScanResult: Result,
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

        val serialNumberResult: Result.IdentResult? =
            getSerialNumberResult(responseScanData)

        if (serialNumberResult != null) {
            setIdentAssignedNumber(serialNumberResult.resultSerialNumber.sn)
            val firstOrderResult = getOrderResult(firstScanResult)

            if (firstOrderResult != null) {
                // if we Start Scan from Order - renew it
                val orderResultNew  = Result.OrderResult(
                    resultOrder = serialNumberResult.resultOrder,
                    assignedSerialNumberPositions = serialNumberResult.assignedSerialNumberPositions ,
                    isIdentAddedToOrder = serialNumberResult.isIdentAddedToOrder
                )

                setFirstScanResult(orderResultNew)
            }
        }
    }
}