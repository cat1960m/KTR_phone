package com.example.mykotlinapp


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun HeaderApp(state: IdentMode, onPress: () -> Unit, result: Result?,
              isManual: Boolean, isHome: Boolean, goHome: () -> Unit) {
    val name:String = when(result) {
        is Result.IdentResultN -> when (state) {
            IdentMode.BASE -> "KTR IDENT"
             IdentMode.REGISTER -> "Register build-in components..."
            IdentMode.ADD_SN -> "Client/Supplier SN"
            IdentMode.ADD_C -> "Add Client SN"
            IdentMode.ADD_S -> "Add Supplier SN"
            IdentMode.BATCH -> "Enter batch and quantity"
        }
        is Result.OrderResultN -> if(result.orderData.isProduction) "Production order" else "Order"
        is Result.NewIdentResult -> "KTR IDENT"
        else -> if(isManual) "Manual" else ""
    }

    val isArrow: Boolean = !isHome


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 25.dp)
            .height(60.dp)
            .background(Color(ORANGE)),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderIcon(isArrow = isArrow, onPress = onPress)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = name, fontSize = 25.sp, fontWeight = FontWeight(500))
        }
    }
}
