package com.example.mykotlinapp
import HideOnScroll
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mykotlinapp.actions.actionDeleteSN
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onGloballyPositioned


@Composable
fun IdentResultBaseBody(
    changeState: (IdentMode) -> Unit,
    identResult: Result.IdentResultN,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
    context: Context,
    setSelectedTestGroupId: (Int?) -> Unit,
    setIsIdentOverview: (Boolean) -> Unit

) {
    val status = identResult.serialNumber.status ?: identResult.orderResult.orderData.status;

    val isStatusCompleted = status == COMPLETED_STATUS
    val isStatusInstalled = status == INSTALLED_STATUS

    val scope = rememberCoroutineScope()

    val handleDelete : ( Boolean, String) -> Unit = {isAssigned, text ->
        scope.launch {
            actionDeleteSN(
                firstScanResult = identResult,
                context = context,
                onDelete = {
                    setInfoMessage(InfoMessage(message=text))
                    goHome()
                },
                setErrorMessage = setErrorMessage,
                isAssigned = isAssigned
            )

        }
    }

    val tesrGroupMain = identResult.testGroups.find { it.isMain }

    Column(modifier = Modifier.fillMaxWidth())
    {
        BodyHeader()
        if(isStatusCompleted) {
                MenuItem(
                    text = "Installation in assembly",
                    header = null,
                    onPress = { },
                    icon = MenuIIcons.REDO,
                    isBorder = true
                )
         }else if(isStatusInstalled) {
                DeleteConfirmModals(
                    textMenu= "Deinstall",
                    textModal="DEINSTALL",
                    onDelete = {handleDelete(false, "Deinstalled")},
                    icon= MenuIIcons.UNDO
                )
         } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                 MenuItem(
                    header = "Prod.-accomp. insp.",
                    text = tesrGroupMain?.name ?: "",
                    onPress = { setSelectedTestGroupId(tesrGroupMain?.id)},
                    icon = MenuIIcons.LIST
                )
                for(j in 1..identResult.testGroups.count() - 1) {
                    Row(modifier = Modifier.fillMaxWidth().padding(start = 100.dp)) {
                        Column(modifier = Modifier.fillMaxWidth().background(Color.LightGray).padding(5.dp)
                            .clickable{
                                  setSelectedTestGroupId(identResult.testGroups[j].id)
                            }
                        ){
                            Text(text = identResult.testGroups[j].name)
                        }
                    }
                    Spacer(modifier = Modifier.padding(5.dp))
                }

                MenuItem(
                    header = "Register build-in",
                    text = "components / batch",
                    onPress = { changeState(IdentMode.REGISTER )},
                    icon = MenuIIcons.TREE
                )

                MenuItem(
                    text = "Add Client-/Supplier- SN",
                    onPress = { changeState(IdentMode.ADD_SN )},
                    header = null,
                    icon = MenuIIcons.RECORD
                )

                DeleteConfirmModals(
                    textMenu= "Delete assignment",
                    textModal="DELETE ASSIGNMENT",
                    onDelete = {handleDelete(true, "Assignment deleted")},
                    icon= MenuIIcons.DELETE
                )


            }
        }

        MenuItem(
            text = "Serial number overview",
            onPress = { setIsIdentOverview(true)},
            header = null,
            icon = MenuIIcons.INFO
        )
    }
}



@Composable
fun IdentResultBase(
    changeState: (IdentMode) -> Unit,
        identResult: Result.IdentResultN,
        setErrorMessage: (String) -> Unit,
        setInfoMessage : (InfoMessage?) -> Unit,
        goHome: () -> Unit,
        context: Context,
        setSelectedTestGroupId: (Int?) -> Unit,
        setIsIdentOverview: (Boolean) -> Unit,
        isIdentOverview: Boolean,
        setFirstScanResult: (Result?) -> Unit
) {

    val Body: @Composable (Boolean, (Int) -> Unit) -> Unit = { isVisible, setHeight ->
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(visible = isVisible) {
                 Column(modifier = Modifier.fillMaxWidth().onGloballyPositioned { coords ->
                    setHeight(coords.size.height)
                }) {
                        InfoPanel(responseScanData = identResult, setFirstScanResult=setFirstScanResult)
                        Spacer(modifier = Modifier.height(9.dp))
                 }
            }

            Column(modifier = Modifier.fillMaxWidth().background(Color.White)
                 .padding(Dimens.GapSize)) {
                    IdentResultBaseBody(
                        changeState,
                        identResult,
                        setErrorMessage,
                        setInfoMessage,
                        goHome,
                        context,
                        setSelectedTestGroupId,
                        setIsIdentOverview
                    )
            }

        }
    }
    if(isIdentOverview) {
        InfoPanel(responseScanData = identResult, setErrorMessage = setErrorMessage,
            isIdentOverview = true, context = context, setFirstScanResult = setFirstScanResult,
            setIsIdentOverview = setIsIdentOverview)
    } else {
       HideOnScroll(Body)
    }
}
