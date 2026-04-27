package com.example.mykotlinapp
import BottomView
import ErrorModal

import PanelHome
import actionNewScan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat.finishAffinity
import kotlinx.coroutines.launch

@Composable
fun Work(closeApp: () -> Unit) {
    var scanText by remember { mutableStateOf("") }
    var firstScanResult by remember { mutableStateOf<Result?>(null) }
    var lastOrderResult by remember { mutableStateOf<Result.OrderResultN?>(value = null) }

    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<InfoMessage?>(null) }

    var selectedMaterialNumber by remember { mutableStateOf<String?>(value=null) }
    var selectedTestGroupId by remember { mutableStateOf<Int?>(null) }
    var selectedTestId by remember { mutableStateOf<Int?>(null) }
    var stateIdent by remember { mutableStateOf(value = IdentMode.BASE) }
    var isIdentOverview by remember { mutableStateOf<Boolean>(false) }

    var isOrderOverview by remember { mutableStateOf<Boolean>(false) }
    var isManual by remember { mutableStateOf(false) }
    var isMenuShown by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()


    val context = LocalContext.current
    val isHome = firstScanResult == null && !isManual

    val goToBase: () -> Unit = {
        selectedTestGroupId = null
        selectedMaterialNumber = null
        selectedTestId = null
        stateIdent = IdentMode.BASE
    }
    val  goHome: () -> Unit = {
        firstScanResult =null
        lastOrderResult = null
        isManual =false
        isOrderOverview = false
        errorMessage=""
        goToBase()
    }

    val goToAddSN : () -> Unit = {stateIdent =IdentMode.ADD_SN}

    val onBack:()->Unit = {
        if(isHome) {
           isMenuShown = true;
        } else {
            when (firstScanResult) {
                is Result.IdentResultN -> when (stateIdent) {
                    IdentMode.BASE -> {
                        if (selectedTestId != null) {
                            selectedTestId = null
                        } else if (selectedTestGroupId != null) {
                            selectedTestGroupId = null
                        } else if (isIdentOverview) {
                            isIdentOverview = false
                        } else {
                            goHome()
                        }
                    }

                    IdentMode.REGISTER -> goToBase()
                    IdentMode.ADD_SN -> goToBase()
                    IdentMode.ADD_C -> goToAddSN()
                    IdentMode.ADD_S -> goToAddSN()
                    IdentMode.BATCH -> {
                        stateIdent = IdentMode.REGISTER
                    }
                }

                is Result.OrderResultN -> {
                    if (isOrderOverview) {
                        isOrderOverview = false
                    } else {
                        goHome()
                    }
                }

                is Result.NewIdentResult -> goHome()
                else -> if (isManual) goHome()
            }
        }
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

    val isScanButtonsShown = isHome || firstScanResult is Result.NewIdentResult ||
            (firstScanResult is Result.OrderResultN && !isOrderOverview)|| (
            (firstScanResult is Result.IdentResultN && !isIdentOverview &&
                (stateIdent == IdentMode.REGISTER
                    || (firstScanResult as Result.IdentResultN).serialNumber.status == COMPLETED_STATUS)) )

    Box(modifier = Modifier.fillMaxSize().fillMaxHeight()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray)
                .padding(top = 20.dp)
        ) {
            HeaderApp(
                stateIdent, result = firstScanResult, isManual = isManual, onPress=onBack,
                isHome = isHome, goHome = goHome)

            if (isHome) {
                PanelHome(
                    modifier = Modifier.weight(1f),
                    onSetManual = { isManual = true }
                )
            } else if (firstScanResult != null) {
               Column(modifier = Modifier.weight(1f).background(Color.White)) {
                    FirstResultView(
                        firstScanResult = firstScanResult!!,
                        setFirstScanResult = { data -> firstScanResult = data },
                        lastOrderResult = lastOrderResult,
                        clearLastOrderResult = { lastOrderResult = null },
                        selectedMaterialNumber = selectedMaterialNumber,
                        setSelectedMaterialNumber = { data -> selectedMaterialNumber = data },
                        setSelectedTestGroupId = { data -> selectedTestGroupId = data },
                        setStateIdent = { newState -> stateIdent = newState },
                        setErrorMessage = { data -> errorMessage = data },
                        setInfoMessage = { data -> infoMessage = data },
                        stateIdent = stateIdent,
                        goHome = goHome,
                        context = context,
                        selectedTestGroupId = selectedTestGroupId,
                        selectedTestId = selectedTestId,
                        setSelectedTestId = { data -> selectedTestId = data },
                        isOrderOverview= isOrderOverview,
                        setIsOrderOverview= {data -> isOrderOverview = data},
                        setIsIdentOverview= {data -> isIdentOverview = data},
                        isIdentOverview= isIdentOverview
                    )
                }
            } else if (isManual) {
                ManualPanel(modifier = Modifier.weight(1f), setErrorMessage = { data -> errorMessage = data },
                    setFirstScanResult = { data -> firstScanResult = data }, context = context)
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
        if(isScanButtonsShown) {
            Column(
                modifier = Modifier.fillMaxSize().padding(bottom = 80.dp, end = Dimens.GapSize),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
                horizontalAlignment = androidx.compose.ui.Alignment.End
            ) {
                Scan(
                    onScanFinished = { data -> scanText = data },
                    onScanCancelled = { scanText = "" }
                )
            }
        }
        if(isMenuShown) {
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 140.dp, start = 30.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top,
                horizontalAlignment = androidx.compose.ui.Alignment.Start
            ) {
                DropdownMenu(
                    expanded = isMenuShown,
                    onDismissRequest = { isMenuShown = false }
                ) {
                    listOf("Exit").forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption, fontSize = 25.sp, fontWeight = FontWeight.Bold) },
                            onClick = {
                                isMenuShown = false
                                closeApp()
                            }
                        )
                    }
                }
            }
        }
    }

}
