package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getNewIdentResult
import com.example.mykotlinapp.getOrderResult

suspend fun actionApplySelectedPosition(
    position: Int,
    setErrorMessage: (String) -> Unit,
    clearNotAssignedPositions: () -> Unit,
    setIdentAssignedNumber: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    firstScanResult: Result,
    lastScanResult: Result?,
    context: Context
) {
    val firstNewIdentResult: Result.NewIdentResult? =
        getNewIdentResult(firstScanResult)
    val firstOrderResult: Result.OrderResult? = getOrderResult(firstScanResult)

    val lastNewIdentResult = getNewIdentResult(lastScanResult)
    val lastOrderResult = getOrderResult(lastScanResult)

    var identScanData = ""
    var orderNumber = ""

    if (firstNewIdentResult != null && lastOrderResult != null) {
        identScanData = firstNewIdentResult.identScanData
        orderNumber = lastOrderResult.resultOrder.number
    }

    if (firstOrderResult != null && lastNewIdentResult != null) {
        identScanData = lastNewIdentResult.identScanData
        orderNumber = firstOrderResult.resultOrder.number
    }

    if (identScanData.isEmpty() || orderNumber.isEmpty()) {
        return
    }

    val scaBody = ScanBody(
        data = identScanData,
        currentOrderNumber = orderNumber,
        position = position
    )

    actionAssignIdentToOrder(
        setErrorMessage = setErrorMessage,
        clearNotAssignedPositions,
        setIdentAssignedNumber,
        setFirstScanResult,
        firstOrderResult != null,
        scaBody,
        context = context
    )
}
