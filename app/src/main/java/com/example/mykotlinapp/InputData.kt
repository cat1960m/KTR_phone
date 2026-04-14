package com.example.mykotlinapp

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun InputData(text: String,
              setText: (String) -> Unit,
              isInFocus: Boolean,
              setIsInFocus: (() -> Unit)?,
              isNumber: Boolean,
              maxLength: Int?,
              maxValue: Int?,
              modifier: Modifier,
              placeholder: String = ""
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(isInFocus) {
        if (isInFocus) {
            // Small delay to ensure the focus requester is attached and the UI is ready
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val handleValueChange = { newValue: String ->
        var isError = false
        if (maxLength != null && newValue.length > maxLength) {
            isError = true
        }

        if (isNumber && !newValue.all { it.isDigit() }) {
            isError = true
        }

        if (!isError) {
            if (!isNumber || maxValue == null || newValue.isEmpty() || (newValue.toInt() in 1..maxValue)) {
                setText(newValue)
            } else {
                setText(maxValue.toString())
            }
        }
    }

    Column(modifier = modifier.then(
        if (isInFocus) {
            Modifier.border(2.dp, Color(BORDER_COLOR))
        } else {
            Modifier
        }
    )) {
        TextField(
            value = text,
            onValueChange = { newValue -> handleValueChange(newValue) },
            placeholder = { Text(placeholder, color = Color(0xFFAAAAAA)) },
            keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number)
                    else KeyboardOptions.Default,
            modifier = Modifier.fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        setIsInFocus?.invoke()
                        // Ensure keyboard shows when manually focused too
                        keyboardController?.show()
                    }
                }
        )
    }
}
