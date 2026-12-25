package com.interviewprep.brokencalc

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// long press ± to open
var showNumberBases by mutableStateOf(false)

@Composable
fun NumberBasesHost(displayText: String) {
    if (showNumberBases) {
        NumberBasesDialog(displayText, onClose = { showNumberBases = false })
    }
}

@Composable
fun NumberBasesDialog(displayText: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val number = displayText.replace(",", "").toLongOrNull()
    var base by remember { mutableStateOf(loadBase()) }
    var extras by remember { mutableStateOf(listOf<String>()) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Number bases") },
        text = {
            Column {
                Row {
                    for (b in allBases) {
                        TextButton(onClick = {
                            base = b
                            saveBase(b)
                        }) {
                            Text(b.title, color = if (b == base) Color(0xFFFF9800) else Color.Gray)
                        }
                    }
                }
                if (number == null) {
                    Text("Only whole numbers work here", color = Color.Red)
                } else {
                    Text(displayText + " in " + base.title, color = Color.Gray)
                    Text(base.convert(number), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text(baseNote(context, base), color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                for (line in extras) {
                    Text(line, fontSize = 18.sp)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = number != null, onClick = { extras = extraLines(number!!) }) {
                Text("More formats")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Close")
            }
        }
    )
}
