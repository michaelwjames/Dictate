package net.devemperor.dictate.wear

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text

@Composable
fun ImeScreen(
    inputConnectionProvider: () -> android.view.inputmethod.InputConnection?
) {
    val viewModel: ImeViewModel = viewModel()
    val context = LocalContext.current
    val audioRecorder = remember { AudioRecorder(context) }

    val isLoading by viewModel.isLoading.collectAsState()
    val isRecording by viewModel.isRecording.collectAsState()
    val isTransforming by viewModel.isTransforming.collectAsState()

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Chip(
                    onClick = { viewModel.onRecordClick(context, audioRecorder, inputConnectionProvider()) },
                    label = { Text(if (isRecording) "Stop" else "Record") }
                )
            }
            item {
                Chip(
                    onClick = { viewModel.onAiTransformClick(context, audioRecorder, inputConnectionProvider()) },
                    label = { Text(if (isTransforming) "Stop" else "AI Transform") }
                )
            }
            item {
                Chip(
                    onClick = { viewModel.onSelectAllClick(inputConnectionProvider()) },
                    label = { Text("Select All") }
                )
            }
        }
    }
}
