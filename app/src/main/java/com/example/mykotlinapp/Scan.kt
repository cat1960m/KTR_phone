package com.example.mykotlinapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun Scan(onScanFinished: (String) -> Unit, onScanCancelled: () -> Unit) {
    var isScan by remember { mutableStateOf(false) }
    var scanText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf("Choose option") }

    val options = listOf(
        "Order - 2 positions",
        "Order -1 position",
        "Ident - 2 positions",
        "Ident - 1 positions"
    )

    val selectText: () -> Unit = {
         if(   selectedOption == options[0] ) {
             scanText = "order 111-or  true;\n" +
                     "111-mn, 111-mn  description , 1, false, 10\n" +
                     " 111-1, 111-1 description child1, 2, false\n" +
                     "111-2, 111-2 description child1, 2, true\n" +
                     "111-3, 111-3 description child1, 3,false\n" +
                     ";\n" +
                     "222-mn, 222-mn  description , 1, false, 20\n" +
                     " 222-1, 222-1 description child1, 4, false\n" +
                     "222-2, 222-2 description child1, 5, true\n" +
                     "222-3, 222-3 description child1, 6,false"
         } else if(selectedOption == options[1] ){
              scanText = "order 222-3-or  true completed;\n" +
                    "222-3, 222-3 description , 4, false, 10\n" +
                    "vvv, vvv description, 2, false"
         } else if(selectedOption == options[2] ){
              scanText = "ident 20"
         } else if(selectedOption == options[3] ){
              scanText = "ident 222-3"
         }

        selectedOption= "Choose option"

    }

    Button(onClick = {
        isScan = true
        scanText = ""
    }) {
        Text("Scan")
    }

    if (isScan) {
        AlertDialog(
            onDismissRequest = {
                isScan = false
                scanText = ""
                onScanCancelled()
            },
            title = { Text("Enter scan code") },
            text = {
                Column {
                    Box {
                        Text(
                            text = selectedOption,
                            modifier = Modifier
                                .clickable { expanded = true }
                                .padding(bottom = 8.dp)
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            options.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        selectedOption = selectionOption
                                        expanded = false
                                        selectText()
                                    }
                                )
                            }
                        }
                    }

                    TextField(
                        value = scanText,
                        onValueChange = { scanText = it },
                        placeholder = { Text("Type here…") },
                        singleLine = false,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    isScan = false
                    onScanFinished(scanText)
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                Button(onClick = {
                    isScan = false
                    scanText = ""
                    onScanCancelled()
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
