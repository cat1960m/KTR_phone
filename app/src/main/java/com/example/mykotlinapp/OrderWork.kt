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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@Composable
fun OrderWork(
    modifier: Modifier,
    orderResult: Result.OrderResult,
    goHome: () -> Unit,

) {

    val isNotFullOrder = !isOrderResultFull(orderResult)
    val headerName = if(orderResult.orderDB.isProduction) "Production order" else "Order"

    Column (modifier = modifier
        .fillMaxWidth()

    ){
        Header(name = headerName, isArrow = true, onPress = goHome)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(bottom = 10.dp)
        ) {
            InfoPanel(responseScanData = orderResult)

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

                    if (isNotFullOrder) {
                        MenuItem(
                            text = "Scan KTR Ident",
                            header = "Assign",
                            onPress = { },
                            icon = MenuIIcons.BOLT
                        )
                    }

                    MenuItem(
                        text = "Show order overview",
                        onPress = { },
                        icon = MenuIIcons.INFO,
                        header = null

                    )
                }
            }
        }
    }
}
