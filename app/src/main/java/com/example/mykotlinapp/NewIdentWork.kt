package com.example.mykotlinapp

import BodyHeader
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
import com.example.mykotlinapp.actions.actionScanLastDataWorkForIdent
import kotlinx.coroutines.launch

@Composable
fun NewIdentWork(
    modifier: Modifier,
    newIdentResult: Result.NewIdentResult,
    //scanLastData: String,
    //setLastScanResult: (Result?) -> Unit,
    //setNotAssignedPositions: (MutableList<Int>) -> Unit,
    //setErrorMessage: (String) -> Unit,
    //setFirstScanResult: (Result) -> Unit,
    goHome: () -> Unit,
    // context: Context,
   // onIdentAssignedToOrder: (String) -> Unit
) {

    val scope = rememberCoroutineScope()


  /*
    val  onIdentAssignedToOrder: (String) -> Unit = {
            data ->
        setInfoMessage( InfoMessage(header="KTR Ident assigned", message=data))
        setLastScanResult(null)
        setErrorMessage("")
        clearScanLastData()

        goHome()
    }

   */

/*
    LaunchedEffect(scanLastData) {
        if (!scanLastData.isEmpty()) {
            scope.launch {
                actionScanLastDataWorkForIdent(
                    scanLastData,
                    firstNewIdentResult = newIdentResult,
                    setErrorMessage,
                    setLastScanResult = setLastScanResult,
                    setNotAssignedPositions = setNotAssignedPositions,
                    onIdentAssignedToOrder = onIdentAssignedToOrder,
                    setFirstScanResult = setFirstScanResult,
                    context = context
                )
            }
        }
    }

 */
    Column(modifier = modifier.fillMaxWidth()) {
        Header(name = "KTR IDENT", isArrow = true, onPress = goHome)

        Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(bottom = 10.dp)
    ) {
            InfoPanel(responseScanData = newIdentResult)

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .weight(1f)
                    .padding(10.dp)
            ) {
                Column {
                   BodyHeader()

                    MenuItem(
                        text = "Scan order/production order",
                        header = "Assign",
                        onPress = { },
                        icon = MenuIIcons.BOLT
                    )
                 }
            }
        }
    }
}
