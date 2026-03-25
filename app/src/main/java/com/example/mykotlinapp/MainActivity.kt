package com.example.mykotlinapp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mykotlinapp.ui.theme.MyKotlinAppTheme
import androidx.compose.ui.unit.dp


class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

          setContent {
            MyKotlinAppTheme {
                Work()
            }

        }
    }

    @Composable
    fun Greet(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Hello $name!",
            modifier = modifier.height(60.dp)
        )
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        MyKotlinAppTheme {
            Greet("Android Preview")

        }
    }

}







