
package com.frozenpubg.companion

import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

private val Night = Color(0xFF080D16)
private val Panel = Color(0xFF121D2B)
private val Ice = Color(0xFF69D8FF)
private val Muted = Color(0xFF9FB2C5)

private const val PUBG_PACKAGE = "com.tencent.ig"
private const val SHIZUKU_REQUEST = 1001

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Night,
                    surface = Panel,
                    primary = Ice,
                    onPrimary = Night,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                FrozenApp()
            }
        }
    }
}

@Composable
private fun FrozenApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var graphics by rememberSaveable { mutableStateOf("Smooth") }
    var fps by rememberSaveable { mutableStateOf("60 FPS") }
    var stretch by rememberSaveable { mutableFloatStateOf(0.90f) }

    var counting by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }

    var status by remember {
        mutableStateOf("Готов к запуску PUBG MOBILE GLOBAL")
    }

    var displayStatus by remember {
        mutableStateOf("Разрешение ещё не изменено")
    }

    var busy by remember { mutableStateOf(false) }

    val refreshRates = remember {
        getRefreshRates(context)
    }

    LaunchedEffect(counting) {
        if (counting) {
            for (number in 5 downTo 1) {
                countdown = number
                delay(1000)
            }

            val intent = context.packageManager
                .getLaunchIntentForPackage(PUBG_PACKAGE)

            if (intent != null) {
                status = "Запускаем PUBG MOBILE GLOBAL..."
                context.startActivity(intent)
            } else {
                status = "PUBG MOBILE GLOBAL не найдена."
            }

            counting = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))

        Text(
            "❄ FROZEN PUBG",
            color = Ice,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "GLOBAL COMPANION",
            color = Muted,
            fontSize = 12.sp,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(24.dp))

        SettingsCard(title = "PUBG MOBILE GLOBAL") {
            Text("🌍 GLOBAL", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            Text(
                "Запуск официальной версии игры",
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (!counting) {
                        countdown = 5
                        counting = true
                        status = "Подготовка к запуску..."
                    }
                },
                enabled = !counting,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Ice,
                    contentColor = Night
                )
            ) {
                Text(
                    if (counting) "ЗАПУСК ЧЕРЕЗ $countdown"
                    else "▶ PLAY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                status,
                color = Muted,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        ShizukuConnectionCard()

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ГРАФИКА") {
            Text("Выбери профиль:", color = Muted)

            Spacer(Modifier.height(10.dp))

            ChoiceRow(
                options = listOf("Smooth", "Balanced", "HD", "Ultra"),
                selected = graphics,
                onSelect = { graphics = it }
            )

            Text(
                "Выбранный профиль: $graphics. Это настройка FROZEN, а не изменение игровых файлов.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ЧАСТОТА КАДРОВ") {
            ChoiceRow(
                options = listOf(
                    "20 FPS", "25 FPS",
                    "30 FPS", "40 FPS",
                    "60 FPS", "90 FPS",
                    "120 FPS", "144 FPS"
                ),
                selected = fps,
                onSelect = { fps = it }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Выбранный профиль: $fps",
                color = Ice,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Доступные частоты экрана: ${refreshRates.joinToString { "${it} Гц" }}. Выбор профиля не разблокирует FPS в PUBG.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "СИСТЕМНОЕ РАСТЯЖЕНИЕ") {
            Text(
                "Ширина: ${(stretch * 100).toInt()}%",
                color = Ice,
                fontWeight = FontWeight.Bold
            )

            Slider(
                value = stretch,
                onValueChange = { stretch = it },
                valueRange = 0.75f..1.0f,
                enabled = !busy
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .aspectRatio(stretch)
                        .background(
                            Color(0xFF20384D),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "FROZEN\nPREVIEW",
                        color = Ice,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                displayStatus,
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (!busy) {
                        busy = true

                        scope.launch {
                            displayStatus = applySystemStretch(
                                context,
                                stretch
                            )
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Ice,
                    contentColor = Night
                )
            ) {
                Text(
                    if (busy) "ПРИМЕНЕНИЕ..."
                    else "ПРИМЕНИТЬ РАЗРЕШЕНИЕ"
                )
            }

            OutlinedButton(
                onClick = {
                    if (!busy) {
                        busy = true

                        scope.launch {
                            displayStatus = restoreSystemResolution(context)
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("↩ ВОССТАНОВИТЬ ИСХОДНОЕ")
            }

            Text(
                "Внимание: меняется системное разрешение всего телефона. Игра может самостоятельно восстановить свои пропорции. Перед применением сохрани важные данные.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "FROZEN PUBG • GLOBAL ONLY",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))
    }
}

private fun getRefreshRates(context: Context): List<Int> {
    return try {
        val manager =
            context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        manager.defaultDisplay.supportedModes
            .map { it.refreshRate.toInt() }
            .distinct()
            .sorted()
    } catch (e: Exception) {
        emptyList()
    }
}

private suspend fun runShizukuCommand(
    command: String
): String = withContext(Dispatchers.IO) {
    if (!Shizuku.pingBinder()) {
        throw Exception("Shizuku не запущен")
    }

    if (
        Shizuku.checkSelfPermission() !=
        PackageManager.PERMISSION_GRANTED
    ) {
        throw Exception("Нет разрешения Shizuku")
    }

    val process = Shizuku.newProcess(
        arrayOf("sh", "-c", "$command 2>&1"),
        null,
        null
    )

    val output = process.inputStream.bufferedReader().use {
        it.readText()
    }

    val exitCode = process.waitFor()

    if (exitCode != 0) {
        throw Exception(output.ifBlank { "Команда завершилась с ошибкой" })
    }

    output
}

private suspend fun applySystemStretch(
    context: Context,
    scale: Float
): String {
    return try {
        val output = runShizukuCommand("wm size")

        val physical = Regex(
            "Physical size:\\s*(\\d+)x(\\d+)"
        ).find(output)
            ?: throw Exception("Не удалось определить разрешение")

        val physicalWidth = physical.groupValues[1].toInt()
        val physicalHeight = physical.groupValues[2].toInt()

        val preferences = context.getSharedPreferences(
            "frozen_display",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("backup_saved", false)) {
            val override = Regex(
                "Override size:\\s*(\\d+x\\d+)"
            ).find(output)?.groupValues?.get(1) ?: ""

            preferences.edit()
                .putBoolean("backup_saved", true)
                .putString("original_override", override)
                .apply()
        }

        val newWidth = (physicalWidth * scale)
            .toInt()
            .coerceAtLeast(320)

        val command = "wm size ${newWidth}x${physicalHeight}"

        runShizukuCommand(command)

        "✓ Применено: ${newWidth}x${physicalHeight}"
    } catch (e: Exception) {
        "Ошибка: ${e.message ?: "неизвестная ошибка"}"
    }
}

private suspend fun restoreSystemResolution(
    context: Context
): String {
    return try {
        val preferences = context.getSharedPreferences(
            "frozen_display",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("backup_saved", false)) {
            runShizukuCommand("wm size reset")
            return "✓ Восстановлено заводское разрешение"
        }

        val original = preferences.getString(
            "original_override",
            ""
        ).orEmpty()

        if (original.isBlank()) {
            runShizukuCommand("wm size reset")
        } else {
            if (!Regex("\\d+x\\d+").matches(original)) {
                throw Exception("Некорректная резервная копия")
            }

            runShizukuCommand("wm size $original")
        }

        preferences.edit()
            .remove("backup_saved")
            .remove("original_override")
            .apply()

        "✓ Исходное разрешение восстановлено"
    } catch (e: Exception) {
        "Ошибка восстановления: ${e.message}"
    }
}

@Composable
private fun ShizukuConnectionCard() {
    var status by remember {
        mutableStateOf("Shizuku ещё не проверен")
    }

    val listener = remember {
        Shizuku.OnRequestPermissionResultListener {
                requestCode, grantResult ->

            if (requestCode == SHIZUKU_REQUEST) {
                status = if (
                    grantResult == PackageManager.PERMISSION_GRANTED
                ) {
                    "✓ Разрешение Shizuku получено"
                } else {
                    "Разрешение не получено"
                }
            }
        }
    }

    DisposableEffect(Unit) {
        Shizuku.addRequestPermissionResultListener(listener)

        onDispose {
            Shizuku.removeRequestPermissionResultListener(listener)
        }
    }

    SettingsCard(title = "SHIZUKU") {
        Text(status, color = Muted, fontSize = 13.sp)

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                try {
                    if (!Shizuku.pingBinder()) {
                        status = "Shizuku не запущен"
                    } else if (
                        Shizuku.checkSelfPermission() ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        status = "✓ Shizuku подключён и разрешён"
                    } else {
                        status = "Ожидаем разрешение..."
                        Shizuku.requestPermission(SHIZUKU_REQUEST)
                    }
                } catch (e: Exception) {
                    status = "Ошибка: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ice,
                contentColor = Night
            )
        ) {
            Text(
                "ПОДКЛЮЧИТЬ SHIZUKU",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                color = Ice,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ChoiceRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { option ->
                    if (option == selected) {
                        Button(
                            onClick = { onSelect(option) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ice,
                                contentColor = Night
                            ),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text(
                                option,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelect(option) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text(option, color = Color.White)
                        }
                    }
                }

                if (rowOptions.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
