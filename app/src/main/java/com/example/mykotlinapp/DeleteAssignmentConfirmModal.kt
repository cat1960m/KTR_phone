package com.example.mykotlinapp

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.window.Dialog
import com.example.mykotlinapp.actions.actionDeleteSNAssignment



@Composable
fun DeleteAssignmentConfirmModals(
    setErrorMessage: (String) -> Unit,
    goHome: () -> Unit,
    firstScanResult: Result?,
    setInfoMessage: (InfoMessage?) -> Unit,
    context: Context
)  {

    var isModalShown by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope();

    val handleDeleteAssignment : () -> Unit = {
        scope.launch {
            actionDeleteSNAssignment(
                firstScanResult = firstScanResult,
                context = context,
                onDelete = {
                    setInfoMessage(InfoMessage(message="Assignment deleted"))
                    goHome()
                 },
                setErrorMessage = setErrorMessage
            )

        }
    };

    Column() {
        MenuItem(
            text = "Delete assignment",
            onPress = {
                isModalShown = true

            },
            icon = MenuIIcons.DELETE,
            header = null

        )
          if (isModalShown) {
            Dialog(onDismissRequest = {isModalShown = false}) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                             .fillMaxWidth()
                            .background(Color(0x00EEEEEE))
                            .padding(10.dp)
                    ) {
                        Text(text = "Are you sure?")
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier
                             .fillMaxWidth()
                            .background(Color.Green)
                            .padding(horizontal = 10.dp, vertical = 25.dp)

                            .clickable {

                                handleDeleteAssignment()
                                isModalShown = false
                            },horizontalArrangement = Arrangement.Center) {
                            Text(text = "DELETE ASSIGNMENT")
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier
                             .fillMaxWidth()
                            .background(Color.Red)
                            .padding(horizontal = 10.dp, vertical = 25.dp)
                            .clickable {
                                isModalShown = false
                            }, horizontalArrangement = Arrangement.Center){
                            Text(text = "CANCEL")
                        }

                    }


                }
            }
        }
    }
}
