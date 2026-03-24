package com.example.mykotlinapp.actions

import android.content.Context
import android.util.Log
import com.example.mykotlinapp.DEFAULT_POSITION
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getNewIdentResult
import com.example.mykotlinapp.getOrderResult
import com.example.mykotlinapp.getSerialNumberResult
import com.example.mykotlinapp.isOrderResultFull


suspend fun actionScanLastDataWork(
    scanLastData: String,
    firstScanResult: Result,
    setErrorMessage: (String) -> Unit,
    setLastScanResult: (Result?) -> Unit,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    setIdentAssignedNumber: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    context: Context
){
    //const ob: Record<string, string> = JSON.parse(scanLastData);
    val trimData = scanLastData.trim()

    val firstNewIdentResult: Result.NewIdentResult? =
        getNewIdentResult(firstScanResult)

    val scaBody = ScanBody(
        data = scanLastData,
        currentOrderNumber = null,
        position = DEFAULT_POSITION,
    )

    if (firstNewIdentResult != null) {
        if (!trimData.startsWith("order")) {
            setErrorMessage("Scanned object is not order")
            return
        }

        Log.d("----------------scanLDW", "start")

        val responseScanData: Result? = actionSendScan(
            scaBody,
            setErrorMessage = setErrorMessage,
            context = context
        )

        Log.d("----------------scanLDW", responseScanData.toString())

        val orderResult = getOrderResult(responseScanData)

        if (orderResult == null) {
            setErrorMessage("Incorrect order received")
            return
        }

        if (isOrderResultFull(orderResult)) {
            setErrorMessage("Order result is full. can not assign ident")
        } else {
            setLastScanResult(orderResult)
            processLastScanData(
                orderResult,
                identScanData= firstNewIdentResult.identScanData,
                setNotAssignedPositions,
                setErrorMessage,
                setIdentAssignedNumber,
                setFirstScanResult,
                firstScanResult,
                context

            )
        }

        return
    }

    val firstOrderResult: Result.OrderResult?= getOrderResult(firstScanResult)

    if (firstOrderResult != null) {
        if (isOrderResultFull(firstOrderResult)) {
            setErrorMessage("This order is full")
            return
        }

        if (!trimData.startsWith("ident")) {
            setErrorMessage("Scanned object is not ident")
            return
        }

        val responseScanData: Result? = actionSendScan(
            scaBody,
            setErrorMessage = setErrorMessage,
            context = context
        )

        if (responseScanData != null) {
            val lastNewIdentResult: Result.NewIdentResult? =
                getNewIdentResult(responseScanData)

            if (lastNewIdentResult != null) {
                //try to assign not assigned Ident to order - correct situation
                setLastScanResult(lastNewIdentResult)
                processLastScanData(
                        orderResult= firstOrderResult,
                        identScanData= lastNewIdentResult.identScanData,
                        setNotAssignedPositions,
                        setErrorMessage,
                        setIdentAssignedNumber,
                        setFirstScanResult,
                        firstScanResult,
                        context
                )
                return
            }

            val serialNumberResult: Result.IdentResult? =
                getSerialNumberResult(responseScanData)

            if (serialNumberResult != null) {
                setErrorMessage("This ident number  in other order")
            } else {
                setErrorMessage("Incorrect ident number or order was scanned")
            }
        }
    }
}

suspend fun processLastScanData(
    orderResult: Result.OrderResult,
    identScanData: String,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    setErrorMessage: (String) -> Unit,
    setIdentAssignedNumber: (String) ->Unit,
    setFirstScanResult: (Result) -> Unit,
    firstScanResult: Result,
    context: Context
) {
    if (isOrderResultFull(orderResult)) {
        return
    }

    val notAssignedPositions: MutableList<Int> = getNotAssignedPositions(orderResult)

    if (notAssignedPositions.count() == 0) {
        setErrorMessage("Order is full")
        return
    }

    if (notAssignedPositions.count() == 1) {
        val scaBody = ScanBody(
            data = identScanData,
            currentOrderNumber = orderResult.resultOrder.number,
            position = DEFAULT_POSITION,
        )

        actionAssignIdentToOrder(
            setErrorMessage = setErrorMessage,
            clearNotAssignedPositions = { setNotAssignedPositions(mutableListOf()) },
            setIdentAssignedNumber = setIdentAssignedNumber,
            setFirstScanResult = setFirstScanResult,
            firstScanResult = firstScanResult,
            scaBody = scaBody,
            context = context,
        )
    } else {
        setNotAssignedPositions(notAssignedPositions)
    }
}

fun getNotAssignedPositions (orderResult: Result.OrderResult): MutableList<Int> {
    val lastItem = orderResult.resultOrder.countItems - 1
    val assignedSerialNumberPositions =
        orderResult.assignedSerialNumberPositions
    val notAssignedPositions: MutableList<Int> = mutableListOf()
    for ( i in 0..lastItem) {
        val num = (i + 1) * 10

        if (num !in assignedSerialNumberPositions) {
            notAssignedPositions.add(num)
        }
    }

    return notAssignedPositions
}
