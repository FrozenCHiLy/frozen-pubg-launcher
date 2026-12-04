package com.frozenpubg.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D16)
private val Panel = Color(0xFF121D2B)
private val Ice = Color(0xFF69D8FF)
private val Muted = Color(0xFF9FB2C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FrozenApp() }
    }
}

@Composable
fun FrozenApp() {
    var page by remember { mutableStateOf("HOME") }
    var key by remember { mutableStateOf("") }
    var keyMessage by remember { mutableStateOf("Введите демонстрационный ключ") }
    var language by remember { mutableStateOf("Русский") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Ice,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("HOME", "GAME", "KEY", "SETTINGS").forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item },
                        icon = { Text(when(item) { "HOME" -> "❄"; "GAME" -> "🎮"; "KEY" -> "🔑"; else -> "⚙" }) },
                        label = { Text(item) }
                    )
                }
            }
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("FROZEN PUBG", color = Ice, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("ANDROID COMPANION • VERSION 1.0", color = Muted, fontSize = 11.sp)
                }
                when (page) {
                    "HOME" -> {
                        item { PanelCard("WELCOME", "Добро пожаловать в FROZEN PUBG. Это самостоятельное приложение-компаньон.") }
                        item { PanelCard("UPDATE CENTER", "Демонстрационный экран обновлений приложения. Проверка сервера пока не подключена.") }
                        item { PanelCard("SAFE MODE", "Приложение не изменяет PUBG и не вмешивается в игровой процесс.") }
                    }
                    "GAME" -> {
                        item { PanelCard("GAME CENTER", "Выбери регион официальной игры:") }
                        items(4) { index ->
                            val regions = listOf("GLOBAL", "VIETNAM", "TAIWAN", "KOREA")
                            item { RegionCard(regions[index]) }
                        }
                    }
                    "KEY" -> {
                        item { PanelCard("KEY SYSTEM", "Демонстрационная проверка. Рабочая серверная авторизация ещё не настроена.") }
                        item {
                            OutlinedTextField(
                                value = key, onValueChange = { key = it },
                                label = { Text("Тестовый ключ") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation()
                            )
                        }
                        item {
                            Button(onClick = {
                                keyMessage = if (key.trim() == "FROZEN-DEMO")
                                    "Демо-ключ принят на этом устройстве."
                                else "Ключ не подходит. Для теста используй FROZEN-DEMO."
                            }, modifier = Modifier.fillMaxWidth()) { Text("ПРОВЕРИТЬ") }
                        }
                        item { Text(keyMessage, color = Ice) }
                    }
                    "SETTINGS" -> {
                        item { PanelCard("SETTINGS", "Настройки демонстрационной версии.") }
                        item { Text("Язык интерфейса", color = Muted) }
                        item {
                            listOf("Русский", "English", "中文", "한국어").forEach { lang ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { language = lang }.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(lang)
                                    if (language == lang) Text("✓", color = Ice)
                                }
                            }
                        }
                        item { PanelCard("ADMIN PANEL", "Экран-заглушка. Создание и отзыв ключей появятся после подключения защищённого сервера.") }
                    }
                }
                item { Spacer(Modifier.height(8.dp)); Text("FROZEN PUBG • DEMO BUILD", color = Muted, fontSize = 10.sp) }
            }
        }
    }
}

@Composable
fun PanelCard(title: String, description: String) {
    Column(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(title, color = Ice, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(description, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
fun RegionCard(region: String) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(region, color = Color.White, fontWeight = FontWeight.Bold)
        Text("ОФИЦИАЛЬНАЯ ВЕРСИЯ", color = Muted, fontSize = 10.sp)
    }
}
