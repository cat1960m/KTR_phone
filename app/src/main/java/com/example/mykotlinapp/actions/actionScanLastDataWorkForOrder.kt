package com.example.mykotlinapp.actions

import android.content.Context
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.getNewIdentResult
import com.example.mykotlinapp.isOrderResultFull


suspend fun actionScanLastDataWorkForOrder(
    scanLastData: String,
    firstOrderResult: Result.OrderResult,
    setErrorMessage: (String) -> Unit,
    setLastScanResult: (Result?) -> Unit,
    setNotAssignedPositions: (MutableList<Int>) -> Unit,
    onIdentAssignedToOrder: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    context: Context
){

    if (isOrderResultFull(firstOrderResult)) {
        setErrorMessage("This order is full")
        return
    }

    val trimData = scanLastData.trim()

    if (!trimData.startsWith("ident")) {
        setErrorMessage("Scanned object is not ident")
        return
    }

    val scanBody = ScanBody.ScanIdentBody(
        data = scanLastData,
        currentOrderNumber = firstOrderResult.orderDB.order,
     )

    val responseScanData: Result? = actionSendScan(
        scanBody,
        setErrorMessage = setErrorMessage,
        context = context
    )

    if (responseScanData != null) {
        val lastNewIdentResult: Result.NewIdentResult? =
            getNewIdentResult(responseScanData)

        if (lastNewIdentResult != null) {
            setLastScanResult(lastNewIdentResult)

            actionScanLastDataWork(
                newIdentResult= lastNewIdentResult,
                orderResult= firstOrderResult,
                setErrorMessage=setErrorMessage,
                setNotAssignedPositions=setNotAssignedPositions,
                onIdentAssignedToOrder=onIdentAssignedToOrder,
                setFirstScanResult=setFirstScanResult,
                isFirstOrderResult = true,
                context=context
            )

          /*  val notAssignedPositions: MutableList<Int> = getNotAssignedPositions(firstOrderResult)
            val notAssignedPositionsCount = notAssignedPositions.count()

            when(notAssignedPositionsCount){
                0 -> setErrorMessage("Order is full")
                1 ->   actionAssignIdentToOrder(
                        setErrorMessage = setErrorMessage,
                        clearNotAssignedPositions = { setNotAssignedPositions(mutableListOf()) },
                        setIdentAssignedNumber = setIdentAssignedNumber,
                        setFirstScanResult = setFirstScanResult,
                        identAssignBody = ScanBody.IdentAssignBody(
                            newIdentNumber = lastNewIdentResult.newIdentNumber,
                            identScanData = lastNewIdentResult.identScanData,
                            currentOrderNumber = firstOrderResult.orderDB.order,
                            position = DEFAULT_POSITION,
                        ),
                        context = context,
                    )
                else ->  setNotAssignedPositions(notAssignedPositions)
            }

           */

        }
    /*    else {
             val serialNumberResult: Result.IdentResult? =
                getSerialNumberResult(responseScanData)

            if (serialNumberResult != null) {
                setErrorMessage("This ident number  in other order")
            } else {
                setErrorMessage("Incorrect ident number or order was scanned")
            }
        }*/
    }
}

