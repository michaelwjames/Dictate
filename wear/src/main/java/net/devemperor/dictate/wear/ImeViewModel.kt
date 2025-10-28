package net.devemperor.dictate.wear

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.inputmethod.InputConnection
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class ImeViewModel : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording = _isRecording.asStateFlow()

    private val _isTransforming = MutableStateFlow(false)
    val isTransforming = _isTransforming.asStateFlow()

    private var job: Job? = null

    fun onRecordClick(context: Context, audioRecorder: AudioRecorder, inputConnection: InputConnection?) {
        if (_isRecording.value) {
            audioRecorder.stopRecording()
            _isRecording.value = false
            val apiKey = Preferences.getApiKey(context)
            if (apiKey.isNullOrEmpty()) {
                inputConnection?.commitText("API key not set", 1)
                return
            }
            _isLoading.value = true
            job = viewModelScope.launch {
                val file = File(context.cacheDir, "recording.3gp")
                val requestFile = RequestBody.create("audio/3gp".toMediaTypeOrNull(), file)
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                try {
                    val response = GroqApiClient.client.createTranscription("Bearer $apiKey", body)
                    inputConnection?.commitText(response.text, 1)
                } catch (e: Exception) {
                    inputConnection?.commitText("Error: " + e.message, 1)
                } finally {
                    _isLoading.value = false
                }
            }
        } else {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                val intent = Intent(context, PermissionActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } else {
                audioRecorder.startRecording()
                _isRecording.value = true
            }
        }
    }

    fun onAiTransformClick(context: Context, audioRecorder: AudioRecorder, inputConnection: InputConnection?) {
        if (_isTransforming.value) {
            audioRecorder.stopRecording()
            _isTransforming.value = false
            val apiKey = Preferences.getApiKey(context)
            if (apiKey.isNullOrEmpty()) {
                inputConnection?.commitText("API key not set", 1)
                return
            }
            _isLoading.value = true
            job = viewModelScope.launch {
                val file = File(context.cacheDir, "recording.3gp")
                val requestFile = RequestBody.create("audio/3gp".toMediaTypeOrNull(), file)
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                try {
                    val transcriptionResponse = GroqApiClient.client.createTranscription("Bearer $apiKey", body)
                    val prompt = transcriptionResponse.text
                    val text = inputConnection?.getTextBeforeCursor(1000, 0)
                    val request = ChatCompletionRequest(
                        messages = listOf(Message("user", "$prompt\n\n$text")),
                        model = "llama3-8b-8192"
                    )
                    val response = GroqApiClient.client.createChatCompletion("Bearer $apiKey", request)
                    inputConnection?.deleteSurroundingText(1000, 0)
                    inputConnection?.commitText(response.choices[0].message.content, 1)
                } catch (e: Exception) {
                    inputConnection?.commitText("Error: " + e.message, 1)
                } finally {
                    _isLoading.value = false
                }
            }
        } else {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                val intent = Intent(context, PermissionActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } else {
                audioRecorder.startRecording()
                _isTransforming.value = true
            }
        }
    }

    fun onSelectAllClick(inputConnection: InputConnection?) {
        inputConnection?.performContextMenuAction(android.R.id.selectAll)
    }

    fun onCancelClick() {
        job?.cancel()
        _isLoading.value = false
    }
}
