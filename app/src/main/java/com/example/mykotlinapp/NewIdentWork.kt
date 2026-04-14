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
    modifier: Modifier,
    newIdentResult: Result.NewIdentResult,

    goHome: () -> Unit,

) {

    Column(modifier = modifier.fillMaxWidth()) {
       // Header(name = "KTR IDENT", isArrow = true, onPress = goHome)

        Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(bottom = Dimens.GapSize)
    ) {
            InfoPanel(responseScanData = newIdentResult)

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
}
