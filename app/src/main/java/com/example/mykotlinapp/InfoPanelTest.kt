
package com.example.mykotlinapp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun InfoPanelTest(identResult: Result.IdentResultN, selectedTestGroupId: Int,
                  selectedTestId: Int?) {
    val testGroup = identResult.testGroups.find({group -> group.id == selectedTestGroupId})
    val test: Test? = if(selectedTestId != null) testGroup?.tests?.find({test -> test.id == selectedTestId})  else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.GapSize)
            .background(Color.Black),

    ) {
        Column(modifier = Modifier.background(Color.White).fillMaxWidth()
            .padding(Dimens.GapSize))
        {
            Text(text = "KTR IDENT ${identResult.serialNumber.sn}", fontSize = Dimens.TEXT_SIZE_COMMON)
            Text(text = "Order/${ if(identResult.orderResult.orderData.isProduction) "Production" else ""} order ${identResult.orderResult.orderData.orderNumber}")

            Spacer(modifier = Modifier.height(Dimens.GapSize))

            Text(text = testGroup?.name ?: "", fontSize = Dimens.TEXT_SIZE_COMMON)

            Spacer(modifier = Modifier.height(Dimens.GapSize))

            if(test != null){
                Text(text = test.name)
                Text(text = if(test.isOrder) SUM else "$SAMPLE ${test.sample}")
                if(!test.isOkOnly){
                    Text(text = "Tolerance range: ${test.minValue ?: 0}...${test.maxValue ?: 0}")
                }
            }
        }
    }
}