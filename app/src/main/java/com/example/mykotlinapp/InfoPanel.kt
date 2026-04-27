package com.example.mykotlinapp
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch
@Composable
fun InfoPanelMain(
      orderResult: Result.OrderResultN?,
      serialNumberResult: Result.IdentResultN?,
      newIdentResult: Result.NewIdentResult?,
      isOrderOverview: Boolean = false,
      setFirstScanResult: (Result) -> Unit,
      isIdentOverview: Boolean = false,
      setIsIdentOverview: ((Boolean) -> Unit)? = null
) {
    val itemsToShow = ItemsToShow(
        numberItem = "",
        countAssignedSerialNumbers = 0,
        materials = null,
        status = null,
        assigned = null,
        description = null,
        info = "",
        order = null,
        endDate = null,
        materialPlanner = null
    )

    if (newIdentResult != null) {
        itemsToShow.numberItem = newIdentResult.newIdentNumber
        itemsToShow.status = "New"
        itemsToShow.materials = "unknown"
    }

    if (orderResult != null) {
        val selInfo = getSelInfo(orderResult)
        val assignedCount = getCountAssignedSN(orderResult, selInfo)
        itemsToShow.numberItem = orderResult.orderData.orderNumber

        itemsToShow.countAssignedSerialNumbers = assignedCount

        itemsToShow.materials = selInfo?.materialNumber ?: ""
        itemsToShow.status = orderResult.orderData.status
        itemsToShow.assigned = "${assignedCount}/${selInfo?.countItems ?: 0}"
        itemsToShow.description = "${selInfo?.materialDetails} >"

        if (isOrderOverview) {
            itemsToShow.endDate = ""
            itemsToShow.materialPlanner = "GAL"
        }
    }

    if (serialNumberResult != null) {
        val order = serialNumberResult.orderResult;
        val selInfo = getSelInfo(order)
        val assignedCount = getCountAssignedSN(order, selInfo)
        itemsToShow.numberItem = serialNumberResult.serialNumber.sn
        itemsToShow.info = itemsToShow.numberItem //

        itemsToShow.countAssignedSerialNumbers = assignedCount
        itemsToShow.materials = selInfo?.materialNumber ?: ""
        itemsToShow.status = serialNumberResult.serialNumber.status
        itemsToShow.assigned = "${assignedCount}/${selInfo?.countItems ?: 0}"
        itemsToShow.description = "${selInfo?.materialDetails} >"
        itemsToShow.order = order.orderData.orderNumber
    }

    var isButtonsDisabled by remember { mutableStateOf(false) }
    val orderHeight = 52.dp
    val buttonsColor = ButtonDefaults.buttonColors(
        containerColor = if (isButtonsDisabled) Color.LightGray else Color(BUTTON_COLOR)
    )


    Column(
        modifier = Modifier.background(Color.White).fillMaxWidth()
            .padding(Dimens.GapSize)

    ) {
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = itemsToShow.numberItem,
                fontSize = 20.sp,
                fontWeight = FontWeight(700)
            )
        }

        if (orderResult != null && orderResult.orderComponentInfoList.count() > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .background((Color.LightGray))
                        .padding(vertical = 5.dp)

                ) {
                    Text(
                        text = "position ${(orderResult.selectedPosition ?: "")} ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(700)
                    )
                }

                if (!isOrderOverview) {
                    Button(onClick = {
                        if (orderResult != null) {
                            val copy = orderResult.copy()
                            copy.selectedPosition = null
                            setFirstScanResult(copy)
                        }
                    }, colors = buttonsColor) {
                        Text(text = ">", fontSize = 25.sp)
                    }
                }
            }
        }

        ProvideTextStyle(value = TextStyle(fontSize = 20.sp)) {
            Row {
                Text(itemsToShow.description ?: "")
            }

            Spacer(Modifier.height(10.dp))

            Row {
                Column {
                    if (itemsToShow.materials != null) {
                        Row { Text("Materials:") }
                    }
                    if (itemsToShow.status != null) {
                        Row { Text("Status:") }
                    }
                    if (itemsToShow.order != null) {
                        if (isIdentOverview) {
                            Row(
                                modifier = Modifier.height(orderHeight),
                                verticalAlignment = Alignment.CenterVertically
                            ) { Text("Order:") }
                        } else {
                            Row { Text("Order:") }
                        }
                    }
                    if (itemsToShow.assigned != null) {
                        Row { Text(text = if (isOrderOverview) "Assigned KTR IDENTS:" else "Assigned:") }
                    }
                    if (itemsToShow.endDate != null) {
                        Row { Text("End date:") }
                    }
                    if (itemsToShow.materialPlanner != null) {
                        Row { Text("Material planner:") }
                    }
                }
                Spacer(Modifier.width(30.dp))
                Column {
                    if (itemsToShow.materials != null) {
                        Row { Text(itemsToShow.materials ?: "") }
                    }
                    if (itemsToShow.status != null) {
                        Row { Text(itemsToShow.status ?: "") }
                    }
                    if (itemsToShow.order != null) {
                        if (isIdentOverview && serialNumberResult != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(orderHeight),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(itemsToShow.order ?: "")

                                Button(onClick = {
                                    setFirstScanResult(serialNumberResult.orderResult)
                                    setIsIdentOverview?.invoke(false)
                                }, colors = buttonsColor) {
                                    Text(text = ">", fontSize = 25.sp)
                                }
                            }
                        } else {
                            Text(itemsToShow.order ?: "")
                        }
                    }
                    if (itemsToShow.assigned != null) {
                        Row { Text(itemsToShow.assigned ?: "") }
                    }
                    if (itemsToShow.endDate != null) {
                        Row { Text(itemsToShow.endDate ?: "") }
                    }
                    if (itemsToShow.materialPlanner != null) {
                        Row { Text(itemsToShow.materialPlanner ?: "") }
                    }
                }
            }
        }
    }

}

