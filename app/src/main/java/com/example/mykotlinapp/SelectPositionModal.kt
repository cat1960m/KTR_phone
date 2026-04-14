package com.example.mykotlinapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog


@Composable

fun SelectItemModal(
    orderResult: Result.OrderResultN,
    onSelectPosition: (Int) -> Unit,
) {
     val prefix = "Position"
     val positions = orderResult.orderComponentInfoList.map { item -> item.position }
      val onClose: () -> Unit = {
         onSelectPosition(getFirstPosition(orderResult))
     }

      Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp).fillMaxWidth()
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())


            ) {
              positions.forEach { position ->
                  Column(modifier = Modifier
                      .clickable(onClick = {
                           onSelectPosition(position)
                      })
                      .background(Color.Blue)
                      .fillMaxWidth()
                      .padding(20.dp)
                  )
                  {
                      Text("$prefix ${position.toString()}", color = Color.White)

                  }
                  Spacer(Modifier.height(Dimens.GapSize))

               }
            }
        }
    }

}