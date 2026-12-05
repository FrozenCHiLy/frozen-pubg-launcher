package com.frozenpubg.companion

import android.os.Bundle import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent import
androidx.compose.foundation.background import
androidx.compose.foundation.layout. import
androidx.compose.foundation.rememberScrollState import
androidx.compose.foundation.shape.RoundedCornerShape import
androidx.compose.foundation.verticalScroll import
androidx.compose.material3. import androidx.compose.runtime.* import
androidx.compose.ui.Alignment import androidx.compose.ui.Modifier import
androidx.compose.ui.graphics.Color import
androidx.compose.ui.platform.LocalContext import
androidx.compose.ui.text.font.FontWeight import
androidx.compose.ui.unit.dp import androidx.compose.ui.unit.sp import
kotlinx.coroutines.delay

private val Night = Color(0xFF080D16) private val Panel =
Color(0xFF121D2B) private val Ice = Color(0xFF69D8FF) private val Muted
= Color(0xFF9FB2C5)

class MainActivity : ComponentActivity() { override fun
onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState) setContent { MaterialTheme(
colorScheme = darkColorScheme( background = Night, surface = Panel,
primary = Ice, onPrimary = Night, onBackground = Color.White, onSurface
= Color.White ) ) { FrozenApp() } } } }

@Composable private fun FrozenApp() { val context = LocalContext.current

    var graphics by remember { mutableStateOf("Smooth") }
    var fps by remember { mutableStateOf("60 FPS") }
    var stretch by remember { mutableFloatStateOf(0.90f) }
    var counting by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }
    var status by remember {
        mutableStateOf("Готов к запуску PUBG MOBILE GLOBAL")
    }

    LaunchedEffect(counting) {
        if (counting) {
            for (number in 5 downTo 1) {
                countdown = number
                delay(1000)
            }

            val launchIntent =
                context.packageManager.getLaunchIntentForPackage("com.tencent.ig")

            if (launchIntent != null) {
                status = "Запускаем PUBG MOBILE GLOBAL..."
                context.startActivity(launchIntent)
            } else {
                status = "PUBG MOBILE GLOBAL не найдена. Установи официальную Global-версию."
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
            text = "❄ FROZEN PUBG",
            color = Ice,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "GLOBAL COMPANION",
            color = Muted,
            fontSize = 12.sp,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("РЕГИОН", color = Ice, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("🌍  GLOBAL", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Поддерживается только PUBG MOBILE Global",
                    color = Muted,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(18.dp))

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
                        else "▶  PLAY",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = status,
                    color = Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        SettingsCard(title = "ГРАФИКА") {
            Text("Выбери желаемый профиль:", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            ChoiceRow(
                options = listOf("Smooth", "Balanced", "HD", "Ultra"),
                selected = graphics,
                onSelect = { graphics = it }
            )
            Text(
                "Это подсказка для выбора настроек внутри игры. Приложение не меняет графику PUBG автоматически.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ЧАСТОТА КАДРОВ") {
            Text("Профиль-подсказка", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            ChoiceRow(
                options = listOf("60 FPS", "90 FPS", "120 FPS"),
                selected = fps,
                onSelect = { fps = it }
            )
            Text(
                "Выбор здесь не разблокирует FPS. Реальная частота зависит от поддержки игры, модели телефона, температуры и доступных настроек PUBG.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "ПРОПОРЦИИ ЭКРАНА") {
            Text(
                "Предпросмотр формы экрана: ${(stretch * 100).toInt()}%",
                color = Muted,
                fontSize = 13.sp
            )
            Slider(
                value = stretch,
                onValueChange = { stretch = it },
                valueRange = 0.75f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Ice,
                    activeTrackColor = Ice
                )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .aspectRatio(stretch)
                        .background(Color(0xFF20384D), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "FROZEN\nPREVIEW",
                        color = Ice,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Text(
                "Это только визуальный предпросмотр. Ползунок не меняет масштаб PUBG. Если телефон поддерживает полноэкранный режим для отдельных приложений, проверь его в системных настройках.",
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

@Composable private fun SettingsCard( title: String, content:
@Composable ColumnScope.() -> Unit ) { Card( modifier =
Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor
= Panel), shape = RoundedCornerShape(18.dp) ) { Column( modifier =
Modifier.padding(16.dp), content = content ) { Text( title, color = Ice,
fontWeight = FontWeight.Bold, fontSize = 16.sp )
Spacer(Modifier.height(12.dp)) content() } } }

@Composable private fun ChoiceRow( options: List, selected: String,
onSelect: (String) -> Unit ) { Column(verticalArrangement =
Arrangement.spacedBy(8.dp)) { options.chunked(2).forEach { rowOptions ->
Row( modifier = Modifier.fillMaxWidth(), horizontalArrangement =
Arrangement.spacedBy(8.dp) ) { rowOptions.forEach { option -> val
isSelected = option == selected if (isSelected) { Button( onClick = {
onSelect(option) }, modifier = Modifier.weight(1f), colors =
ButtonDefaults.buttonColors( containerColor = Ice, contentColor = Night
), contentPadding = PaddingValues(8.dp) ) { Text(option, fontWeight =
FontWeight.Bold) } } else { OutlinedButton( onClick = { onSelect(option)
}, modifier = Modifier.weight(1f), contentPadding = PaddingValues(8.dp)
) { Text(option, color = Color.White) } } } if (rowOptions.size == 1) {
Spacer(Modifier.weight(1f)) } } } } }
