package com.example.mykotlinapp
import android.content.Context
import com.example.mykotlinapp.Work
import androidx.compose.foundation.layout.Column
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.mykotlinapp.ui.theme.MyKotlinAppTheme
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue  // it is needed for remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit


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







