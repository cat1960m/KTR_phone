package com.example.mykotlinapp

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.Dialog
import com.example.mykotlinapp.actions.actionApplySelectedPosition


@Composable

fun SelectItemModal(
    positions: List<Int>,
    onClose: () -> Unit,
    handleSelectPosition: (Int) -> Unit
) {
     val prefix = "Position"


      Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp).fillMaxWidth()
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())


            ) {
              positions.forEach { position ->
                  Column(modifier = Modifier
                      .clickable(onClick = {
                          //onSelect(position)
                          handleSelectPosition(position)
                      })
                      .background(Color.Blue)
                      .fillMaxWidth()
                      .padding(20.dp)
                  )
                  {
                      Text("$prefix ${position.toString()}", color = Color.White)

                  }
                  Spacer(Modifier.height(10.dp))

               }
            }
        }
    }

};