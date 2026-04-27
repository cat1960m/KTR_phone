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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@Composable
fun OrderWork(
    firstOrderResult: Result.OrderResultN,
    isOrderOverview: Boolean,
    setIsOrderOverview: (Boolean) -> Unit,
    setErrorMessage: (String) -> Unit,
    setFirstScanResult: (Result) -> Unit,
    context: Context
) {
    val isNotFullOrder = !isOrderResultFull(firstOrderResult)

    if(firstOrderResult.selectedPosition == null) {
        return Unit;
    }

    Column{
        InfoPanel(responseScanData = firstOrderResult, isOrderOverview,
            modifier = if(isOrderOverview) Modifier.fillMaxWidth().weight(1f) else null,
            setErrorMessage = setErrorMessage, setFirstScanResult = setFirstScanResult,
            context = context, setIsOrderOverview = setIsOrderOverview)

        if(!isOrderOverview ) {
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

                    if (isNotFullOrder) {
                        MenuItem(
                            text = "Scan KTR Ident",
                            header = "Assign",
                            onPress = { },
                            icon = MenuIIcons.BOLT,
                            isBorder = true
                        )
                    }

                    MenuItem(
                        text = "Show order overview",
                        onPress = { setIsOrderOverview(true) },
                        icon = MenuIIcons.INFO,
                        header = null

                    )
                }
            }
        }
    }

}
