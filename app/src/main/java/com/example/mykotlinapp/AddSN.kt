package com.example.mykotlinapp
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AddSN(identResult: Result.IdentResultN,
          state: OldIdentMode,
          changeState: (OldIdentMode) -> Unit,
          context: Context,
          setErrorMessage: (String) -> Unit,
          setFirstScanResult: (Result.IdentResultN) -> Unit,
          setInfoMessage : (InfoMessage?) -> Unit)
{
    val getText = {if(state == OldIdentMode.ADD_S ) identResult.serialNumber.supplierSN ?: ""
        else if(state == OldIdentMode.ADD_C )identResult.serialNumber.customerSN ?: ""
        else ""}
    var text by remember { mutableStateOf(getText()) }
    val scope = rememberCoroutineScope()
    val isFilled = text.trim().isNotEmpty()
    val maxLength = 10

    LaunchedEffect(state) {
        text = getText()
    }

    val handleSendSN = {
        if(isFilled) {
            scope.launch {
                val responseScanData: Result? = actionSendScan(
                    ScanBody.SNBody(
                        value = text,
                        isClient = state == OldIdentMode.ADD_C,
                        serialNumber = identResult.serialNumber.sn
                    ),
                    setErrorMessage = setErrorMessage,
                    context = context,
                )

                if (responseScanData != null) {
                    if (responseScanData is Result.IdentResultN) {
                        setFirstScanResult(responseScanData as Result.IdentResultN)
                        changeState(OldIdentMode.ADD_SN)
                        setInfoMessage(InfoMessage(message="Result was saved"))
                    } else {
                        setErrorMessage(INCORRECT_DATA)
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
      if(state == OldIdentMode.ADD_SN) {
          BodyHeader()

          MenuItem(
              text = "Add Client SN",
              onPress = { changeState(OldIdentMode.ADD_C) },
              header = null,
              icon = if(identResult.serialNumber.customerSN != null ) MenuIIcons.CHECK else MenuIIcons.RECORD,
              tint = if(identResult.serialNumber.customerSN != null ) Color(0xFF4CAF50) else null
          )
          MenuItem(
              text = "Add Supplier SN",
              onPress = { changeState(OldIdentMode.ADD_S) },
              header = null,
              icon = if(identResult.serialNumber.supplierSN != null ) MenuIIcons.CHECK else MenuIIcons.RECORD,
              tint = if(identResult.serialNumber.supplierSN != null ) Color(0xFF4CAF50) else null
          )
      } else{
          BodyHeader("Please enter ${if(state == OldIdentMode.ADD_C) "customer" else "supplier"} serial number")
          Row(modifier = Modifier.fillMaxWidth().padding(Dimens.GapSize).height(58.dp),
              verticalAlignment = Alignment.CenterVertically){
              Column(modifier = Modifier.weight(1f)) {
                  InputData(
                      text = text,
                      setText = { value: String -> text = value },
                      isInFocus = true,
                      setIsInFocus = null,
                      isNumber = true,
                      maxLength = maxLength,
                      maxValue = null,
                      modifier = Modifier.fillMaxWidth()
                  )
              }

              Spacer(modifier = Modifier.width(Dimens.GapSize))

              Column(modifier = Modifier.fillMaxHeight()
                  .clickable {handleSendSN()}.width(50.dp)
                  .background(Color(0xFFDDDDDD)),
                  verticalArrangement = Arrangement.Center,
                  horizontalAlignment = Alignment.CenterHorizontally
              ) {
                  Text(text="OK", modifier=Modifier.padding(5.dp), fontSize = 16.sp,
                      fontWeight = FontWeight.Bold, color = if(!isFilled) Color.Gray else Color.Black)

              }

          }
      }


    }
}