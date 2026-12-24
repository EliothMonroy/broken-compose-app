package com.interviewprep.brokencalc

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// long press M− to open
var showCloudSync by mutableStateOf(false)

@Composable
fun CloudSyncHost() {
    if (showCloudSync) {
        CloudSyncDialog(viewModel(), onClose = { showCloudSync = false })
    }
}

@Composable
fun CloudSyncDialog(vm: CloudSyncViewModel, onClose: () -> Unit) {
    val state by vm.state.collectAsState()
    val serverMode by CloudServer.mode.collectAsState()

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Cloud sync") },
        text = {
            Column {
                if (state.signedIn) {
                    TextButton(enabled = !state.isLoading, onClick = { vm.upload() }) {
                        Text("Upload history")
                    }
                    TextButton(enabled = !state.isLoading, onClick = { vm.download() }) {
                        Text("Download")
                    }
                    TextButton(enabled = !state.isLoading, onClick = { vm.checkAccount() }) {
                        Text("Check account")
                    }
                    TextButton(enabled = !state.isLoading, onClick = { vm.signOut() }) {
                        Text("Sign out")
                    }
                } else {
                    TextButton(enabled = !state.isLoading, onClick = { vm.signIn() }) {
                        Text("Sign in as demo")
                    }
                }

                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp), color = Color(0xFFFF9800))
                }
                if (state.error != null) {
                    Text(state.error!!, color = Color.Red)
                }
                if (state.message != null) {
                    Text(state.message!!, fontSize = 18.sp)
                }
                if (state.serverEntries != null) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        for (entry in state.serverEntries!!) {
                            Text(entry, color = Color.Gray)
                        }
                    }
                }

                // for testing, remove before release
                Text("Pretend the server is:", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (mode in ServerMode.entries) {
                        TextButton(onClick = { CloudServer.setMode(mode) }) {
                            Text(mode.label, color = if (mode == serverMode) Color(0xFFFF9800) else Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Close")
            }
        }
    )
}
