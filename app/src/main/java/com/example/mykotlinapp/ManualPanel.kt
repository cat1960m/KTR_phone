import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import com.example.mykotlinapp.Dimens

@Composable
fun ManualPanel(modifier: Modifier) {
    Column(modifier = modifier
        .fillMaxWidth()
        .background(Color.Black)
        .padding(vertical = Dimens.GapSize)
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(Dimens.GapSize),
        ) {

            Text("Manual")

        }
    }
}

