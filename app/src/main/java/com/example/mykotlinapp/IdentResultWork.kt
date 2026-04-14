package com.example.mykotlinapp

import IdentResultBase
import RegisterComponent
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp


@Composable
fun IdentResultWork(
    modifier: Modifier,
    identResult: Result.IdentResultN,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
    context: Context,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    setFirstScanResult: (Result?) -> Unit,
    setState: (OldIdentMode) -> Unit,
    state: OldIdentMode
) {
    var batchMaterialComponent by remember { mutableStateOf<MaterialComponentInfo?>(null) }
    val status = identResult.serialNumber.status ?: identResult.orderResult.orderData.status;
    val isStatusCompleted = status == COMPLETED_STATUS
    val isStatusInstalled = status == INSTALLED_STATUS


    val handleBatchChanged={newIdentResult: Result.IdentResultN ->
        setState(OldIdentMode.REGISTER)
        setFirstScanResult(newIdentResult)
    }

    val listAddSN: List<OldIdentMode> = listOf(
       OldIdentMode.ADD_SN, OldIdentMode.ADD_C, OldIdentMode.ADD_S);


    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(bottom = Dimens.GapSize)
        ) {
            InfoPanel(responseScanData = identResult)

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .weight(1f)
                    .padding(Dimens.GapSize)
            ) {
                if(state == OldIdentMode.BASE) {
                    IdentResultBase(
                        changeState=setState,
                        identResult,
                        setErrorMessage,
                        setInfoMessage ,
                        goHome,
                        context,
                    )
                }

                if(state == OldIdentMode.REGISTER && !isStatusCompleted && !isStatusInstalled){
                    RegisterComponent(
                        identResult= identResult,
                        selectedMaterialNumber =selectedMaterialNumber,
                        setSelectedMaterialNumber=setSelectedMaterialNumber,
                        setBatchMaterialComponent={item ->
                            batchMaterialComponent = item
                            setState(if(item == null) OldIdentMode.REGISTER else OldIdentMode.BATCH)
                        }
                    )
                }

                if(state==OldIdentMode.BATCH) {
                    batchMaterialComponent?.let {
                        BatchInput(
                            materialNumber = it.materialNumber ?: "",
                            identResult.serialNumber.sn,
                            context=context,
                            setErrorMessage=setErrorMessage,
                            identResult = identResult,
                            onBatchChanged = handleBatchChanged,
                            maxValue = it.countItems
                        )
                    }

                }

                if(listAddSN.contains(state) ){
                    AddSN(
                        identResult= identResult,
                        changeState = setState,
                        state= state,
                        setErrorMessage=setErrorMessage,
                        context=context,
                        setFirstScanResult=setFirstScanResult,
                        setInfoMessage = setInfoMessage
                    )
                }
            }
        }
    }
}
