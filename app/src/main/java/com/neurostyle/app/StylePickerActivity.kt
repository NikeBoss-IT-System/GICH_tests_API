package com.neurostyle.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.neurostyle.app.model.*
import com.neurostyle.app.prefs.Prefs
import com.neurostyle.app.theme.NeuroTheme

class StylePickerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            var picked by remember { mutableStateOf<NeuroProvider?>(null) }
            var customName by remember { mutableStateOf("") }
            var customAccent by remember { mutableStateOf("#7C3AED") }
            val key = prefs.getKey() ?: ""
            val hint = if (KeyDetector.isAmbiguous(key)) {
                "Ключ похож на DeepSeek/OpenAI (формат одинаковый). Выбери стиль:"
            } else {
                "У этой нейросети нет своего приложения. Выбери стиль или создай свой:"
            }

            NeuroTheme(provider = picked, customStyle = null) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Text("Выбери стиль", style = MaterialTheme.typography.displaySmall)
                            Spacer(Modifier.height(8.dp))
                            Text(hint, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(20.dp))
                        }
                        items(listOf(
                            NeuroProvider.DEEPSEEK to "DeepSeek — бирюза, волна",
                            NeuroProvider.OPENAI to "OpenAI — чёрный минимализм",
                            NeuroProvider.ANTHROPIC to "Claude — тёплый оранжевый",
                            NeuroProvider.GOOGLE to "Google AI — 4 цвета, кольцо",
                            NeuroProvider.GROQ to "Groq — молния, скорость"
                        )) { (p, desc) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { picked = p }.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = picked == p, onClick = { picked = p })
                                Spacer(Modifier.width(12.dp))
                                Text(desc, color = MaterialTheme.colorScheme.onBackground)
                            }
                            Divider()
                        }
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text("Или создай свой стиль:", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customName,
                                onValueChange = { customName = it },
                                label = { Text("Название нейросети") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customAccent,
                                onValueChange = { customAccent = it },
                                label = { Text("Акцентный цвет (#RRGGBB или #AARRGGBB)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    val name = customName.trim().ifBlank { "MyNeuro" }
                                    val argb = parseHexColor(customAccent) ?: 0xFF7C3AED.toLong()
                                    prefs.saveCustomStyle("$name|$argb|${0xFF15101C.toLong()}")
                                    prefs.saveProvider(NeuroProvider.CUSTOM)
                                    restart()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Создать свой стиль") }
                            Spacer(Modifier.height(16.dp))
                        }
                        item {
                            Button(
                                onClick = {
                                    val chosen = picked
                                    if (chosen != null) {
                                        prefs.saveProvider(chosen)
                                        restart()
                                    }
                                },
                                enabled = picked != null,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Применить стиль") }
                        }
                    }
                }
            }
        }
    }

    private fun parseHexColor(s: String): Long? {
        val v = s.trim().removePrefix("#")
        val hex = if (v.length == 6) "FF$v" else v
        return hex.toLongOrNull(16)
    }

    private fun restart() {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finishAffinity()
    }
}
