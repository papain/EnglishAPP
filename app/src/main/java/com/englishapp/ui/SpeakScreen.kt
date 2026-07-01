package com.englishapp.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.englishapp.polish.PolishEngine
import com.englishapp.speech.SpeechEngine

@Composable
fun SpeakScreen() {
    val context = LocalContext.current

    var isListening by remember { mutableStateOf(false) }
    var partial by remember { mutableStateOf("") }
    var recognized by remember { mutableStateOf("") }
    var clarity by remember { mutableStateOf<Int?>(null) }
    var polishResult by remember { mutableStateOf<PolishEngine.Result?>(null) }
    var status by remember { mutableStateOf("") }

    val engine = remember {
        SpeechEngine(
            context = context,
            onState = { listening ->
                isListening = listening
                if (listening) {
                    status = ""
                    recognized = ""
                    clarity = null
                    polishResult = null
                    partial = ""
                }
            },
            onPartial = { partial = it },
            onResult = { text, conf ->
                partial = ""
                recognized = text
                clarity = conf
                polishResult = PolishEngine.polish(text)
            },
            onError = { msg ->
                partial = ""
                status = msg
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { engine.destroy() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) engine.start() else status = "需要麦克风权限才能识别你的发音。"
    }

    fun onMicTap() {
        if (isListening) {
            engine.stop()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) engine.start() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "说一句英文",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = if (isListening) "正在听……说完再点一次停止" else "点麦克风，随口说一句英文",
            style = MaterialTheme.typography.bodyMedium
        )

        Box(contentAlignment = Alignment.Center) {
            FilledIconButton(
                onClick = { onMicTap() },
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                colors = if (isListening) {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                } else {
                    IconButtonDefaults.filledIconButtonColors()
                }
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (isListening) "停止" else "开始说话",
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        if (isListening) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (partial.isNotBlank()) {
            Text(
                text = partial,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.outline
            )
        }

        if (status.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = status,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (recognized.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("你说的", style = MaterialTheme.typography.labelMedium)
                    Text(recognized, style = MaterialTheme.typography.bodyLarge)

                    clarity?.let { c ->
                        val (label, color) = clarityTier(c)
                        Text("发音清晰度（初步）", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "$c / 100 · $label",
                            fontWeight = FontWeight.Bold,
                            color = color,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "这是基于识别置信度的粗略分。精确的逐词、逐音发音评分（例如“你把 think 的 th 发成了 s”）将在下个版本接入。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        polishResult?.let { r ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Polish（更地道的说法）", style = MaterialTheme.typography.labelMedium)
                    Text(r.polished, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)

                    if (r.changes.isNotEmpty()) {
                        Text("改动说明", style = MaterialTheme.typography.labelMedium)
                        r.changes.forEach { c ->
                            Text(
                                "· [${c.type}] ${c.detail}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text("无需改动", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (recognized.isNotBlank() && !isListening) {
            Button(onClick = { onMicTap() }, modifier = Modifier.fillMaxWidth()) {
                Text("再说一句")
            }
        }
    }
}

private fun clarityTier(score: Int): Pair<String, Color> = when {
    score >= 80 -> "清晰" to Color(0xFF2E7D32)
    score >= 55 -> "一般" to Color(0xFFF57F17)
    else -> "偏低" to Color(0xFFC62828)
}
