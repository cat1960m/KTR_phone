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
    onIdentAssignedToOrder: (String) -> Unit,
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

    val identAssignBody: ScanBody.IdentAssignBody? = when {
        firstNewIdentResult != null && lastOrderResult != null -> ScanBody.IdentAssignBody(
            identScanData = firstNewIdentResult.identScanData,
            newIdentNumber = firstNewIdentResult.newIdentNumber,
            currentOrderNumber = lastOrderResult.orderDB.order,
            position = position
        )
        firstOrderResult != null && lastNewIdentResult != null -> ScanBody.IdentAssignBody(
            identScanData = lastNewIdentResult.identScanData,
            newIdentNumber = lastNewIdentResult.newIdentNumber,
            currentOrderNumber = firstOrderResult.orderDB.order,
            position = position
        )
        else -> null
    }

    if(identAssignBody === null) {
        return;
    }

    actionAssignIdentToOrder(
        setErrorMessage = setErrorMessage,
        clearNotAssignedPositions,
        onIdentAssignedToOrder,
        setFirstScanResult=setFirstScanResult,
        isFirstOrderResult = firstOrderResult != null,
        identAssignBody= identAssignBody,
        context = context
    )
}
