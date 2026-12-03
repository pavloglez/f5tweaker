package com.ailab.f5tweaker.shizuku

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.io.BufferedReader
import java.io.InputStreamReader

interface CommandRunner {
    suspend fun execute(command: String): Result<String>
}

class ShizukuCommandRunner : CommandRunner {
    override suspend fun execute(command: String): Result<String> = withContext(Dispatchers.IO) {
        if (!Shizuku.pingBinder()) {
            return@withContext Result.failure(Exception("Shizuku is not running"))
        }

        if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return@withContext Result.failure(Exception("Shizuku permission not granted"))
        }

        var process: ShizukuRemoteProcess? = null
        var reader: BufferedReader? = null
        var errorReader: BufferedReader? = null
        try {
            @Suppress("DEPRECATION")
            val proc = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            process = proc
            reader = BufferedReader(InputStreamReader(proc.inputStream))
            errorReader = BufferedReader(InputStreamReader(proc.errorStream))

            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }

            val errorOutput = StringBuilder()
            while (errorReader.readLine().also { line = it } != null) {
                errorOutput.append(line).append("\n")
            }

            val exitCode = proc.waitFor()
            val stdoutText = output.toString().trim()
            val stderrText = errorOutput.toString().trim()

            if (exitCode == 0) {
                Result.success(stdoutText)
            } else {
                val rawDetail = stderrText.ifEmpty { stdoutText }
                val conciseDetail = summarizeErrorDetail(rawDetail)
                val message = if (conciseDetail.isNotEmpty()) {
                    "Command failed (exit $exitCode): $conciseDetail"
                } else {
                    "Command failed with exit code $exitCode"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { reader?.close() }
            runCatching { errorReader?.close() }
            runCatching { process?.destroy() }
        }
    }

    private fun summarizeErrorDetail(raw: String): String {
        if (raw.isEmpty()) return ""
        val lines = raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("at ") && !it.startsWith("Caused by:") }
            .toList()
        return lines.take(2).joinToString(" — ")
    }
}
