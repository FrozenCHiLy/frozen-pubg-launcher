
package com.frozenpubg.companion

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
private const val SERVICE_TIMEOUT = 15_000L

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

    val themePreferences = remember {
        context.getSharedPreferences("frozen_theme", Context.MODE_PRIVATE)
    }
    var themeKey by rememberSaveable {
        mutableStateOf(themePreferences.getString("accent_theme", "ice") ?: "ice")
    }
    var glowLevel by rememberSaveable {
        mutableStateOf(themePreferences.getString("glow_level", "Среднее") ?: "Среднее")
    }

    val accent = when (themeKey) {
        "red" -> Color(0xFFFF465A)
        "purple" -> Color(0xFFB36BFF)
        "green" -> Color(0xFF42E6A4)
        "gold" -> Color(0xFFFFC857)
        "white" -> Color(0xFFEAF4FF)
        else -> Color(0xFF69D8FF)
    }
    val glowAlpha = when (glowLevel) {
        "Слабое" -> 0.06f
        "Яркое" -> 0.22f
        else -> 0.13f
    }

    LaunchedEffect(themeKey, glowLevel) {
        themePreferences.edit()
            .putString("accent_theme", themeKey)
            .putString("glow_level", glowLevel)
            .apply()
    }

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

    var shizukuStatus by remember {
        mutableStateOf("Shizuku ещё не проверен")
    }

    var busy by remember { mutableStateOf(false) }
    var binding by remember { mutableStateOf(false) }
    var bindAttempt by remember { mutableIntStateOf(0) }

    val serviceState = remember {
        mutableStateOf<IFrozenService?>(null)
    }

    val refreshRates = remember {
        getRefreshRates(context)
    }

    val serviceArgs = remember(context) {
        Shizuku.UserServiceArgs(
            ComponentName(context, FrozenUserService::class.java)
        )
            .daemon(false)
            .processNameSuffix("frozen")
            .tag("frozen_user_service")
            .version(3)
    }

    val serviceConnection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName?,
                binder: IBinder?
            ) {
                val remote = binder?.let {
                    IFrozenService.Stub.asInterface(it)
                }

                serviceState.value = remote
                binding = false

                shizukuStatus = if (remote != null) {
                    "✓ Shizuku и UserService подключены"
                } else {
                    "Ошибка: служба вернула пустое подключение"
                }
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {
                serviceState.value = null
                binding = false
                shizukuStatus = "Соединение с UserService потеряно"
            }

            override fun onBindingDied(name: ComponentName?) {
                serviceState.value = null
                binding = false
                shizukuStatus = "Ошибка: привязка службы завершилась"
            }

            override fun onNullBinding(name: ComponentName?) {
                serviceState.value = null
                binding = false
                shizukuStatus = "Ошибка: UserService вернул пустой Binder"
            }
        }
    }

    fun connectUserService() {
        if (serviceState.value != null) {
            shizukuStatus = "✓ Служба уже подключена"
            return
        }

        if (binding) return

        try {
            if (!Shizuku.pingBinder()) {
                shizukuStatus = "Shizuku не запущен"
                return
            }

            if (
                Shizuku.checkSelfPermission() !=
                PackageManager.PERMISSION_GRANTED
            ) {
                shizukuStatus = "Сначала разреши доступ Shizuku"
                return
            }

            binding = true
            bindAttempt++
            shizukuStatus = "Подключаем UserService..."

            Shizuku.bindUserService(
                serviceArgs,
                serviceConnection
            )
        } catch (e: Exception) {
            binding = false
            shizukuStatus =
                "Ошибка запуска: ${e.message ?: "неизвестная ошибка"}"
        }
    }

    LaunchedEffect(binding, bindAttempt) {
        if (binding) {
            delay(SERVICE_TIMEOUT)

            if (binding && serviceState.value == null) {
                try {
                    Shizuku.unbindUserService(
                        serviceArgs,
                        serviceConnection,
                        true
                    )
                } catch (_: Exception) {
                }

                binding = false
                shizukuStatus =
                    "Тайм-аут: UserService не ответил за 15 секунд. Попробуй подключиться снова."
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                Shizuku.unbindUserService(
                    serviceArgs,
                    serviceConnection,
                    true
                )
            } catch (_: Exception) {
            }
        }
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
            color = accent,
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

        SettingsCard(title = "ПАЛИТРА", accent = accent) {
            Text("Выбери цвет интерфейса:", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            ChoiceRow(
                options = listOf("Ледяной", "Красный", "Фиолетовый", "Зелёный", "Золотой", "Белый"),
                selected = when (themeKey) {
                    "red" -> "Красный"
                    "purple" -> "Фиолетовый"
                    "green" -> "Зелёный"
                    "gold" -> "Золотой"
                    "white" -> "Белый"
                    else -> "Ледяной"
                },
                onSelect = {
                    themeKey = when (it) {
                        "Красный" -> "red"
                        "Фиолетовый" -> "purple"
                        "Зелёный" -> "green"
                        "Золотой" -> "gold"
                        "Белый" -> "white"
                        else -> "ice"
                    }
                },
                accent = accent
            )

            Spacer(Modifier.height(12.dp))
            Text("Яркость свечения:", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            ChoiceRow(
                options = listOf("Слабое", "Среднее", "Яркое"),
                selected = glowLevel,
                onSelect = { glowLevel = it },
                accent = accent
            )

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = glowAlpha), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "FROZEN PUBG • ПРЕДПРОСМОТР",
                    color = accent,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
            Text("Выбранная тема сохраняется автоматически.", color = Muted, fontSize = 11.sp)
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "PUBG MOBILE GLOBAL", accent = accent) {
            Text(
                "🌍 GLOBAL",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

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
                    containerColor = accent,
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

            Text(status, color = Muted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "SHIZUKU", accent = accent) {
            Text(shizukuStatus, color = Muted, fontSize = 13.sp)

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    try {
                        if (!Shizuku.pingBinder()) {
                            shizukuStatus = "Shizuku не запущен"
                        } else if (
                            Shizuku.checkSelfPermission() ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            connectUserService()
                        } else {
                            shizukuStatus = "Ожидаем разрешение..."
                            Shizuku.requestPermission(SHIZUKU_REQUEST)
                        }
                    } catch (e: Exception) {
                        shizukuStatus =
                            "Ошибка: ${e.message ?: "неизвестная ошибка"}"
                    }
                },
                enabled = !binding,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Night
                )
            ) {
                Text(
                    if (binding) "ПОДКЛЮЧЕНИЕ..."
                    else if (serviceState.value != null) "ПОДКЛЮЧЕНО"
                    else "ПОДКЛЮЧИТЬ SHIZUKU",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "Если подключение не удалось, приложение покажет ошибку через 15 секунд.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ГРАФИКА", accent = accent) {
            Text("Выбери профиль:", color = Muted)

            Spacer(Modifier.height(10.dp))

            ChoiceRow(
                options = listOf("Smooth", "Balanced", "HD", "Ultra"),
                selected = graphics,
                onSelect = { graphics = it },
                accent = accent
            )

            Text(
                "Выбранный профиль: $graphics. Это настройка FROZEN, а не изменение игровых файлов.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ЧАСТОТА КАДРОВ", accent = accent) {
            ChoiceRow(
                options = listOf(
                    "20 FPS", "25 FPS",
                    "30 FPS", "40 FPS",
                    "60 FPS", "90 FPS",
                    "120 FPS", "144 FPS"
                ),
                selected = fps,
                onSelect = { fps = it },
                accent = accent
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Выбранный профиль: $fps",
                color = accent,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Доступные частоты экрана: ${refreshRates.joinToString { "$it Гц" }}. Выбор профиля не разблокирует FPS в PUBG.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "СИСТЕМНОЕ РАСТЯЖЕНИЕ", accent = accent) {
            Text(
                "Ширина: ${(stretch * 100).toInt()}%",
                color = accent,
                fontWeight = FontWeight.Bold
            )

            Slider(
                value = stretch,
                onValueChange = { stretch = it },
                valueRange = 0.75f..1.0f,
                enabled = !busy,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = accent.copy(alpha = 0.25f)
                )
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
                        color = accent,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(displayStatus, color = Muted, fontSize = 12.sp)

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (!busy) {
                        busy = true
                        scope.launch {
                            displayStatus = applySystemStretch(
                                context,
                                serviceState.value,
                                stretch
                            )
                            busy = false
                        }
                    }
                },
                enabled = !busy && serviceState.value != null,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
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
                            displayStatus = restoreSystemResolution(
                                context,
                                serviceState.value
                            )
                            busy = false
                        }
                    }
                },
                enabled = !busy && serviceState.value != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("↩ ВОССТАНОВИТЬ ИСХОДНОЕ")
            }

            Text(
                "Меняется разрешение всего телефона, а не только PUBG. Игра может самостоятельно восстановить свои пропорции.",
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

private suspend fun applySystemStretch(
    context: Context,
    service: IFrozenService?,
    scale: Float
): String = withContext(Dispatchers.IO) {
    try {
        val remote = service ?: throw Exception("Сначала подключи Shizuku")
        val output = remote.getDisplaySize()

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

        remote.setDisplaySize(newWidth, physicalHeight)

        "✓ Применено: ${newWidth}x${physicalHeight}"
    } catch (e: Exception) {
        "Ошибка: ${e.message ?: "неизвестная ошибка"}"
    }
}

private suspend fun restoreSystemResolution(
    context: Context,
    service: IFrozenService?
): String = withContext(Dispatchers.IO) {
    try {
        val remote = service ?: throw Exception("Сначала подключи Shizuku")

        val preferences = context.getSharedPreferences(
            "frozen_display",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("backup_saved", false)) {
            remote.resetDisplaySize()
            return@withContext "✓ Восстановлено заводское разрешение"
        }

        val original = preferences.getString(
            "original_override",
            ""
        ).orEmpty()

        if (original.isBlank()) {
            remote.resetDisplaySize()
        } else {
            val match = Regex("(\\d+)x(\\d+)").matchEntire(original)
                ?: throw Exception("Некорректная резервная копия")

            remote.setDisplaySize(
                match.groupValues[1].toInt(),
                match.groupValues[2].toInt()
            )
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
private fun SettingsCard(
    title: String,
    accent: Color = Ice,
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
                color = accent,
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
    onSelect: (String) -> Unit,
    accent: Color = Ice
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
                                containerColor = accent,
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
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = accent
                            ),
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
