package com.example.mykotlinapp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BackHand
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuItem(icon: MenuIIcons, text: String, header: String?, onPress: () -> Unit,
             isBackground: Boolean = false,isBorder: Boolean = false, tint: Color? = null) {
    val filledIcon =
        when (icon) {
            MenuIIcons.HAND -> Icons.Filled.BackHand
            MenuIIcons.DELETE -> Icons.Filled.Delete
            MenuIIcons.TREE -> Icons.Filled.AccountTree
            MenuIIcons.LIST -> Icons.AutoMirrored.Filled.List
            MenuIIcons.RECORD -> Icons.Filled.TableView
            MenuIIcons.BOLT -> Icons.Filled.Bolt
            MenuIIcons.INFO -> Icons.Filled.Info
            MenuIIcons.UNDO -> Icons.AutoMirrored.Filled.Undo
            MenuIIcons.REDO -> Icons.AutoMirrored.Filled.Redo
            MenuIIcons.CHECK ->Icons.Outlined.CheckBox
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
             .then(
                if (isBorder) {
                    Modifier.border(2.dp, Color(BORDER_COLOR))
                } else {
                    Modifier
                }
            ).padding(vertical=5.dp).clickable {
                onPress()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .height(if(isBackground) 100.dp else 60.dp)
                .width(if(isBackground) 100.dp else 60.dp)
                .background(if(isBackground) Color.LightGray  else Color.White),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

                IconButton(onClick = onPress) {
                    Icon(
                        imageVector = filledIcon,
                        contentDescription = text,
                        tint = tint ?: Color.Black,
                        modifier = Modifier.size(36.dp) // Default is 24.dp, 24 * 1.5 = 36.dp
                    )
                }

        }

        Column(modifier = Modifier
            .padding(start = 12.dp)
            .weight(1f)

        ) {
            if (header != null) {
                Text(
                    text = header,
                    color = Color.Black,
                    fontSize = if(isBackground) 30.sp else 20.sp
                )
            }
            Text(
                text = text,
                color = Color.Black,
                fontSize = if(isBackground) 26.sp else 18.sp
            )
        }
    }
}
