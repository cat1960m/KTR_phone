package com.example.mykotlinapp

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

@Composable
fun IdentOrderResultOverview(
    serialNumberResult: Result.IdentResultN?,
    orderResult: Result.OrderResultN?,
    isOrderOverview: Boolean,
    isIdentOverview: Boolean,
    setErrorMessage: ((String) -> Unit)?,
    setFirstScanResult: (Result) -> Unit,
    context: Context?,
    setIsIdentOverview: ((Boolean) -> Unit)?,
    setIsOrderOverview: ((Boolean) -> Unit)?
){
    val scope = rememberCoroutineScope()
    var isButtonsDisabled by remember { mutableStateOf(false) }

    val selectedMaterialNumber = if(orderResult != null) {
        orderResult.orderComponentInfoList.find { it.position == orderResult.selectedPosition }?.materialNumber
    } else {
        null
    }

    val buttonsColor = ButtonDefaults.buttonColors(
        containerColor = if(isButtonsDisabled) Color.LightGray else Color(BUTTON_COLOR)
    )

    val handleClick = { sn: String ->
        if( !isButtonsDisabled && context != null && setErrorMessage!=null) {
            scope.launch {
                isButtonsDisabled = true
                val responseScanData: Result? = actionSendScan(
                    scanBody =  ScanBody.ScanHomeBody(
                        data =  "ident $sn "
                       ),
                    setErrorMessage = setErrorMessage,
                    context = context
                )

                isButtonsDisabled = false

                if (responseScanData != null) {
                    setFirstScanResult(responseScanData)
                }

                if(isIdentOverview && setIsIdentOverview != null) {
                    setIsIdentOverview(false)
                }

                if(isOrderOverview && setIsOrderOverview != null) {
                    setIsOrderOverview(false);
                }
            }
        }
    }

    val groupOffset = 30.dp
    val groupItemOffset = 10.dp

    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(Dimens.GapSize)) {
         if (isOrderOverview && orderResult != null) {
            Spacer(Modifier.height(20.dp))
            if (orderResult.orderData.status != COMPLETED_STATUS) {
                BodyHeader("Production accompanying inspection:")
                orderResult.serialNumberViewDataList.forEach { item ->
                    if (item.materialNumber == selectedMaterialNumber) {
                        Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp)) {
                            Text(text = "${item.sn}  ${item.testResultCount}/ ${item.testResultNeeded}")
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            BodyHeader("Installation documentation(${orderResult.orderComponentInfoList.count()}):")
            orderResult.serialNumberViewDataList.forEach { item ->
                if (item.materialNumber == selectedMaterialNumber) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start=20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(text = "${item.sn}  ${item.installedSnCount}/${item.installedSnNeeded}")
                        Button(onClick = { handleClick(item.sn) }, colors = buttonsColor) {
                            Text(text = ">", fontSize = 25.sp)
                        }

                    }
                }
            }
        }

        if (isIdentOverview && serialNumberResult != null) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color.White)

                ) {
                    if (!listOf(
                            COMPLETED_STATUS,
                            INSTALLED_STATUS
                        ).contains(serialNumberResult.serialNumber.status)
                    ) {
                        BodyHeader("Production accompanying inspection:")

                        serialNumberResult.testGroups.forEach { group ->
                            Text(
                                text = group.name,
                                fontWeight = FontWeight(500),
                                fontSize = 18.sp,
                                modifier = Modifier.padding(start = groupItemOffset)
                            )

                            Column(modifier = Modifier.fillMaxWidth().padding(start = groupOffset)) {
                                Text(
                                    text = "count successes tests: ${
                                        group.tests.filter {
                                            (it.isOkOnly && it.isOk == true)
                                                    || (it.value != null && it.minValue != null && it.maxValue != null
                                                    && it.minValue <= it.value && it.value <= it.maxValue)
                                        }.count()
                                    }"
                                )

                                Text(
                                    text = "count failed tests: ${
                                        group.tests.filter {
                                            (it.isOkOnly && it.isOk == false)
                                                    || (it.value != null && it.minValue != null && it.maxValue != null
                                                    && !(it.minValue <= it.value && it.value <= it.maxValue))
                                        }.count()
                                    }"
                                )

                                Text(
                                    text = "count open tests: ${
                                        group.tests.filter {
                                            it.value == null && it.isOk == null
                                        }.count()
                                    }"
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        BodyHeader("Installation documentation:")

                        serialNumberResult.materialComponentInfoList.forEach { item ->
                            Text(
                                text = "Material number: ${item.materialNumber} (${item.countItems})",
                                fontWeight = FontWeight(500),
                                fontSize = 20.sp,
                                modifier = Modifier.padding(start = groupItemOffset)
                            )
                            Text(
                                text = "${item.materialDetails} >", fontSize = 18.sp,
                                modifier = Modifier.padding(start = groupItemOffset)
                            )

                            if (item.isBatch) {
                                Spacer(Modifier.height(10.dp))
                                serialNumberResult.batches.forEach { batch ->
                                    if (batch.materialNumber == item.materialNumber) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(start = groupOffset),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${batch.batchName} - Batch (${batch.batchCount})",
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                }
                            } else {
                                serialNumberResult.children.forEach { sn ->
                                    if (sn.materialNumber == item.materialNumber) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(start = groupOffset),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                        ) {
                                            Text(text = "${sn.sn} ", fontSize = 20.sp)
                                            Button(
                                                onClick = { handleClick(sn.sn) },
                                                colors = buttonsColor
                                            ) {
                                                Text(text = ">", fontSize = 25.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))
                        }
                    }

                }


                if (serialNumberResult.serialNumber.parentSn != null) {
                    Spacer(Modifier.height(20.dp))
                    BodyHeader("Installation documentation:")
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color.White),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Installed to: ${serialNumberResult.serialNumber.parentSn}",
                            fontSize = 20.sp
                        )
                        Button(onClick = { handleClick(serialNumberResult.serialNumber.parentSn) },
                            colors = buttonsColor) {
                            Text(text = ">", fontSize = 25.sp)
                        }
                    }
                }
        }
    }
}
