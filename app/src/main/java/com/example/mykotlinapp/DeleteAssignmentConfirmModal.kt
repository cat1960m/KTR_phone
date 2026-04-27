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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun DeleteConfirmModals(
     onDelete: () -> Unit,
     textMenu: String,
     textModal: String,
     icon: MenuIIcons,

)  {

    var isModalShown by remember { mutableStateOf(false) }

    Column {
        MenuItem(
            text = textMenu,
            onPress = {
                isModalShown = true

            },
            icon =icon,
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
                            .background(Color(LIGHT_LIGHT_GRAY))
                            .padding(Dimens.GapSize)
                    ) {
                        Text(text = "Are you sure?")
                        Spacer(modifier = Modifier.height(Dimens.GapSize))
                        Row(modifier = Modifier
                             .fillMaxWidth()
                            .background(Color(STANDARD_GREEN_COLOR))
                            .padding(horizontal = Dimens.GapSize, vertical = 25.dp)

                            .clickable {

                                onDelete()
                                isModalShown = false
                            },horizontalArrangement = Arrangement.Center) {
                            Text(text = textModal)
                        }
                        Spacer(modifier = Modifier.height(Dimens.GapSize))

                        Row(modifier = Modifier
                             .fillMaxWidth()
                            .background(Color.Red)
                            .padding(horizontal = Dimens.GapSize, vertical = 25.dp)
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
