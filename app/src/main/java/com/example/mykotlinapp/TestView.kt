package com.example.mykotlinapp

import HideOnScroll
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

val w = 70.dp
val h= 58.dp
@Composable
fun SelectedTestView(selectedTestId: Int,
                     setSelectedTestId: (Int?) -> Unit,
                     context: Context,
                     identResult: Result.IdentResultN,
                     setFirstScanResult: (Result?) -> Unit,
                     setErrorMessage: (String) -> Unit,
                     selectedTestGroup: TestGroup
) {
    val selectedTest= selectedTestGroup.tests.find({item -> item.id == selectedTestId})
    var text by remember { mutableStateOf(value= selectedTest?.value?.toString() ?: "0.000") }
    var isCorrect by remember { mutableStateOf(value= selectedTest?.isOk ?: false) }
    var comment by remember { mutableStateOf(value=
        if(selectedTest != null && selectedTest.comments.length >0)
            selectedTest.comments
        else "everything ok") }
    var focusIndex by remember { mutableStateOf<Int>(0) }

     val scope = rememberCoroutineScope()

    val handleOK:() -> Unit = {
        selectedTest?.let{ test ->
            scope.launch {
                val responseScanData: Result? = actionSendScan(
                    ScanBody.TestBody(
                        isOkOnly = test.isOkOnly,
                        value = if( test.isOkOnly) null else text.toFloat(),
                        isOk = if( test.isOkOnly) isCorrect else null,
                        comments = comment,
                        serialNumber = identResult.serialNumber.sn,
                        isOrder = test.isOrder,
                        testId = selectedTestId,
                    ),
                    setErrorMessage = setErrorMessage,
                    context = context,
                )

                if (responseScanData != null) {
                    if (responseScanData is Result.IdentResultN) {
                        setFirstScanResult(responseScanData)
                        setSelectedTestId(null)
                    } else {
                        setErrorMessage(INCORRECT_DATA)
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
       BodyHeader("Enter inspection result/measured value")

        Row(
            modifier = Modifier.fillMaxWidth().height(h),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(selectedTest?.isOkOnly == false) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InputData(
                            text = text,
                            setText = { value: String -> text = value },
                            isInFocus = focusIndex == 0,
                            setIsInFocus = { focusIndex = 0 },
                            isFloat = true,
                            isInt = false,
                            maxLength = null,
                            maxValueInt = null,
                            modifier = Modifier.weight(1f),
                            placeholder = "",
                        )

                    }
                }
                Column(
                    modifier = Modifier.fillMaxHeight()
                        .padding(start = Dimens.GapSize).padding(horizontal = 5.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = selectedTest.units ?: "", fontSize = Dimens.TEXT_SIZE_COMMON)
                }
            } else {
                Row(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Checkbox(checked = isCorrect, onCheckedChange = {value -> isCorrect = value},
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(STANDARD_GREEN_COLOR),        // green when checked
                            uncheckedColor = Color.Gray,             // border color when unchecked
                            checkmarkColor = Color.White             // color of the ✓ mark
                        ))
                    Text(text = "Correct", fontSize = Dimens.TEXT_SIZE_COMMON)
                }
            }

            Column(
                modifier = Modifier.width(w).fillMaxHeight().background((Color.LightGray))
                    .padding(start = Dimens.GapSize),
                verticalArrangement = Arrangement.Center
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { handleOK() },
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "OK")
                }

            }
            Spacer(modifier = Modifier.width(Dimens.GapSize))

        }

       BodyHeader("Inspection comment")

       Row(verticalAlignment = Alignment.CenterVertically) {
           InputData(
               text = comment,
               setText = { value: String -> comment = value },
               isInFocus = focusIndex == 1,
               setIsInFocus = {focusIndex = 1},
               isInt = false,
               isFloat = false,
               maxLength = null,
               maxValueInt = null,
               modifier = Modifier.weight(1f),
               placeholder = ""
           )
           VoiceRecognizerButton(onResult = { result -> comment = result })
       }

   }
}
@Composable
fun TestViewBody(selectedTestGroupId: Int,
             selectedTestId: Int?,
             setSelectedTestId : (Int?) -> Unit,
             context: Context,
             identResult: Result.IdentResultN,
             setFirstScanResult: (Result?) -> Unit,
             setErrorMessage: (String) -> Unit,
) {
    val selectedTestGroup = identResult.testGroups.find({item -> item.id == selectedTestGroupId})

    if(selectedTestId != null && selectedTestGroup != null) {
        SelectedTestView(selectedTestId, setSelectedTestId, context,
            identResult, setFirstScanResult, setErrorMessage, selectedTestGroup)
    } else if (selectedTestGroup != null){
        Column(modifier = Modifier.fillMaxWidth()) {
            BodyHeader("Select a characteristic")
            for (i in 0..selectedTestGroup.tests.count() - 1) {
                val test = selectedTestGroup.tests[i]
                val isCorrect =
                    if(test.isOkOnly)
                        test.isOk
                    else if(test.value != null && test.minValue != null && test.maxValue != null)
                        test.value >= test.minValue && test.value <= test.maxValue
                    else null;
                Row(
                    modifier = Modifier.fillMaxWidth().height(w).clickable {
                        setSelectedTestId(test.id)
                     },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.width(w).fillMaxHeight().background((Color.LightGray)),
                        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if(isCorrect == true) {
                            Icon(
                                imageVector = Icons.Outlined.CheckBox,
                                contentDescription = "Success",
                                tint =Color(STANDARD_GREEN_COLOR), // Standard Green color
                                modifier = Modifier.size(34.dp)
                            )
                        } else if(isCorrect == false) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "False",
                                tint = Color.Red,
                                modifier = Modifier.size(34.dp)
                            )
                       }
                    }
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .padding(start = Dimens.GapSize),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = test.name, fontSize = Dimens.TEXT_SIZE_COMMON)
                    }
                    Column(
                        modifier = Modifier.width(w).fillMaxHeight().background((Color.LightGray))
                            .padding(start = Dimens.GapSize),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = (if (test.isOrder) SUM else SAMPLE))
                        if (test.sample != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(text = test.sample)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun TestView(
    identResult: Result.IdentResultN,
    setErrorMessage: (String) -> Unit,
    context: Context,
    selectedTestGroupId: Int,
    selectedTestId: Int?,
    setSelectedTestId: (Int?) -> Unit,
    setFirstScanResult: (Result?) -> Unit
) {
    val Body: @Composable (Boolean, (Int) -> Unit) -> Unit = { isVisible, setHeight ->
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(visible = isVisible) {
                Column(modifier = Modifier.fillMaxWidth().onGloballyPositioned { coords ->
                    setHeight(coords.size.height)
                }) {
                    InfoPanelTest(identResult, selectedTestGroupId, selectedTestId)
                    Spacer(modifier = Modifier.height(9.dp))
                }
            }

            Column(modifier = Modifier.fillMaxWidth().background(Color.White)
                .padding(Dimens.GapSize)) {
                TestViewBody(
                    selectedTestGroupId, selectedTestId, setSelectedTestId, context,
                    identResult,
                    setFirstScanResult, setErrorMessage
                )
            }

        }
    }

    HideOnScroll(Body)

 /*   Column {
        Column {
            InfoPanelTest(identResult, selectedTestGroupId, selectedTestId)
            Spacer(modifier = Modifier.height(9.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .weight(1f)
                .padding(Dimens.GapSize)
        ) {
                TestViewBody(
                    selectedTestGroupId, selectedTestId, setSelectedTestId, context,
                    identResult,
                    setFirstScanResult, setErrorMessage
                )
        }
    }*/
}
