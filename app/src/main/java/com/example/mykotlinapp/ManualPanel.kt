package com.example.mykotlinapp

import actionNewScan
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch
@Composable
fun RowManual(setErrorMessage: (String) -> Unit,
              setFirstScanResult: (Result) -> Unit,
              context: Context,
              focusIndex: Int,
              setFocusIndex: (Int) -> Unit,
              index: Int,

) {
    val placeholder = when(index){
        0 -> "order"
        1 -> "production order"
        2 -> "KTR IDENT"
        else -> ""
    }
    var text by remember { mutableStateOf( "") }

    val scope = rememberCoroutineScope()
    val handleOrder = {
        val type = when(index){
            0 -> "order"
            1 -> "order"
            2 -> "ident"
            else -> ""
        }

        val orderType = when(index){
            0 -> "false"
            1 -> "true"
            else -> ""
        }

        if(text.length != 0) {
            scope.launch {
                val responseScanData: Result? = actionSendScan(
                    scanBody = ScanBody.ScanHomeBody(
                        data = "$type $text $orderType",
                    ),
                    setErrorMessage = setErrorMessage,
                    context = context
                )
                text = ""

                if (responseScanData != null) {
                    setFirstScanResult(responseScanData)
                }
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(Dimens.GapSize).height(58.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search",
            tint = Color.Gray,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.width(Dimens.GapSize))

          Column(modifier = Modifier.weight(1f)) {
                InputData(
                    text = text,
                    setText = { value: String -> text = value },
                    isInFocus = focusIndex == index,
                    setIsInFocus = {setFocusIndex(index)},
                    isInt = false,
                    isFloat = false,
                    maxLength = null,
                    maxValueInt = null,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder=placeholder
                )
          }


        Spacer(modifier = Modifier.width(Dimens.GapSize))

        Column(modifier = Modifier.fillMaxHeight()
            .clickable {handleOrder()}.width(50.dp)
            .background(Color(MIDDLE_GRAY_COLOR)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text="OK", modifier=Modifier.padding(5.dp), fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if(text.length == 0) Color.Gray else Color.Black)


        }

    }

}


@Composable
fun ManualPanel(modifier: Modifier,
                setErrorMessage: (String) -> Unit,
                setFirstScanResult: (Result) -> Unit,
                context: Context
) {

    var focusIndex by remember { mutableStateOf<Int>(0) }



    Column(modifier = modifier
        .fillMaxWidth()
        .background(Color.Black)
        .padding(vertical = Dimens.GapSize)
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(Dimens.GapSize),
        ) {

            BodyHeader(text = "Tap on the appropriate field")
            BodyHeader(text = "You can type on the number")
            for(index in 0..2) {
                RowManual(
                    setErrorMessage,
                    setFirstScanResult,
                    context,
                    focusIndex,
                    setFocusIndex = { index -> focusIndex = index },
                    index,
                )
            }


        }
    }
}

