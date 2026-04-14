package com.example.mykotlinapp
import BottomView
import ErrorModal
import ManualPanel
import PanelHome
import actionNewScan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue  // it is needed for remember- important!!
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun Work() {
    var state by remember { mutableStateOf(value = OldIdentMode.BASE) }
    var isManual by remember { mutableStateOf(false) }
    var firstScanResult by remember { mutableStateOf<Result?>(null) }
    var lastOrderResult by remember { mutableStateOf<Result.OrderResultN?>(value = null) }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<InfoMessage?>(null) }
    var scanText by remember { mutableStateOf("") }
    var selectedMaterialNumber by remember { mutableStateOf<String?>(value=null) }


    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isHome = firstScanResult == null && !isManual

    val  goHome = {
        firstScanResult =null
        lastOrderResult = null
        isManual =false
        errorMessage=""
        state=OldIdentMode.BASE
    }

    val goToState = {value: OldIdentMode -> state =value}
    val goToBase = {goToState(OldIdentMode.BASE)}
    val goToRegister = {goToState(OldIdentMode.REGISTER)}
    val goToAddSN ={goToState(OldIdentMode.ADD_SN)}

    val onBack:()->Unit = when(firstScanResult) {
        is Result.IdentResultN -> when (state) {
            OldIdentMode.BASE -> goHome
            OldIdentMode.TEST -> goToBase
            OldIdentMode.REGISTER -> goToBase
            OldIdentMode.ADD_SN -> goToBase
            OldIdentMode.ADD_C -> goToAddSN
            OldIdentMode.ADD_S -> goToAddSN
            OldIdentMode.BATCH -> goToRegister
        }
        is Result.OrderResultN -> goHome
        is Result.NewIdentResult -> goHome
        else -> if(isManual) goHome else ({} as () -> Unit)
    }


    LaunchedEffect(scanText) {
        scope.launch {
            actionNewScan(
                scanText,
                setScanText= {text: String -> scanText =text},
                firstScanResult= firstScanResult,
                setFirstScanResult={result: Result? -> firstScanResult =result},
                setLastOrderResult={result: Result.OrderResultN-> lastOrderResult = result},
                selectedMaterialNumber = selectedMaterialNumber,
                isHome= isHome,
                goHome=goHome,
                setErrorMessage={error:String-> errorMessage =error},
                setInfoMessage= {info: InfoMessage -> infoMessage =info},
                context =context,
            )
        }

    }


    Box(modifier = Modifier.fillMaxSize().fillMaxHeight()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray)
                .padding(top = 20.dp)
        ) {
            HeaderApp(
                state, result = firstScanResult, isManual = isManual, onPress=onBack,
                isHome = isHome, goHome = goHome)

            if (isHome) {
                PanelHome(
                    modifier = Modifier.weight(1f),
                    onSetManual = { isManual = true }
                )
            } else if (firstScanResult != null) {

                Column(modifier = Modifier.weight(1f)) {
                    FirstResultView(
                        firstScanResult = firstScanResult!!,
                        setFirstScanResult = { data -> firstScanResult = data },
                        lastOrderResult = lastOrderResult,
                        setLastOrderResult = { data -> lastOrderResult = data },
                        selectedMaterialNumber = selectedMaterialNumber,
                        setSelectedMaterialNumber = { data -> selectedMaterialNumber = data },
                        state = state,
                        setState = { newState -> state = newState },
                        setErrorMessage = { data -> errorMessage = data },
                        setInfoMessage = { data -> infoMessage = data },
                        goHome = goHome,
                        context = context,
                    )
                }
            } else if (isManual) {
                ManualPanel(modifier = Modifier.weight(1f))
            }

            BottomView(goHome = goHome, onBack = onBack)

            if (errorMessage.isNotEmpty()) {
                ErrorModal(
                    message = errorMessage,
                    onClose = { errorMessage = "" }
                )
            }

            infoMessage?.let {
                InfoModal(
                    info = it.message,
                    header = it.header,
                    onClose = { infoMessage = null }
                )
            }
        }


        Column(modifier = Modifier.fillMaxSize().padding(top= 52.dp, end = Dimens.GapSize),
            horizontalAlignment = androidx.compose.ui.Alignment.End    ) {
            Scan(
                onScanFinished = { data -> scanText = data },
                onScanCancelled = { scanText = "" }
            )
        }
    }

}
