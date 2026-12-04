
package com.frozenpubg.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Night = Color(0xFF080D16)
private val Panel = Color(0xFF121D2B)
private val Ice = Color(0xFF69D8FF)
private val Muted = Color(0xFF9FB2C5)

private data class GameRegion(
    val title: String,
    val short: String,
    val packageName: String
)

private val regions = listOf(
    GameRegion("GLOBAL", "GL", "com.tencent.ig"),
    GameRegion("VIETNAM", "VN", "com.vng.pubgmobile"),
    GameRegion("TAIWAN", "TW", "com.rekoo.pubgm"),
    GameRegion("KOREA", "KR", "com.pubg.krmobile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FrozenApp() }
    }
}

@Composable
fun FrozenApp() {
    val context = LocalContext.current

    var selectedRegion by remember {
        mutableStateOf("GLOBAL")
    }
    var counting by remember {
        mutableStateOf(false)
    }
    var countdown by remember {
        mutableIntStateOf(5)
    }
    var status by remember {
        mutableStateOf("Выбери регион и нажми ИГРАТЬ")
    }

    val game = regions.first {
        it.title == selectedRegion
    }

    LaunchedEffect(counting) {
        if (counting) {
            for (number in 5 downTo 1) {
                countdown = number
                delay(1000)
            }

            counting = false

            val intent = context.packageManager
                .getLaunchIntentForPackage(game.packageName)

            if (intent != null) {
                status = "Запускаем PUBG MOBILE ${game.short}"
                context.startActivity(intent)
            } else {
                status = "Версия ${game.short} не установлена"
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(primary = Ice)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Night)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "FROZEN PUBG",
                color = Ice,
                fontSize = 29.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "MOBILE GAME LAUNCHER",
                color = Muted,
                fontSize = 12.sp
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "GAME CENTER",
                        color = Ice,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Выбери регион PUBG MOBILE",
                        color = Color.White
                    )

                    regions.chunked(2).forEach { rowRegions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            rowRegions.forEach { region ->
                                FilterChip(
                                    selected =
                                        selectedRegion == region.title,
                                    onClick = {
                                        if (!counting) {
                                            selectedRegion = region.title
                                            status =
                                                "Выбран регион ${region.title}"
                                        }
                                    },
                                    enabled = !counting,
                                    label = {
                                        Text(
                                            region.title,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Text(
                        "ВЫБРАНО: ${game.title}",
                        color = Ice,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "LAUNCH SEQUENCE",
                        color = Muted,
                        fontWeight = FontWeight.Bold
                    )

                    if (counting) {
                        AnimatedContent(
                            targetState = countdown,
                            transitionSpec = {
                                (
                                    fadeIn(tween(250)) +
                                    scaleIn(
                                        initialScale = 0.65f,
                                        animationSpec = tween(250)
                                    )
                                ).togetherWith(
                                    fadeOut(tween(200)) +
                                    scaleOut(
                                        targetScale = 1.3f,
                                        animationSpec = tween(200)
                                    )
                                )
                            },
                            label = "countdown"
                        ) { number ->
                            Text(
                                number.toString(),
                                color = Ice,
                                fontSize = 76.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Text(
                            "ПОДГОТОВКА К ЗАПУСКУ",
                            color = Color.White
                        )

                        OutlinedButton(
                            onClick = {
                                counting = false
                                countdown = 5
                                status = "Запуск отменён"
                            }
                        ) {
                            Text("ОТМЕНИТЬ")
                        }
                    } else {
                        Text(
                            "READY",
                            color = Ice,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )

                        Button(
                            onClick = {
                                countdown = 5
                                status = "Подготовка к запуску..."
                                counting = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                "▶  ИГРАТЬ",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "SYSTEM STATUS",
                        color = Ice,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        status,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            Text(
                "FROZEN PUBG • VERSION 1.0",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
