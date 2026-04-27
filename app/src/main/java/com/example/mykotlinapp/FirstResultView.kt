package com.example.mykotlinapp
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

@Composable
fun FirstResultView(
    firstScanResult: Result,
    setFirstScanResult: (Result?) -> Unit,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    stateIdent: IdentMode,
    lastOrderResult: Result.OrderResultN?,
    clearLastOrderResult: () -> Unit,
    setStateIdent: (IdentMode) -> Unit,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit, context: Context,
    setSelectedTestGroupId: (Int?) -> Unit,
    selectedTestGroupId: Int?,
    selectedTestId: Int?,
    setSelectedTestId : (Int?) -> Unit,
    isOrderOverview: Boolean,
    setIsOrderOverview: (Boolean) -> Unit,
    setIsIdentOverview: (Boolean) -> Unit,
    isIdentOverview: Boolean
) {
    val scope = rememberCoroutineScope()

    fun assignIdentToOrder(position: Int){
        if ( lastOrderResult == null) {
            setErrorMessage(INCORRECT_DATA)
            return
        }

        val orderResult = lastOrderResult!!.copy()
        orderResult.selectedPosition = position

        clearLastOrderResult();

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

    Column(modifier = Modifier.fillMaxWidth()
        .background(Color.Black)
    ){
        when (firstScanResult) {
            is Result.IdentResultN -> IdentResultWork(
                identResult = firstScanResult as Result.IdentResultN,
                setErrorMessage = setErrorMessage,
                setInfoMessage =setInfoMessage,
                goHome = goHome,
                context = context,
                selectedMaterialNumber = selectedMaterialNumber,
                setSelectedMaterialNumber = setSelectedMaterialNumber,
                setFirstScanResult = setFirstScanResult,
                setStateIdent=setStateIdent,
                stateIdent=stateIdent,
                setSelectedTestGroupId,
                selectedTestGroupId,
                selectedTestId,
                setSelectedTestId,
                setIsIdentOverview,
                isIdentOverview
            )

            is Result.OrderResultN -> OrderWork(
                firstOrderResult = firstScanResult as Result.OrderResultN,
                isOrderOverview= isOrderOverview,
                setIsOrderOverview=setIsOrderOverview,
                setErrorMessage = setErrorMessage,
                setFirstScanResult = setFirstScanResult,
                context = context
              )

            is Result.NewIdentResult -> NewIdentWork(
                newIdentResult = firstScanResult!! as Result.NewIdentResult,
                setFirstScanResult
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