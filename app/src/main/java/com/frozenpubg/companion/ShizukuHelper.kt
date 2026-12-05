
package com.frozenpubg.companion

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuHelper {

    const val REQUEST_CODE = 1001

    fun isRunning(): Boolean {
        return Shizuku.pingBinder()
    }

    fun hasPermission(): Boolean {
        if (!isRunning()) return false

        return Shizuku.checkSelfPermission() ==
                PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission() {
        if (!isRunning()) return

        if (!hasPermission()) {
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }
}
