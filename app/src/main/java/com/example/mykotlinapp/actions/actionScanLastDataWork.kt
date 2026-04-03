package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.DEFAULT_POSITION
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getNotAssignedPositions


suspend fun actionScanLastDataWork(
    newIdentResult: Result.NewIdentResult,
    orderResult: Result.OrderResult,
    setErrorMessage: (String) -> Unit,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    onIdentAssignedToOrder: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    isFirstOrderResult: Boolean,
    context: Context
){
    val notAssignedPositions: MutableList<Int> = getNotAssignedPositions(orderResult)
    val notAssignedPositionsCount = notAssignedPositions.count()

    when(notAssignedPositionsCount){
        0 -> setErrorMessage("Order is full")
        1-> actionAssignIdentToOrder(
            setErrorMessage = setErrorMessage,
            clearNotAssignedPositions = { setNotAssignedPositions(mutableListOf()) },
            onIdentAssignedToOrder = onIdentAssignedToOrder,
            identAssignBody = ScanBody.IdentAssignBody(
                newIdentNumber = newIdentResult.newIdentNumber,
                identScanData = newIdentResult.identScanData,
                 currentOrderNumber = orderResult.orderDB.order,
                 position = DEFAULT_POSITION,
             ),
            context = context,
            setFirstScanResult = setFirstScanResult,
            isFirstOrderResult = isFirstOrderResult
        )
        else  -> setNotAssignedPositions(notAssignedPositions)
    }

}

