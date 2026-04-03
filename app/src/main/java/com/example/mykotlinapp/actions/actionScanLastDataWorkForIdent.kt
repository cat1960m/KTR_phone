package com.example.mykotlinapp.actions

import android.content.Context
import android.util.Log
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getOrderResult


suspend fun actionScanLastDataWorkForIdent(
    scanLastData: String,
    firstNewIdentResult: Result.NewIdentResult,
    setErrorMessage: (String) -> Unit,
    setLastScanResult: (Result?) -> Unit,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    onIdentAssignedToOrder: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    context: Context
){
    val trimData = scanLastData.trim()

    if (!trimData.startsWith("order")) {
        setErrorMessage("Scanned object is not order")
        return
    }

    Log.d("----------------scanLDW", "start")

    val responseScanData: Result? = actionSendScan(
        scanBody = ScanBody.ScanOrderBody(data = scanLastData),
        setErrorMessage = setErrorMessage,
        context = context
    )

    Log.d("----------------scanLDW", responseScanData.toString())


    val lastOrderResult = getOrderResult(responseScanData)

    if(lastOrderResult == null) {
        return
    }


    setLastScanResult(lastOrderResult)
    actionScanLastDataWork(
        newIdentResult= firstNewIdentResult,
        orderResult= lastOrderResult,
        setErrorMessage=setErrorMessage,
        setNotAssignedPositions=setNotAssignedPositions,
        onIdentAssignedToOrder=onIdentAssignedToOrder,
        setFirstScanResult= setFirstScanResult,
        isFirstOrderResult = false,
        context=context
    )




}

