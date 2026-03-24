package com.example.mykotlinapp

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mykotlinapp.actions.actionApplySelectedPosition
import com.example.mykotlinapp.actions.actionScanLastDataWork
import kotlinx.coroutines.launch

@Composable
fun AssignNewIdentToOrderPanel(
    modifier: Modifier,
    firstScanResult: Result,
    scanLastData: String,
    setErrorMessage: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
    clearScanLastData: () -> Unit,
    context: Context
) {
    var lastScanResult by remember { mutableStateOf<Result?>(value = null) }
    var notAssignedPositions by remember { mutableStateOf<List<Int>>(listOf()) }

    val firstNewIdentResult = getNewIdentResult(firstScanResult)
    val firstOrderResult = getOrderResult(firstScanResult)
    val firstSerialNumberResult = getSerialNumberResult(firstScanResult)

    val isNotFullOrder =
        firstOrderResult != null && !isOrderResultFull(firstOrderResult)

    val scope = rememberCoroutineScope()

    val  handleCloseInfo : () -> Unit = {
        lastScanResult =null
        setErrorMessage("")
        clearScanLastData()

        val isFirstOrderFull =
            firstOrderResult != null  && isOrderResultFull(firstOrderResult)
        val isActionFinished = firstNewIdentResult != null || isFirstOrderFull

        if (isActionFinished) {
            goHome()
        }
    }

    val  setIdentAssignedNumber: (String) -> Unit = {
        data ->
         setInfoMessage( InfoMessage(header="KTR Ident assigned", message=data))
         handleCloseInfo()
    }

    val handleSelectPosition: (Int)-> Unit = { position ->
        scope.launch {
            actionApplySelectedPosition(
                position = position,
                setErrorMessage = setErrorMessage,
                clearNotAssignedPositions = { notAssignedPositions = mutableListOf() },
                setIdentAssignedNumber = setIdentAssignedNumber,
                setFirstScanResult = setFirstScanResult,
                firstScanResult = firstScanResult,
                lastScanResult = lastScanResult,
                context = context
            )
        }
    }

    LaunchedEffect(scanLastData) {
        if (!scanLastData.isEmpty()) {
            scope.launch {
                actionScanLastDataWork(
                    scanLastData,
                    firstScanResult,
                    setErrorMessage,
                    setLastScanResult = { data -> lastScanResult = data },
                    setNotAssignedPositions = { data -> notAssignedPositions = data },
                    setIdentAssignedNumber = setIdentAssignedNumber,
                    setFirstScanResult,
                    context = context
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(bottom = 10.dp)
    ) {
        InfoPanel(responseScanData = firstScanResult)

        Spacer(modifier = Modifier.height(9.dp))

        Row(modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .weight(1f)
            .padding(10.dp)
        ) {
            Column {
                Text(text = "Here yoy can ...")
                Spacer(modifier = Modifier.height(10.dp))

                if (firstNewIdentResult != null) {
                    MenuItem(
                        text = "Scan order/production order",
                        header = "Assign",
                        onPress = { },
                        icon = MenuIIcons.BOLT
                    )
                }

                if (isNotFullOrder) {
                    MenuItem(
                        text = "Scan KTR Ident",
                        header = "Assign",
                        onPress = { },
                        icon = MenuIIcons.BOLT
                    )
                }

                if (firstOrderResult != null) {
                    MenuItem(
                        text = "Show order overview",
                        onPress = { },
                        icon = MenuIIcons.INFO,
                        header = null

                    )
                }

                if(firstSerialNumberResult != null ) {
                    MenuItem(
                        header = "Prod.-accomp. insp.",
                        text = "Dyn. WUch. >",
                        onPress = { },
                        icon = MenuIIcons.LIST
                    )

                    MenuItem(
                        header = "Register build-in",
                        text = "components / batch",
                        onPress = { },
                        icon = MenuIIcons.TREE
                    )

                    MenuItem(
                        text = "Add Client-/Supplier- SN",
                        onPress = { },
                        header = null,
                        icon = MenuIIcons.RECORD
                    )

                    DeleteAssignmentConfirmModals(
                        setErrorMessage =  setErrorMessage,
                        goHome = goHome,
                        firstScanResult =firstScanResult,
                        setInfoMessage = setInfoMessage,
                        context = context

                    )

                }
                if(notAssignedPositions.count() > 0) {
                    SelectItemModal(
                        positions = notAssignedPositions,
                        onSelect = handleSelectPosition,
                        onClose = goHome,
                        prefix = "Position"
                      )
                }

           }
        }
    }
}
