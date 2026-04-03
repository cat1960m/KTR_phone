package com.example.mykotlinapp

import BodyHeader
import RegisterComponent
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OldIdentWork(
    modifier: Modifier,
    identResult: Result.IdentResult,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
     context: Context,
    selectedMaterials: String?,
    setSelectedMaterials: (String?) -> Unit
) {
    var state by remember { mutableStateOf(value = OldIdentMode.BASE) }

    val headerText = when (state) {
        OldIdentMode.BASE -> "KTR IDENT"
        OldIdentMode.TEST -> "KTR TEST"
        OldIdentMode.REGISTER -> "Register build-in components..."
        OldIdentMode.ADD_SN -> "Client/Supplier SN"
    }

    val status = identResult.orderResult.orderDB.status;
    val isStatusCompleted = status === "completed"


    Column(modifier = modifier.fillMaxWidth()) {

        Header(name = headerText, isArrow = true, onPress = {
            if(state == OldIdentMode.BASE)
                goHome()
            else
                state = OldIdentMode.BASE
        })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(bottom = 10.dp)
        ) {
            InfoPanel(responseScanData = identResult)

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .weight(1f)
                    .padding(10.dp)
            ) {
                if(isStatusCompleted) {
                    Column {
                        BodyHeader()
                        MenuItem(
                            text = "Installation in assembly",
                            header = null,
                            onPress = { state = OldIdentMode.TEST },
                            icon = MenuIIcons.LIST
                        )
                    }
                }
                if(state == OldIdentMode.REGISTER && !isStatusCompleted){
                    RegisterComponent(
                        identResult= identResult,
                        setErrorMessage=setErrorMessage,
                        setInfoMessage =setInfoMessage,
                        context=context,
                        selectedMaterials=selectedMaterials,
                        setSelectedMaterials=setSelectedMaterials
                    )
                }

                if(state == OldIdentMode.BASE && !isStatusCompleted) {
                    Column {
                        BodyHeader()

                        MenuItem(
                            header = "Prod.-accomp. insp.",
                            text = "Dyn. WUch. >",
                            onPress = { state = OldIdentMode.TEST },
                            icon = MenuIIcons.LIST
                        )

                        MenuItem(
                            header = "Register build-in",
                            text = "components / batch",
                            onPress = { state = OldIdentMode.REGISTER },
                            icon = MenuIIcons.TREE
                        )

                        MenuItem(
                            text = "Add Client-/Supplier- SN",
                            onPress = { state = OldIdentMode.ADD_SN },
                            header = null,
                            icon = MenuIIcons.RECORD
                        )

                        DeleteAssignmentConfirmModals(
                            setErrorMessage = setErrorMessage,
                            goHome = goHome,
                            firstScanResult = identResult,
                            setInfoMessage = setInfoMessage,
                            context = context
                        )
                    }
                }
            }
        }
    }
}
