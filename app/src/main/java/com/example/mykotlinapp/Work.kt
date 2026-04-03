package com.example.mykotlinapp
import ErrorModal
import ManualPanel
import PanelHome
import Scan
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue  // it is needed for remember- important!!
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

@Composable
fun Work() {

    var isManual by remember { mutableStateOf(false) }
    var firstScanResult by remember { mutableStateOf<Result?>(null) }
    var lastScanResult by remember { mutableStateOf<Result?>(value = null) }
    var notAssignedPositions by remember { mutableStateOf<List<Int>>(listOf()) }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<InfoMessage?>(null) }
    var scanText by remember { mutableStateOf("") }
    var selectedMaterials by remember { mutableStateOf<String?>(value=null) }


    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isHome = firstScanResult == null && !isManual

    val  goHome = {
        firstScanResult =null
        isManual =false
        errorMessage=""

    }


    suspend fun actionAssignIdentToOrder1 (
         identAssignBody: ScanBody.IdentAssignBody): Result.IdentResult?
     {

        val responseScanData : Result?= actionSendScan(
            identAssignBody,
            setErrorMessage ={ data: String -> errorMessage = data },
            context = context
        )

        if(responseScanData != null) {
            notAssignedPositions = emptyList()

            val identResult: Result.IdentResult? =
                getSerialNumberResult(responseScanData)

            if (identResult != null) {
                infoMessage = InfoMessage(header = "KTR Ident assigned", message = identResult.serialNumberDB.sn)
                lastScanResult = null
                errorMessage =""

                if (firstScanResult is Result.OrderResult) {
                    // if we Start Scan from Order - renew it
                    firstScanResult = identResult.orderResult.copy()
                    val isFullOrder = isOrderResultFull(firstScanResult as Result.OrderResult)
                    if (isFullOrder) {
                       // goHome()
                    }

                } else if (firstScanResult is Result.NewIdentResult){
                    firstScanResult = identResult
                   // goHome()
                    //!!!!
                }
                return identResult;
            }
        }
         return null;
    }

    suspend fun actionApplySelectedPosition1(
        position: Int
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

        if(identAssignBody != null) {
            actionAssignIdentToOrder1(
                identAssignBody = identAssignBody
            )
        }
    }

    suspend fun actionScanLastDataWork1(
        newIdentResult: Result.NewIdentResult,
        orderResult: Result.OrderResult,
      ){
        val notAssignedPositionsOrder: MutableList<Int> = getNotAssignedPositions(orderResult)
        val notAssignedPositionsCount = notAssignedPositionsOrder.count()

        if(notAssignedPositionsCount == 0) {
            errorMessage = "Order is full"
            return
        }

        if(!orderResult.orderDB.isProduction && notAssignedPositionsCount > 1) {
            notAssignedPositions = notAssignedPositionsOrder
            return
        }

        actionAssignIdentToOrder1(
            identAssignBody = ScanBody.IdentAssignBody(
                newIdentNumber = newIdentResult.newIdentNumber,
                identScanData = newIdentResult.identScanData,
                currentOrderNumber = orderResult.orderDB.order,
                position = notAssignedPositionsOrder[0],
            ),
        )
   }

    suspend fun actionScanLastDataWorkForIdent1(
        firstNewIdentResult: Result.NewIdentResult,
        trimData: String
      ){
       if (!trimData.startsWith("order")) {
            errorMessage ="Scanned object is not order"
            return
        }

        Log.d("----------------scanLDW", "start")

        val responseScanData: Result? = actionSendScan(
            scanBody = ScanBody.ScanOrderBody(data = trimData),
            setErrorMessage = {data: String -> errorMessage = data},
            context = context
        )

        Log.d("----------------scanLDW", responseScanData.toString())

        val lastOrderResult = getOrderResult(responseScanData)

        if(lastOrderResult != null) {
            lastScanResult = lastOrderResult;

            actionScanLastDataWork1(
                newIdentResult = firstNewIdentResult,
                orderResult = lastOrderResult
            )
        }
   }
    suspend fun actionScanLastDataWorkForOrder1(
        firstOrderResult: Result.OrderResult,
        trimData: String
    ){
       if (isOrderResultFull(firstOrderResult)) {
            errorMessage ="This order is full"
            return
       }

        if (!trimData.startsWith("ident")) {
            errorMessage ="Scanned object is not ident";
            return
        }

        val scanIdentBody = ScanBody.ScanIdentBody(
            data = trimData,
            currentOrderNumber = firstOrderResult.orderDB.order,
        )

        val responseScanData: Result? = actionSendScan(
            scanBody=scanIdentBody,
            setErrorMessage = {data: String -> errorMessage = data},
            context = context
        )

        if (responseScanData != null) {
            val lastNewIdentResult: Result.NewIdentResult? =
                getNewIdentResult(responseScanData)

            if (lastNewIdentResult != null) {
                lastScanResult = lastNewIdentResult;

                actionScanLastDataWork1(
                    newIdentResult= lastNewIdentResult,
                    orderResult= firstOrderResult
                )
           }
        }
    }

    LaunchedEffect(scanText) {
        val trinmScanText = scanText.trim()
        scanText = ""
        if(trinmScanText.isNotEmpty()) {
            scope.launch {
                if (isHome) {
                      val responseScanData: Result? = actionSendScan(
                        scanBody = ScanBody.ScanHomeBody(data = trinmScanText),
                        setErrorMessage = { data: String -> errorMessage = data },
                        context
                    )

                    if (responseScanData != null) {
                        firstScanResult = responseScanData
                    }
                } else if (firstScanResult != null) {
                        if (firstScanResult is Result.NewIdentResult) {
                            actionScanLastDataWorkForIdent1(
                                firstNewIdentResult = firstScanResult as Result.NewIdentResult,
                                trimData = trinmScanText
                            )
                        }

                        if (firstScanResult is Result.OrderResult) {
                            actionScanLastDataWorkForOrder1(
                                firstOrderResult = firstScanResult as Result.OrderResult,
                                trimData = trinmScanText
                            )
                        }

                        if (firstScanResult is Result.IdentResult && selectedMaterials != null) {
                            if (!trinmScanText.startsWith("ident")) {
                                errorMessage ="Scanned object is not ident";
                            } else {
                                val responseScanData: Result? = actionSendScan(
                                    scanBody = ScanBody.ScanInstallBody(
                                        data = trinmScanText,
                                        parentSN = (firstScanResult as Result.IdentResult).serialNumberDB.sn,
                                        materials = selectedMaterials!!
                                    ),
                                    setErrorMessage = { data: String -> errorMessage = data },
                                    context
                                )

                                if (responseScanData != null) {
                                    firstScanResult = responseScanData
                                }
                            }
                        }
                }
            }
        }
    }

    val handleSelectPosition: (Int)-> Unit = { position ->
        scope.launch {
            actionApplySelectedPosition1(
                position = position)
         }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.LightGray)
            .padding(top = 20.dp)
        ) {

        if (isHome) {
            Header(name = "", isArrow = false, onPress = {})
            PanelHome(modifier = Modifier.weight(1f),
                onSetManual = {isManual = true}
            )
        }

        when (firstScanResult) {
            is Result.IdentResult -> OldIdentWork(
                modifier = Modifier.weight(1f),
                identResult = firstScanResult as Result.IdentResult,
                setErrorMessage = { data -> errorMessage = data },
                setInfoMessage={data: InfoMessage? -> infoMessage =data},
                goHome = goHome,
                context = context,
                selectedMaterials=selectedMaterials,
                setSelectedMaterials=({data: String? -> selectedMaterials = data})
            )

            is Result.OrderResult -> OrderWork(
                modifier = Modifier.weight(1f),
                orderResult = firstScanResult as Result.OrderResult,
                goHome = goHome
            )

            is Result.NewIdentResult -> NewIdentWork(
                modifier = Modifier.weight(1f),
                newIdentResult = firstScanResult!! as Result.NewIdentResult,
                goHome = goHome
            )
            else -> {}
        }

        if (isManual ){
            Header(name = "Manual", isArrow = true, onPress = goHome)
            ManualPanel(modifier = Modifier.weight(1f))
        }

        Scan(
            onScanFinished = { data -> scanText = data},
            onScanCancelled={scanText = ""}
        )

        if(errorMessage.isNotEmpty()){
            ErrorModal(
                message=errorMessage,
                onClose={errorMessage =""}
            )
        }

        infoMessage?.let {
            InfoModal(
                info= it.message,
                header= it.header,
                onClose={infoMessage = null}
            )
        }

         if (notAssignedPositions.count() > 0) {
            SelectItemModal(
                positions = notAssignedPositions,
                onClose = goHome,
                handleSelectPosition=handleSelectPosition
            )
        }

    }

}
