package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.englishapp.polish.PolishEngine

@Composable
fun SpeakScreen() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<PolishEngine.Result?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "说一句英文", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "先用打字体验 Polish（离线规则改写）。麦克风与逐词发音打分将在下个阶段接入。",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("输入一句英文") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { result = PolishEngine.polish(input) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Polish 一下")
        }

        result?.let { r ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("原句", style = MaterialTheme.typography.labelMedium)
                    Text(r.original)
                    Text("改写", style = MaterialTheme.typography.labelMedium)
                    Text(r.polished, fontWeight = FontWeight.Bold)

                    if (r.changes.isNotEmpty()) {
                        Text("改动说明", style = MaterialTheme.typography.labelMedium)
                        r.changes.forEach { c ->
                            Text("· [${c.type}] ${c.detail}", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        Text("无需改动", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
