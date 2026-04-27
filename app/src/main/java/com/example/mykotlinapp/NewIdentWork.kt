package com.example.mykotlinapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun NewIdentWork(
     newIdentResult: Result.NewIdentResult,
    setFirstScanResult: (Result) -> Unit,

) {

    Column{
            InfoPanel(responseScanData = newIdentResult, setFirstScanResult= setFirstScanResult)

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .weight(1f)
                    .padding(Dimens.GapSize)
            ) {
                Column {
                   BodyHeader()

                    MenuItem(
                        text = "Scan order/production order",
                        header = "Assign",
                        onPress = { },
                        icon = MenuIIcons.BOLT,
                        isBorder = true
                    )
                 }
            }
        }
    }

