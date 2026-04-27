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
import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController



class MainActivity : ComponentActivity() {


    fun hideBottomBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(WindowInsets.Type.navigationBars())
            window.insetsController?.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    val closeApp: () -> Unit = {
        finishAffinity();
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hideBottomBar()

        setContent {
            MyKotlinAppTheme {
                Work(closeApp)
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







