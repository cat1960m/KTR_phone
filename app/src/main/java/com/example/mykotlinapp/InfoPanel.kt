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
        getNewIdentResult(responseScanData);
    val serialNumberResult: Result.IdentResult? =
        getSerialNumberResult(responseScanData);
    val orderResult: Result.OrderResult? = getOrderResult(responseScanData);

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
        itemsToShow.numberItem = newIdentResult.newIdentNumber;
        itemsToShow.status = "New";
        itemsToShow.materials = "unknown";
    }

    if (orderResult != null) {
        itemsToShow.numberItem = orderResult.resultOrder.number;

        itemsToShow.countAssignedSerialNumbers =
            orderResult.assignedSerialNumberPositions.count();
        itemsToShow.materials = "${orderResult.resultOrder.materials}";
        itemsToShow.status = "In progress";
        itemsToShow.assigned =
            "${itemsToShow.countAssignedSerialNumbers}/${orderResult.resultOrder.countItems}";
        itemsToShow.description = orderResult.resultOrder.details ?: "";
    }

    if (serialNumberResult != null) {
        itemsToShow.numberItem = serialNumberResult.resultSerialNumber.sn;
        itemsToShow.info = itemsToShow.numberItem;

        itemsToShow.countAssignedSerialNumbers =
            serialNumberResult.assignedSerialNumberPositions.count();
        itemsToShow.materials = "${serialNumberResult.resultOrder.materials}";
        itemsToShow.status = "In progress";
        itemsToShow.assigned = "${itemsToShow.countAssignedSerialNumbers}/${serialNumberResult.resultOrder.countItems}";
        itemsToShow.description = serialNumberResult.resultOrder.details ?: "";
        itemsToShow.order = serialNumberResult.resultOrder.number;
    }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(top=10.dp)
        .background(Color.Black)) {
        Column(modifier = Modifier.background(Color.White).fillMaxWidth().padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.Center) {
                Text(
                    text = itemsToShow.numberItem,
                    fontSize = 12.sp,
                    fontWeight = FontWeight(700)
                )
            }
            Row() {
                Text(itemsToShow.description ?: "")
            }
            Row() {
                Column() {
                    if(itemsToShow.materials != null) {Row() { Text("Materials:") }}
                    if(itemsToShow.status != null) {Row() { Text("Status:") }}
                    if(itemsToShow.order != null) { Row() { Text("Order:") }}
                    if(itemsToShow.assigned != null) {Row() { Text("Assigned:") }}
                }
                Spacer(Modifier.width(30.dp))
                Column() {
                    if(itemsToShow.materials != null) {Row() { Text(itemsToShow.materials ?: "") }}
                    if(itemsToShow.status != null) { Row() { Text(itemsToShow.status ?: "") }}
                    if(itemsToShow.order != null) {Row() { Text(itemsToShow.order ?: "") }}
                    if(itemsToShow.assigned != null) {Row() { Text(itemsToShow.assigned ?: "") }}
                }
            }
        }

    }
}
