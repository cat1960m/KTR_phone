import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue  // it is needed for remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContentProviderCompat.requireContext
import kotlinx.coroutines.launch

@Composable
fun Scan(onScanFinished: (String ) -> Unit, onScanCancelled: () -> Unit){
    var isScan by remember { mutableStateOf(false) }
    var scanText by remember { mutableStateOf("") }


    Button(onClick = {
        isScan = true
        scanText = ""

    }) {
        Text("Send Scan")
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
                TextField(
                    value = scanText,
                    onValueChange = { scanText = it },
                    placeholder = { Text("Type here…") },
                    singleLine = false,
                )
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