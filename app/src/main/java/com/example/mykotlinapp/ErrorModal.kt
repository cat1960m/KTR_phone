import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mykotlinapp.BUTTON_COLOR
import com.example.mykotlinapp.LIGTH_LIGHT_RED

@Composable
fun ErrorModal(
    onClose: () ->Unit,
    message: String,
) {
    val buttonColors = ButtonDefaults.buttonColors(
        Color(BUTTON_COLOR))
    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Color(LIGTH_LIGHT_RED))
                    .padding(20.dp).fillMaxWidth()
                    .clickable {
                        onClose()
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                Text(text = "Error",fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = message, color = Color.Black)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onClose, colors=buttonColors) {
                    Text(text = "OK")
                }
            }
        }
    }

}