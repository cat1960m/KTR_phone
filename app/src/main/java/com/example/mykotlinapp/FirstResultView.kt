package com.example.mykotlinapp
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

@Composable
fun FirstResultView(
    firstScanResult: Result,
    setFirstScanResult: (Result?) -> Unit,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    state: OldIdentMode,
    lastOrderResult: Result.OrderResultN?,
    setLastOrderResult: (Result.OrderResultN?) -> Unit,
    setState: (OldIdentMode) -> Unit,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit, context: Context,

) {
    val scope = rememberCoroutineScope()

    fun assignIdentToOrder(position: Int){
        if ( lastOrderResult == null) {
            setErrorMessage(INCORRECT_DATA)
            return
        }

        val orderResult = lastOrderResult!!.copy()
        orderResult.selectedPosition = position

        setLastOrderResult(null);

        if(isOrderResultFull(orderResult)) {
            setErrorMessage(ORDER_FULL)
            return
        }

        if ( !(firstScanResult is Result.NewIdentResult) ){
            setErrorMessage(INCORRECT_DATA)
            return
        }

        val   newIdentResult = firstScanResult as Result.NewIdentResult

        scope.launch {
            val responseScanData: Result? = actionSendScan(
                ScanBody.IdentAssignBodyN(
                    newIdentNumber = newIdentResult.newIdentNumber,
                    identScanData = newIdentResult.identScanData,
                    currentOrderNumber = orderResult.orderData.orderNumber,
                    selectedPosition = orderResult.selectedPosition!!
                ),
                setErrorMessage = { data: String -> setErrorMessage(data) },
                context = context,
            )

            if (responseScanData != null) {
                if(responseScanData is Result.IdentResultN) {
                    setFirstScanResult(responseScanData.orderResult)
                    setInfoMessage(InfoMessage(
                        header = KTR_ASSIGNED,
                        message = responseScanData.serialNumber.sn
                    ))
                }else{
                    setErrorMessage (INCORRECT_DATA)
                }
            }
        }
    }

    Column{
        when (firstScanResult) {
            is Result.IdentResultN -> IdentResultWork(
                modifier = Modifier.weight(1f),
                identResult = firstScanResult as Result.IdentResultN,
                setErrorMessage = setErrorMessage,
                setInfoMessage =setInfoMessage,
                goHome = goHome,
                context = context,
                selectedMaterialNumber = selectedMaterialNumber,
                setSelectedMaterialNumber = setSelectedMaterialNumber,
                setFirstScanResult = setFirstScanResult,
                setState=setState,
                state=state
            )

            is Result.OrderResultN -> OrderWork(
                modifier = Modifier.weight(1f),
                firstOrderResult = firstScanResult as Result.OrderResultN,
              )

            is Result.NewIdentResult -> NewIdentWork(
                modifier = Modifier.weight(1f),
                newIdentResult = firstScanResult!! as Result.NewIdentResult,
                goHome = goHome
            )

            else -> {}
        }

        if (firstScanResult is Result.OrderResultN && (firstScanResult as Result.OrderResultN).selectedPosition == null) {
            SelectItemModal(
                orderResult = firstScanResult as Result.OrderResultN,
                onSelectPosition = { position ->
                    val newFirstOrderResult = (firstScanResult as Result.OrderResultN).copy()
                    newFirstOrderResult.selectedPosition = position
                    setFirstScanResult(newFirstOrderResult)
                }
            )
        }

        if (lastOrderResult != null) {
            SelectItemModal(
                orderResult = lastOrderResult,
                onSelectPosition = { position -> assignIdentToOrder(position) }
            )
        }

    }
}