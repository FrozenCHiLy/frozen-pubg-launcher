package com.frozenpubg.companion

import java.io.BufferedReader
import java.io.InputStreamReader

class FrozenUserService : IFrozenService.Stub() {

    private fun execute(command: String): String {
        val process = Runtime.getRuntime().exec(
            arrayOf("sh", "-c", command)
        )

        val output = BufferedReader(
            InputStreamReader(process.inputStream)
        ).use { it.readText() }

        val error = BufferedReader(
            InputStreamReader(process.errorStream)
        ).use { it.readText() }

        val exitCode = process.waitFor()

        if (exitCode != 0) {
            throw IllegalStateException(
                error.ifBlank { output.ifBlank { "Command failed" } }
            )
        }

        return output.trim()
    }

    override fun getDisplaySize(): String {
        return execute("wm size")
    }

    override fun setDisplaySize(width: Int, height: Int): String {
        require(width in 320..3000) {
            "Недопустимая ширина"
        }
        require(height in 320..4000) {
            "Недопустимая высота"
        }

        return execute("wm size ${width}x${height}")
    }

    override fun resetDisplaySize(): String {
        return execute("wm size reset")
    }
}
