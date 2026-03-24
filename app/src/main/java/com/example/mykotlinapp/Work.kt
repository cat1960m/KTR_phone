package com.example.mykotlinapp
import ErrorModal
import ManualPanel
import PanelHome
import Scan
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue  // it is needed for remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.example.mykotlinapp.actions.actionLogin
import com.example.mykotlinapp.actions.actionSendScan
import kotlinx.coroutines.launch

@Composable
fun Work() {
    //var scanned by remember { mutableStateOf(false) }
    //var isScanning by remember { mutableStateOf(false) }

    var isManual by remember { mutableStateOf(false) }
    var firstScanResult by remember { mutableStateOf<Result?>(null) }
    var scanLastData by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<InfoMessage?>(null) }
    val isHome = firstScanResult == null && !isManual
    var scanText by remember { mutableStateOf("") }
    val context = LocalContext.current



    val scope = rememberCoroutineScope()

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    LaunchedEffect(scanText) {
        if(scanText.isNotEmpty()) {
            if (isHome) {
                scope.launch {
                    var token = prefs.getString("token", null)
                    if (token == null) {
                        val res = actionLogin(context)
                        token = res
                     }

                    val scaBody = ScanBody(
                        data = scanText,
                        currentOrderNumber = null,
                        newIdentResult = null,
                        position = DEFAULT_POSITION,
                     )

                    scope.launch {
                        val responseScanData: Result? = actionSendScan(
                            scaBody,
                            { data: String -> errorMessage = data },
                            context
                        )

                        if (responseScanData != null) {
                            firstScanResult = responseScanData

                        } else {
                            prefs.edit { putString("token", null) }
                            actionLogin(context)
                        }
                    }
                }
            } else if (firstScanResult != null) {
                scanLastData = scanText
            }
        }
    }

    val  goHome = {
        firstScanResult =null
        isManual =false
        scanLastData= ""
        errorMessage=""
        scanText = ""
    }



    val firstOrderResult = getOrderResult(firstScanResult)

    var headerText = if(isManual ) "Manual" else ""

    if (firstScanResult != null) {
        headerText = if(firstOrderResult != null) "Order" else "KTR IDENT"
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.LightGray)
            .padding(top = 20.dp)
        ) {
        Header(name = headerText, isArrow = !isHome, onPress = goHome)

        if (isHome) {
            PanelHome(modifier = Modifier.weight(1f),
                text="$scanText , ${firstScanResult.toString()}",
                onSetManual = {isManual = true}
            )
        }

        if (firstScanResult != null) {
            AssignNewIdentToOrderPanel(
                modifier = Modifier.weight(1f),
                firstScanResult = firstScanResult!!,
                scanLastData = scanLastData,
                setErrorMessage = { data -> errorMessage = data },
                setFirstScanResult = { data -> firstScanResult = data },
                setInfoMessage={data: InfoMessage? -> infoMessage =data},
                goHome = goHome,
                clearScanLastData = { scanLastData = "" },
                context = context
            )
         }
        if (isManual ){
            ManualPanel(modifier = Modifier.weight(1f))
        }

        Scan(onScanFinished = { data -> scanText = data})

        if(errorMessage.isNotEmpty()){

            ErrorModal(
                message=errorMessage,
                onClose={errorMessage =""}
            )
        }
        infoMessage?.let {
            InfoModal(
                info= it.message,
                header= it.header,
                onClose={infoMessage = null}
            )
        }
    }

}
