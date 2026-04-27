
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue  // it is needed for remember- important!!

@Composable
fun HideOnScroll(
    content: @Composable (Boolean, (Int) -> Unit) -> Unit
) {
    val scrollState = rememberScrollState()
    var previousScroll by remember { mutableStateOf(0) }
    var isVisible by remember { mutableStateOf(true) }
    var height by remember { mutableStateOf(0) }
    var maxScrollHeight by remember { mutableStateOf<Int?>(null) }


    LaunchedEffect(scrollState.maxValue) {
        if(maxScrollHeight  == null)
            maxScrollHeight = scrollState.maxValue;
    }

    LaunchedEffect(scrollState.value) {
        val current = scrollState.value
        isVisible = current <=  previousScroll  // scrolling up → show
        previousScroll = current

        maxScrollHeight?.let {
            if (it>0 && previousScroll >= it - height) {
                previousScroll = it - height
                isVisible = false;
            }
        }
       // Log.d("----------------scroll", current.toString())
    }
    Column {
    //    Text(text="${scrollState.value} , ${previousScroll}, ${isVisible}, ${maxScrollHeight}, ${height}", fontSize = 25.sp, color=androidx.compose.ui.graphics.Color.White)

        Column(modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)) {
            content(isVisible, { newHeight -> height = newHeight })
        }
    }

}