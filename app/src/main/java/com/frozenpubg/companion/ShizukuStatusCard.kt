
package com.frozenpubg.companion

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku

@Composable
fun ShizukuStatusCard() {
    var status by remember {
        mutableStateOf("Shizuku не проверен")
    }

    var connected by remember {
        mutableStateOf(false)
    }

    val listener = remember {
        Shizuku.OnRequestPermissionResultListener {
                requestCode, grantResult ->

            if (requestCode == 1001) {
                connected =
                    grantResult == PackageManager.PERMISSION_GRANTED

                status = if (connected) {
                    "Shizuku успешно подключён!"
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

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "SHIZUKU",
                fontSize = 20.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(status)

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    try {
                        if (!Shizuku.pingBinder()) {
                            connected = false
                            status = "Shizuku не запущен"
                        } else if (
                            Shizuku.checkSelfPermission() ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            connected = true
                            status = "Shizuku подключён!"
                        } else {
                            status = "Ожидаем разрешение..."
                            Shizuku.requestPermission(1001)
                        }
                    } catch (e: Exception) {
                        connected = false
                        status = "Ошибка: ${e.message}"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ПОДКЛЮЧИТЬ SHIZUKU")
            }
        }
    }
}
