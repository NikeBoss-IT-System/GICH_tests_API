package com.neurostyle.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neurostyle.app.anim.StageContent
import com.neurostyle.app.model.*
import com.neurostyle.app.prefs.Prefs
import com.neurostyle.app.theme.NeuroTheme
import kotlinx.coroutines.delay

class StageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        val key = prefs.getKey()
        if (key.isNullOrBlank()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        val provider = prefs.getProvider() ?: NeuroProvider.CUSTOM
        val customStyle = prefs.getCustomStyle()
        setContent {
            NeuroTheme(provider = provider, customStyle = customStyle) {
                val def = BrandCatalog.forProvider(provider, customStyle)
                Box(Modifier.fillMaxSize()) {
                    StageContent(provider, customStyle, Modifier.fillMaxSize())
                    Column(
                        Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.82f))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(def.name, style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(4.dp))
                        var dots by remember { mutableStateOf("") }
                        LaunchedEffect(Unit) {
                            var n = 0
                            while (true) {
                                dots = ".".repeat(n % 4)
                                n++
                                delay(380)
                            }
                        }
                        Text("модель онлайн · готовность 100%$dots",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = {
                            prefs.clearAll()
                            startActivity(Intent(this@StageActivity, MainActivity::class.java))
                            finishAffinity()
                        }) { Text("Сменить ключ") }
                    }
                }
            }
        }
    }
}
