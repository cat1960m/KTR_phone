import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.AddSN
import com.example.mykotlinapp.BORDER_COLOR
import com.example.mykotlinapp.BatchInput
import com.example.mykotlinapp.BodyHeader
import com.example.mykotlinapp.COMPLETED_STATUS
import com.example.mykotlinapp.Dimens
import com.example.mykotlinapp.INSTALLED_STATUS
import com.example.mykotlinapp.IdentMode
import com.example.mykotlinapp.IdentResultBaseBody
import com.example.mykotlinapp.InfoPanel
import com.example.mykotlinapp.LIGHT_LIGHT_GRAY
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.MaterialComponentInfo
import com.example.mykotlinapp.STANDARD_GREEN_COLOR

@Composable
fun ShowCompnent(component: MaterialComponentInfo, installed: Int, isSelected: Boolean) {

    val isFull = installed >= component.countItems;
    val color = if(isFull ) Color(STANDARD_GREEN_COLOR) else  Color.LightGray
    Column(modifier = Modifier.fillMaxWidth() //.padding(vertical=Dimens.GapSize)
        .then(
            if (isSelected) {
                Modifier.border(2.dp, Color(BORDER_COLOR))
            } else {
                Modifier
            }
        ).padding(vertical=5.dp))
    {
        Row(modifier = Modifier.fillMaxWidth().background(color)
            .padding(horizontal = Dimens.GapSize, vertical = 5.dp))
        {
             Text(text = "${installed}/${component.countItems}", fontSize = 18.sp)
             Row(modifier = Modifier.weight(1f),
                 horizontalArrangement = Arrangement.Center,
            ){
                 Text(text="SP",fontSize = 18.sp)
             }
        }
        Row(modifier = Modifier.fillMaxWidth().background(Color(LIGHT_LIGHT_GRAY))
            .padding(horizontal = Dimens.GapSize, vertical = 5.dp))
        {
            Text(text = component.materialDetails)
        }

    }
}

@Composable
fun RegisterComponentBody(
    identResult: Result.IdentResultN,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    setBatchMaterialComponent: (MaterialComponentInfo?) -> Unit

){
    val handleSelect:(MaterialComponentInfo)-> Unit ={ component ->
        if(!component.isBatch) {
            setSelectedMaterialNumber(component.materialNumber)
            setBatchMaterialComponent(null)
        }  else {
            setBatchMaterialComponent(component)
            setSelectedMaterialNumber(null)
        }
    }

    DisposableEffect(Unit) {
        // This runs when the composable ENTERS composition
        setSelectedMaterialNumber(identResult.materialComponentInfoList.find { !it.isBatch }?.materialNumber)

        onDispose {
            // This runs when the composable LEAVES composition
            setSelectedMaterialNumber(null)
        }
    }
    Log.d("----------------iii", "identResult =" + identResult.toString())
     Log.d("----------------iii", identResult.children.count().toString())

    Column(modifier = Modifier.fillMaxWidth())
     {
        BodyHeader(text ="Component overview")

        identResult.materialComponentInfoList.forEach { component ->
            Column(modifier = Modifier.clickable {
                handleSelect(component)
            }) {
                Column {
                    ShowCompnent(
                        component = component,
                        installed = if(component.isBatch)
                                identResult.batches.find{it.materialNumber  == component.materialNumber}?.batchCount ?: 0
                            else
                                identResult.children.filter { it.materialNumber == component.materialNumber }.count(),
                        isSelected = component.materialNumber == selectedMaterialNumber
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                }
            }
        }
    }
}

@Composable
fun RegisterComponent(
    identResult: Result.IdentResultN,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    setBatchMaterialComponent: (MaterialComponentInfo?) -> Unit,
    setFirstScanResult: (Result) -> Unit

) {
    val status = identResult.serialNumber.status ?: identResult.orderResult.orderData.status;
    val isStatusCompleted = status == COMPLETED_STATUS
    val isStatusInstalled = status == INSTALLED_STATUS

    val Body: @Composable (Boolean, (Int) -> Unit) -> Unit = { isVisible, setHeight ->
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(visible = isVisible) {
                Column(modifier = Modifier.fillMaxWidth().onGloballyPositioned { coords ->
                    setHeight(coords.size.height)
                }) {
                    InfoPanel(responseScanData = identResult, setFirstScanResult= setFirstScanResult)
                    Spacer(modifier = Modifier.height(9.dp))
                }
            }

            Column(modifier = Modifier.fillMaxWidth().background(Color.White)
                .padding(Dimens.GapSize)) {
                if ( !isStatusCompleted && !isStatusInstalled) {
                    RegisterComponentBody(
                        identResult = identResult,
                        selectedMaterialNumber = selectedMaterialNumber,
                        setSelectedMaterialNumber = setSelectedMaterialNumber,
                        setBatchMaterialComponent = setBatchMaterialComponent
                    )
                }
            }

        }
    }

    HideOnScroll(Body)

  /*  Column {
        Column {
            InfoPanel(responseScanData = identResult, false, null)
            Spacer(modifier = Modifier.height(9.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .weight(1f)
                .padding(Dimens.GapSize)


        ) {
            if ( !isStatusCompleted && !isStatusInstalled) {
                RegisterComponentBody(
                    identResult = identResult,
                    selectedMaterialNumber = selectedMaterialNumber,
                    setSelectedMaterialNumber = setSelectedMaterialNumber,
                    setBatchMaterialComponent = setBatchMaterialComponent
                )
            }
        }
    }*/

}
