package net.devemperor.dictate.wear

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.wear.compose.material.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val audioRecorder = remember { AudioRecorder(context) }
    var isLoading by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var isTransforming by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf(TextFieldValue("")) }
    val coroutineScope = rememberCoroutineScope()
    var job: Job? by remember { mutableStateOf(null) }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted: Boolean ->
            if (isGranted) {
                audioRecorder.startRecording()
                isRecording = true
            }
        }
    )

    val transformAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted: Boolean ->
            if (isGranted) {
                audioRecorder.startRecording()
                isTransforming = true
            }
        }
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator()
            Button(onClick = {
                job?.cancel()
                isLoading = false
            }) {
                Text("Cancel")
            }
        } else {
            Button(onClick = {
                if (isRecording) {
                    audioRecorder.stopRecording()
                    isRecording = false
                    val apiKey = Preferences.getApiKey(context)
                    if (apiKey.isNullOrEmpty()) {
                        text = TextFieldValue("API key not set")
                        return@Button
                    }
                    isLoading = true
                    job = coroutineScope.launch {
                        val file = File(context.cacheDir, "recording.3gp")
                        val requestFile = RequestBody.create("audio/3gp".toMediaTypeOrNull(), file)
                        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                        try {
                            val response = GroqApiClient.client.createTranscription("Bearer $apiKey", body)
                            text = TextFieldValue(response.text)
                        } catch (e: Exception) {
                            text = TextFieldValue("Error: " + e.message)
                        } finally {
                            isLoading = false
                        }
                    }
                } else {
                    if (ActivityCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        audioRecorder.startRecording()
                        isRecording = true
                    }
                }
            }) {
                Text(if (isRecording) "Stop" else "Record")
            }
        }
        TextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f)
        )
        Button(onClick = {
            if (isTransforming) {
                audioRecorder.stopRecording()
                isTransforming = false
                val apiKey = Preferences.getApiKey(context)
                if (apiKey.isNullOrEmpty()) {
                    text = TextFieldValue("API key not set")
                    return@Button
                }
                isLoading = true
                job = coroutineScope.launch {
                    val file = File(context.cacheDir, "recording.3gp")
                    val requestFile = RequestBody.create("audio/3gp".toMediaTypeOrNull(), file)
                    val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                    try {
                        val transcriptionResponse = GroqApiClient.client.createTranscription("Bearer $apiKey", body)
                        val prompt = transcriptionResponse.text
                        val request = ChatCompletionRequest(
                            messages = listOf(Message("user", "$prompt\n\n${text.text}")),
                            model = "llama3-8b-8192"
                        )
                        val response = GroqApiClient.client.createChatCompletion("Bearer $apiKey", request)
                        text = TextFieldValue(response.choices[0].message.content)
                    } catch (e: Exception) {
                        text = TextFieldValue("Error: " + e.message)
                    } finally {
                        isLoading = false
                    }
                }
            } else {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    transformAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else {
                    audioRecorder.startRecording()
                    isTransforming = true
                }
            }
        }) {
            Text(if (isTransforming) "Stop" else "AI Transform")
        }
        Button(onClick = {
            text = text.copy(selection = TextRange(0, text.text.length))
        }) {
            Text("Select All")
        }
        Button(onClick = {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }) {
            Text("Settings")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MainScreen()
}
