package com.example.mykotlinapp


import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BatchInputBody(
    materialNumber: String,
    context: Context,
    maxValue: Int,
    setErrorMessage: (String) -> Unit,
    identResult: Result.IdentResultN,
    onBatchChanged: (Result.IdentResultN) -> Unit
) {
    val batch = identResult.batches.find{item -> item.materialNumber == materialNumber}
    var batchText by remember { mutableStateOf(batch?.batchName ?: "") }
    var countBatchText by remember { mutableStateOf((batch?.batchCount ?: "").toString()) }
    var focusIndex by remember { mutableStateOf<Int>(0) }
    val maxLength = 3

    val scope = rememberCoroutineScope()

    val isFilled = batchText.trim().isNotEmpty() && countBatchText.trim().isNotEmpty()


    val handleSendBatch = {
        val serialNumber =identResult.serialNumber.sn
        if(isFilled) {
            scope.launch {
                val responseScanData: Result? = actionSendScan(
                    ScanBody.BatchBody(
                        name = batchText,
                        count = countBatchText.toInt(),
                        materialNumber = materialNumber,
                        serialNumber = serialNumber
                    ),
                    setErrorMessage = setErrorMessage,
                    context = context,
                )

                if (responseScanData != null) {
                    if (responseScanData is Result.IdentResultN) {
                        onBatchChanged(responseScanData as Result.IdentResultN)
                    } else {
                        setErrorMessage(INCORRECT_DATA)
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center)
    {
        BodyHeader(text = "Please enter batch and quantity")
        Row(modifier = Modifier.fillMaxWidth().padding(Dimens.GapSize).height(58.dp),
            verticalAlignment = Alignment.CenterVertically)
        {

            Column(modifier = Modifier.weight(1f)) {
                InputData(
                    text = batchText,
                    setText = { value: String -> batchText = value },
                    isInFocus = focusIndex == 0,
                    setIsInFocus = { focusIndex = 0 },
                    isInt = false,
                    isFloat = false,
                    maxLength = null,
                    maxValueInt = null,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Input here ..."
                )
            }

            Spacer(modifier = Modifier.width(Dimens.GapSize))

            InputData(
                text=countBatchText,
                setText={ value :String -> countBatchText = value},
                isInFocus= focusIndex == 1,
                setIsInFocus= {focusIndex = 1 },
                isInt=true,
                isFloat = false,
                maxLength= maxLength,
                maxValueInt=maxValue,
                modifier = Modifier.width(70.dp),
                placeholder = "#"
            )

            Spacer(modifier = Modifier.width(Dimens.GapSize))

            Column(modifier = Modifier.fillMaxHeight()
                    .clickable {handleSendBatch()}.width(50.dp)
                    .background(Color(MIDDLE_GRAY_COLOR)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                    Text(text="OK", modifier=Modifier.padding(5.dp), fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = if(!isFilled) Color.Gray else Color.Black)

            }

        }
    }
}

@Composable
fun BatchInput(
    context: Context,
    setErrorMessage: (String) -> Unit,
    identResult: Result.IdentResultN,
    batchMaterialComponent: MaterialComponentInfo?,
    setStateIdent: (IdentMode) -> Unit,
    setFirstScanResult: (Result?) -> Unit
) {
    val handleBatchChanged={newIdentResult: Result.IdentResultN ->
        setStateIdent(IdentMode.REGISTER)
        setFirstScanResult(newIdentResult)
    }

    Column {
        Column {
            InfoPanel(responseScanData = identResult, setFirstScanResult= setFirstScanResult)
            Spacer(modifier = Modifier.height(9.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .weight(1f)
                .padding(Dimens.GapSize)
        ) {
            batchMaterialComponent?.let {
                BatchInputBody(
                    materialNumber = it.materialNumber ?: "",
                    context = context,
                    setErrorMessage = setErrorMessage,
                    identResult = identResult,
                    onBatchChanged = handleBatchChanged,
                    maxValue = it.countItems
                )
            }
        }
    }
}

