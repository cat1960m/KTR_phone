package com.example.mykotlinapp

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun Scan(onScanFinished: (String) -> Unit, onScanCancelled: () -> Unit) {
    var isScan by remember { mutableStateOf(false) }
    var isRealScan by remember { mutableStateOf(false) }
    var scanText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf("Choose option") }

    val context = LocalContext.current
    
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRealScan = true
        }
    }

    val options = listOf(
        "Order - main positions(10, 20)",
        "Order -child1 position(10)",
        "Order -child2 position(20)",
        "Ident - for main positions 10",
        "Ident - for main positions 20",
        "Ident - for child1 ",
        "Ident - for child2 ",
    )

    val selectText: () -> Unit = {
        if (selectedOption == options[0]) {
            scanText = "order 4501124401  false;\n" +
                    "712205801005 & brake disk WK XO1000XO146X30 painted & 1 & false & 10\n" +
                        " 713000560947  & RADEX N 300 intermediate piece shaft GFK tube LH = 947 mm  &  5  & true\n" +
                        "713005993251  &  Pressure ring Ø325h9 TENIFER Q  ,  S355J2  &  2  & false\n" +
                        ";\n" +
                    "710009900044 &  Sliding plate Ø324×Ø245, DEVA-BM 301  &  2 &  false &  20\n" +
                        "004465210700 &  Sliding plate Ø324×Ø245, DEVA-BM 301 &  1 &  false\n" +
                        "004965170009 &  Clamping disc GEOMET PLUS (external storage) &  5 &  true\n"
         } else if (selectedOption == options[1]) {
            scanText = "order 713005993000  true completed;\n" +
                    "713005993251 &  Pressure ring Ø325h9 TENIFER Q &  2 & false  &  10\n"+
                        "004965170555 &  Clamping disc GEOMET PLUS 1 &  5 &  true\n"
        }  else if (selectedOption == options[2]) {
            scanText = "order 713005993500  true completed;\n" +
                     "004465210700 &  Sliding plate Ø324×Ø245, DEVA-BM 301  &  1  & false & 10\n"+
                        "004965170666 &  Clamping disc GEOMET PLUS 2 &  6 &  true\n"

        } else if (selectedOption == options[3]) {
            scanText = "ident 1100000010"
        } else if (selectedOption == options[4]) {
            scanText = "ident 1100000020"
        } else if (selectedOption == options[5]) {
            scanText = "ident 111111111"
        } else if (selectedOption == options[6]) {
            scanText = "ident 222222222"
        }
    }
    val buttonColors = ButtonDefaults.buttonColors(
        Color(BUTTON_COLOR))

    Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
        Button(onClick = {
            val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                isRealScan = true
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }, colors=buttonColors) {
            Text("Scan")
        }

        Button(onClick = {
            isScan = true
            scanText = ""
        }, colors=buttonColors) {
            Text("Mock")
        }
    }

    if (isRealScan) {
        BarcodeScannerView(
            onBarcodeDetected = { data ->
                isRealScan = false
                onScanFinished(data)
            },
            onClose = {
                isRealScan = false
                onScanCancelled()
            }
        )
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
                }, colors = buttonColors) {
                    Text("OK")
                }
            },
            dismissButton = {
                Button(onClick = {
                    isScan = false
                    scanText = ""
                    onScanCancelled()
                }, colors = buttonColors) {
                    Text("Cancel")
                }
            }
        )
    }
}