@Composable
fun InfoPanel(responseScanData: Result?,
              isOrderOverview: Boolean = false,
              setFirstScanResult: (Result) -> Unit,
              modifier: Modifier? = null,
              setErrorMessage: ((String) -> Unit)?= null,
              context: Context? = null,
               isIdentOverview: Boolean = false,
              setIsIdentOverview: ((Boolean) -> Unit)? = null,
              setIsOrderOverview: ((Boolean) -> Unit)? = null
) {
    val newIdentResult: Result.NewIdentResult? =
        getNewIdentResult(responseScanData)
    val serialNumberResult: Result.IdentResultN? =
        getSerialNumberResult(responseScanData)
    val orderResult: Result.OrderResultN? = getOrderResult(responseScanData)
    val scrollState = rememberScrollState()


    Column(
        modifier = (modifier ?: Modifier)
            .fillMaxWidth()
            .padding(top = Dimens.GapSize)
            .background(Color.Black)
            .then(
                if (isOrderOverview || isIdentOverview)
                    Modifier.fillMaxHeight()
                else
                    Modifier
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)
            .then(
                if (isOrderOverview || isIdentOverview)
                    Modifier.verticalScroll(scrollState).weight(1f)
                else
                    Modifier
            )
        ) {
            InfoPanelMain(
                orderResult,
                serialNumberResult,
                newIdentResult,
                isOrderOverview,
                setFirstScanResult,
                isIdentOverview,
                setIsIdentOverview,
            )

            if (isOrderOverview || isIdentOverview) {
                IdentOrderResultOverview(
                        serialNumberResult,
                        orderResult,
                        isOrderOverview,
                        isIdentOverview,
                        setErrorMessage,
                        setFirstScanResult,
                        context,
                        setIsIdentOverview,
                        setIsOrderOverview
                )
            }
        }
    }
}


