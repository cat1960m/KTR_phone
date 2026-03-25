package com.example.mykotlinapp.actions

import android.content.Context
import android.util.Log
import com.example.mykotlinapp.DEFAULT_POSITION
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getNotAssignedPositions
import com.example.mykotlinapp.getOrderResult
import com.example.mykotlinapp.isOrderResultFull


suspend fun actionScanLastDataWorkForIdent(
    scanLastData: String,
    firstNewIdentResult: Result.NewIdentResult,
    setErrorMessage: (String) -> Unit,
    setLastScanResult: (Result?) -> Unit,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    setIdentAssignedNumber: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    context: Context
){
    //const ob: Record<string, string> = JSON.parse(scanLastData);
    val trimData = scanLastData.trim()

    if (!trimData.startsWith("order")) {
        setErrorMessage("Scanned object is not order")
        return
    }

    val scaBody = ScanBody(
        data = scanLastData,
        currentOrderNumber = null,
        position = DEFAULT_POSITION,
    )

    Log.d("----------------scanLDW", "start")

    val responseScanData: Result? = actionSendScan(
        scaBody,
        setErrorMessage = setErrorMessage,
        context = context
    )

    Log.d("----------------scanLDW", responseScanData.toString())

    val newOrderResult = getOrderResult(responseScanData)

    if (newOrderResult == null) {
        setErrorMessage("Incorrect order received")
        return
    }

    if (isOrderResultFull(newOrderResult)) {
        setErrorMessage("Order result is full. can not assign ident")
        return
    }

    setLastScanResult(newOrderResult)

    val notAssignedPositions: MutableList<Int> = getNotAssignedPositions(newOrderResult)
    val notAssignedPositionsCount = notAssignedPositions.count()

    when(notAssignedPositionsCount){
        0 -> setErrorMessage("Order is full")
        1-> actionAssignIdentToOrder(
            setErrorMessage = setErrorMessage,
            clearNotAssignedPositions = { setNotAssignedPositions(mutableListOf()) },
            setIdentAssignedNumber = setIdentAssignedNumber,
            setFirstScanResult = setFirstScanResult,
            isFirstOrderResult = false,
            scaBody = ScanBody(
                data = firstNewIdentResult.identScanData,
                currentOrderNumber = newOrderResult.resultOrder.number,
                position = DEFAULT_POSITION,
            ),
            context = context,
        )
        else  -> setNotAssignedPositions(notAssignedPositions)
    }


}

