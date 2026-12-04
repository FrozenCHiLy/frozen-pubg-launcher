
package com.frozenpubg.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
    var message by remember { mutableStateOf("Введите демонстрационный ключ") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Ice)) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("HOME", "GAME", "KEY", "SETTINGS").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = { Text("❄") },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize()
                    .padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("FROZEN PUBG", color = Ice,
                        fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("ANDROID COMPANION • VERSION 1.0",
                        color = Muted, fontSize = 11.sp)
                }

                when (page) {
                    "HOME" -> {
                        item {
                            PanelCard("WELCOME",
                                "Добро пожаловать в FROZEN PUBG!")
                        }
                        item {
                            PanelCard("UPDATE CENTER",
                                "Обновления приложения появятся здесь.")
                        }
                        item {
                            PanelCard("SAFE MODE",
                                "Приложение не изменяет PUBG.")
                        }
                    }

                    "GAME" -> {
                        item { PanelCard("GAME CENTER", "Выбери регион:") }
                        items(listOf("GLOBAL", "VIETNAM", "TAIWAN", "KOREA")) {
                            PanelCard(it, "ОФИЦИАЛЬНАЯ ВЕРСИЯ")
                        }
                    }

                    "KEY" -> {
                        item {
                            PanelCard("KEY SYSTEM",
                                "Демонстрационная проверка ключа.")
                        }
                        item {
                            OutlinedTextField(
                                value = key,
                                onValueChange = { key = it },
                                label = { Text("Тестовый ключ") },
                                visualTransformation =
                                    PasswordVisualTransformation()
                            )
                        }
                        item {
                            Button(onClick = {
                                message = if (key.trim() == "FROZEN-DEMO")
                                    "Демо-ключ принят."
                                else "Неверный тестовый ключ."
                            }) {
                                Text("ПРОВЕРИТЬ")
                            }
                        }
                        item { Text(message, color = Ice) }
                    }

                    "SETTINGS" -> {
                        item {
                            PanelCard("SETTINGS",
                                "Настройки приложения.")
                        }
                        item {
                            PanelCard("ADMIN PANEL",
                                "Демонстрационный экран.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanelCard(title: String, description: String) {
    Column(
        Modifier.fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(title, color = Ice, fontWeight = FontWeight.Bold)
        Text(description, color = Color.White)
    }
}
