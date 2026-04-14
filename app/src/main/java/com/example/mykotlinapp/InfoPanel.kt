package com.example.mykotlinapp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun InfoPanel(responseScanData: Result?) {
    val newIdentResult: Result.NewIdentResult? =
        getNewIdentResult(responseScanData)
    val serialNumberResult: Result.IdentResultN? =
        getSerialNumberResult(responseScanData)
    val orderResult: Result.OrderResultN? = getOrderResult(responseScanData)

    val itemsToShow = ItemsToShow(
        numberItem = "",
        countAssignedSerialNumbers = 0,
        materials = null,
        status = null,
        assigned = null,
        description = null,
        info = "",
        order = null
    )

    if (newIdentResult != null) {
        itemsToShow.numberItem = newIdentResult.newIdentNumber
        itemsToShow.status = "New"
        itemsToShow.materials = "unknown"
    }

    if (orderResult != null) {
        val selInfo = getSelInfo(orderResult)
        val assignedCount  = getCountAssignedSN(orderResult, selInfo)
        itemsToShow.numberItem = orderResult.orderData.orderNumber

        itemsToShow.countAssignedSerialNumbers = assignedCount

        itemsToShow.materials = selInfo?.materialNumber  ?: ""
        itemsToShow.status = orderResult.orderData.status
        itemsToShow.assigned ="${assignedCount}/${selInfo?.countItems ?: 0}"
        itemsToShow.description = selInfo?.materialDetails ?: ""
    }

    if (serialNumberResult != null) {

        val order = serialNumberResult.orderResult;
        val selInfo = getSelInfo(order)
        val assignedCount  = getCountAssignedSN(order, selInfo)
        itemsToShow.numberItem = serialNumberResult.serialNumber.sn
        itemsToShow.info = itemsToShow.numberItem //

        itemsToShow.countAssignedSerialNumbers = assignedCount
        itemsToShow.materials = selInfo?.materialNumber  ?: ""
        itemsToShow.status =  serialNumberResult.serialNumber.status
        itemsToShow.assigned ="${assignedCount}/${selInfo?.countItems ?: 0}"
        itemsToShow.description =  selInfo?.materialDetails ?: ""
        itemsToShow.order = order.orderData.orderNumber
    }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(top=Dimens.GapSize)
        .background(Color.Black)) {
        Column(modifier = Modifier.background(Color.White).fillMaxWidth().padding(Dimens.GapSize)) {
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = itemsToShow.numberItem,
                    fontSize = 20.sp,
                    fontWeight = FontWeight(700)
                )
            }
            if (orderResult != null && orderResult.orderComponentInfoList.count() >1) {
                Row(horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp).background((Color.LightGray))
                ) {
                    Text(
                        text = "position ${(orderResult.selectedPosition ?: "")} ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(700)
                    )
                }
            }

            Row {
                Text(itemsToShow.description ?: "", fontSize = 18.sp)
            }



            Row {
                Column {
                    if(itemsToShow.materials != null) {Row { Text("Materials:") }}
                    if(itemsToShow.status != null) {Row{ Text("Status:") }}
                    if(itemsToShow.order != null) { Row { Text("Order:") }}
                    if(itemsToShow.assigned != null) {Row { Text("Assigned:") }}
                }
                Spacer(Modifier.width(30.dp))
                Column {
                    if(itemsToShow.materials != null) {Row { Text(itemsToShow.materials ?: "") }}
                    if(itemsToShow.status != null) { Row { Text(itemsToShow.status ?: "") }}
                    if(itemsToShow.order != null) {Row { Text(itemsToShow.order ?: "") }}
                    if(itemsToShow.assigned != null) {Row { Text(itemsToShow.assigned ?: "") }}
                }
            }
        }

    }
}

