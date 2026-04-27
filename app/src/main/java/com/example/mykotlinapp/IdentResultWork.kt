package com.example.mykotlinapp

import RegisterComponent
import android.content.Context
import androidx.compose.foundation.layout.Column

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue


@Composable
fun IdentResultWork(
    identResult: Result.IdentResultN,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
    context: Context,
    selectedMaterialNumber: String?,
    setSelectedMaterialNumber: (String?) -> Unit,
    setFirstScanResult: (Result?) -> Unit,
    setStateIdent: (IdentMode) -> Unit,
    stateIdent: IdentMode,
    setSelectedTestGroupId: (Int?) -> Unit,
    selectedTestGroupId: Int?,
    selectedTestId: Int?,
    setSelectedTestId : (Int?) -> Unit,
    setIsIdentOverview: (Boolean) -> Unit,
    isIdentOverview: Boolean
) {

    var batchMaterialComponent by remember { mutableStateOf<MaterialComponentInfo?>(null) }
    val listAddSN: List<IdentMode> = listOf(
       IdentMode.ADD_SN, IdentMode.ADD_C, IdentMode.ADD_S);

    Column{
       if(stateIdent == IdentMode.BASE) {
            if(selectedTestGroupId != null) {
                TestView(
                    identResult,
                    setErrorMessage,
                    context,
                    selectedTestGroupId,
                    selectedTestId,
                    setSelectedTestId,
                    setFirstScanResult
                )
            } else {
                   IdentResultBase(
                        changeState=setStateIdent,
                        identResult,
                        setErrorMessage,
                        setInfoMessage,
                        goHome,
                        context,
                        setSelectedTestGroupId,
                        setIsIdentOverview,
                        isIdentOverview,
                        setFirstScanResult
                    )
            }
       } else if(stateIdent == IdentMode.REGISTER) {
           RegisterComponent(
               identResult = identResult,
               selectedMaterialNumber = selectedMaterialNumber,
               setSelectedMaterialNumber = setSelectedMaterialNumber,
               setBatchMaterialComponent = { item ->
                   batchMaterialComponent = item
                   setStateIdent(if (item == null) IdentMode.REGISTER else IdentMode.BATCH)
               },
               setFirstScanResult=setFirstScanResult
           )
       } else if(stateIdent == IdentMode.BATCH) {
           BatchInput(
               context,
               setErrorMessage,
               identResult,
               batchMaterialComponent,
               setStateIdent,
               setFirstScanResult
            )
       } else if (listAddSN.contains(stateIdent)){
          AddSN(
            identResult = identResult,
            changeState = setStateIdent,
            state = stateIdent,
            setErrorMessage = setErrorMessage,
            context = context,
            setFirstScanResult = setFirstScanResult,
            setInfoMessage = setInfoMessage
          )
       }
    }
}
