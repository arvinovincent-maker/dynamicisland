package com.arvinovincent.dynamicisland

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF17191F)
private val Accent = Color(0xFFB8F36B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("island_settings", MODE_PRIVATE)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Ink, surface = Panel, primary = Accent,
                    onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
                )
            ) {
                var enabled by remember { mutableStateOf(IslandService.isRunning) }
                var x by remember { mutableFloatStateOf(prefs.getInt("x", 0).toFloat()) }
                var y by remember { mutableFloatStateOf(prefs.getInt("y", 24).toFloat()) }
                var width by remember { mutableFloatStateOf(prefs.getInt("width", 190).toFloat()) }
                var height by remember { mutableFloatStateOf(prefs.getInt("height", 48).toFloat()) }
                var message by remember { mutableStateOf("Siap dikonfigurasi") }

                Surface(Modifier.fillMaxSize(), color = Ink) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("DYNAMIC ISLAND", style = MaterialTheme.typography.labelLarge, color = Accent)
                            Text("Your Android,\nmore expressive.", style = MaterialTheme.typography.headlineLarge)
                            Text("Native overlay • AMOLED interface", color = Color.LightGray)
                        }

                        Box(
                            Modifier.fillMaxWidth().background(Color.Black, RoundedCornerShape(24.dp)).padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.width(width.dp.coerceIn(140.dp, 300.dp))
                                    .height(height.dp.coerceIn(38.dp, 90.dp))
                                    .background(Color(0xFF020202), RoundedCornerShape(50))
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("●     Dynamic Island", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text("Island service", style = MaterialTheme.typography.titleMedium)
                                        Text(if (enabled) "Overlay sedang aktif" else "Overlay sedang mati", color = Color.LightGray)
                                    }
                                    Switch(checked = enabled, onCheckedChange = { turnOn ->
                                        if (turnOn) {
                                            if (!Settings.canDrawOverlays(this@MainActivity)) {
                                                message = "Izinkan tampil di atas aplikasi lain, lalu kembali dan tekan ON."
                                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                                                startActivity(intent)
                                                enabled = false
                                            } else {
                                                val intent = Intent(this@MainActivity, IslandService::class.java)
                                                ContextCompat.startForegroundService(this@MainActivity, intent)
                                                enabled = true
                                                message = "Island diaktifkan"
                                            }
                                        } else {
                                            stopService(Intent(this@MainActivity, IslandService::class.java))
                                            enabled = false
                                            message = "Island dimatikan"
                                        }
                                    })
                                }
                                Button(
                                    onClick = {
                                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                                        } else message = "Izin overlay sudah tersedia."
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Periksa izin overlay") }
                                Text(message, color = Accent, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("POSITION & SIZE", color = Accent, style = MaterialTheme.typography.labelLarge)
                                SettingSlider("Horizontal X", x, 0f..500f, "px") {
                                    x = it; saveAndUpdate(prefs, "x", it.toInt())
                                }
                                SettingSlider("Vertical Y", y, 0f..180f, "px") {
                                    y = it; saveAndUpdate(prefs, "y", it.toInt())
                                }
                                SettingSlider("Width", width, 140f..300f, "dp") {
                                    width = it; saveAndUpdate(prefs, "width", it.toInt())
                                }
                                SettingSlider("Height", height, 38f..90f, "dp") {
                                    height = it; saveAndUpdate(prefs, "height", it.toInt())
                                }
                                Text("Perubahan posisi diterapkan saat layanan aktif. X/Y dihitung dari sudut kiri atas layar.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ROADMAP", color = Accent, style = MaterialTheme.typography.labelLarge)
                                Text("Versi awal ini menyediakan overlay native, kontrol ON/OFF, dan pengaturan posisi/ukuran. Integrasi notifikasi, musik, baterai, timer, dan gesture akan ditambahkan bertahap setelah core stabil.")
                            }
                        }
                        Text("Dynamic Island Android • v1.0.0", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        }
    }

    private fun saveAndUpdate(prefs: android.content.SharedPreferences, key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
        sendBroadcast(Intent(IslandService.ACTION_UPDATE).setPackage(packageName))
    }
}

@Composable
private fun SettingSlider(title: String, value: Float, range: ClosedFloatingPointRange<Float>, unit: String, onValue: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title)
            Text("${value.toInt()} $unit", color = Color.LightGray)
        }
        Slider(value = value, onValueChange = onValue, valueRange = range)
    }
}
