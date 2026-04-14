import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun BottomView(goHome: () -> Unit, onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(70.dp)
        .background(Color.Black).padding(top = 10.dp, start= 10.dp, end=10.dp, bottom = 30.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.ChevronLeft,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp).clickable{onBack()}
        )

        Icon(
            imageVector = Icons.Default.CheckBoxOutlineBlank,
            contentDescription = null,
            modifier = Modifier.size(40.dp).clickable { goHome() },
            tint = Color.White
        )

        Icon(
            imageVector = Icons.Outlined.Circle,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp)
        )

        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search",
            tint = Color.White,
            modifier = Modifier.size(60.dp).graphicsLayer {
                scaleX = -1f   // flips the icon horizontally
            }
        )

    }
}