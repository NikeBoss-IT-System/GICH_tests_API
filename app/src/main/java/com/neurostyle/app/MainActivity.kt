package com.neurostyle.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.neurostyle.app.anim.StageContent
import com.neurostyle.app.model.*
import com.neurostyle.app.prefs.Prefs
import com.neurostyle.app.theme.NeuroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        // ключ уже сохранён — сразу стадия, без повторного ввода
        if (!prefs.getKey().isNullOrBlank()) {
            startActivity(Intent(this, StageActivity::class.java))
            finish()
            return
        }
        setContent {
            var key by remember { mutableStateOf("") }
            var error by remember { mutableStateOf<String?>(null) }
            NeuroTheme(provider = null, customStyle = null) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        Modifier.fillMaxSize().padding(28.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("NeuroStyle", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Вставь API-ключ от любой нейросети — приложение станет ей.",
                            style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = key,
                            onValueChange = { key = it; error = null },
                            label = { Text("API key") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            modifier = Modifier.fillMaxWidth()
                        )
                        error?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (key.trim().length < 8) {
                                    error = "Ключ слишком короткий (минимум 8 символов)."
                                    return@Button
                                }
                                prefs.saveKey(key)
                                when (KeyDetector.detect(key)) {
                                    NeuroProvider.ANTHROPIC, NeuroProvider.GOOGLE -> {
                                        prefs.saveProvider(KeyDetector.detect(key)!!)
                                        restart()
                                    }
                                    else -> {
                                        // sk-* (DeepSeek/OpenAI неразличимы), gsk_* и всё неизвестное:
                                        // у нейросети нет однозначного фирменного стиля -> выбор
                                        startActivity(Intent(this@MainActivity, StylePickerActivity::class.java))
                                        finish()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Принять") }
                    }
                }
            }
        }
    }

    private fun restart() {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finishAffinity()
    }
}
