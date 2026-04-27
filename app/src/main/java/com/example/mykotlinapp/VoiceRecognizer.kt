package com.example.mykotlinapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

@Composable
fun VoiceRecognizerButton(
    onResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var showMockDialog by remember { mutableStateOf(false) }
    
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    val recognitionListener = remember {
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() { isListening = true }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { 
                isListening = false
                if (error != SpeechRecognizer.ERROR_NO_MATCH) {
                    Log.e("Speech", "Error: $error")
                    val msg = when(error) {
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_AUDIO -> "Mic error"
                        else -> "Speech error: $error"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    onResult(matches[0])
                }
                isListening = false
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    val startListening = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        speechRecognizer?.startListening(intent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) startListening()
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(recognitionListener)
        onDispose { speechRecognizer?.destroy() }
    }

    val buttonColors = ButtonDefaults.buttonColors(
        Color(BUTTON_COLOR))

    Box(modifier = modifier.pointerInput(Unit) {
        detectTapGestures(
            onLongPress = { showMockDialog = true },
            onTap = {
                if (speechRecognizer == null) {
                    Toast.makeText(context, "Voice not available", Toast.LENGTH_SHORT).show()
                    return@detectTapGestures
                }
                if (!isListening) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        startListening()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                } else {
                    speechRecognizer.stopListening()
                    isListening = false
                }
            }
        )
    }) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "Speak",
            tint = if (isListening) Color.Red else Color.Gray,
            modifier = Modifier.size(30.dp)
        )
    }

    if (showMockDialog) {
        var mockText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMockDialog = false },
            title = { Text("Mock Voice Input") },
            text = {
                TextField(value = mockText, onValueChange = { mockText = it })
            },
            confirmButton = {
                Button(onClick = {
                    onResult(mockText)
                    showMockDialog = false
                },  colors=buttonColors) { Text("OK") }
            }
        )
    }
}
