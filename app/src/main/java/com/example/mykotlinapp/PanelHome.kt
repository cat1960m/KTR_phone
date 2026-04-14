import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mykotlinapp.Dimens
import com.example.mykotlinapp.MenuItem
import com.example.mykotlinapp.MenuIIcons
import com.example.mykotlinapp.R

@Composable
fun PanelHome(modifier: Modifier,  onSetManual: ()-> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black),

        verticalArrangement = Arrangement.SpaceAround

    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top= Dimens.GapSize)
                .background(Color.White)
                .weight(1f)
        ) {
            Column(modifier = Modifier
                .fillMaxHeight()
                .background(Color.White)
                .padding(start = 15.dp)
                .weight(1f),
                verticalArrangement = Arrangement.Center,
               // horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Scan a code",
                    fontSize = 30.sp,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row {
                    Text("• ", fontSize = 20.sp)
                    Text("KTR IDENT", fontSize = 25.sp)
                }
                Spacer(modifier = Modifier.height(Dimens.GapSize))
                Row {
                    Text("• ", fontSize = 20.sp)
                    Text("Production order", fontSize = 25.sp)
                }
                Spacer(modifier = Modifier.height(Dimens.GapSize))
                Row {
                    Text("• ", fontSize = 20.sp)
                    Text("Order", fontSize = 25.sp)
                }
                Spacer(modifier = Modifier.height(Dimens.GapSize))
                Row {
                    Text("• ", fontSize = 20.sp)
                    Text("Information label", fontSize = 25.sp)
                }


            }
            Column(modifier = Modifier
                .fillMaxHeight()
                .background(Color.White)
                .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                Image(
                    painter = painterResource(id = R.drawable.ktr_home),
                    contentDescription = "My Image",
                    modifier = Modifier.scale(3f)
                )
            }


        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.GapSize)
                .background(Color.White)
        ) {

            MenuItem(
                header = "Code invalid ?",
                icon = MenuIIcons.HAND,
                text = "Manual input",
                onPress = onSetManual,
                isBackground = true
            )
        }
    }
}