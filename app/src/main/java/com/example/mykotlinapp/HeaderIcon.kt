package com.example.mykotlinapp

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable

@Composable
fun HeaderIcon(isArrow: Boolean, onPress: () -> Unit) {
    IconButton(onClick = onPress) {
        Icon(
            imageVector = if(!isArrow ) Icons.Filled.Menu else Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = if(!isArrow )""  else "Go Back"
        )
    }
}
