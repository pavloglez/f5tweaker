package com.ailab.f5tweaker.shizuku

import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

/**
 * Live hardware telemetry snapshot parsed from Poco F5 (`marble`) sysfs and dumpsys nodes.
 */
@Immutable
data class HardwareTelemetry(
    val cpuLittleMhz: Int? = null,
    val cpuBigMhz: Int? = null,
    val cpuPrimeMhz: Int? = null,
    val cpuPrimeMaxMhz: Int? = null,
    val cpuPrimeHardwareMaxMhz: Int? = null,
    val gpuLoadPercent: Int? = null,
    val cpuTempC: Float? = null,
    val gpuTempC: Float? = null,
    val batteryTempC: Float? = null,
    val thermalStatus: Int = 0,
    val ramAvailableMb: Int? = null,
    val ramTotalMb: Int? = null,
    val activeRefreshHz: Int? = null
) {
    val isPrimeThrottled: Boolean
        get() = cpuPrimeMaxMhz != null &&
            cpuPrimeHardwareMaxMhz != null &&
            cpuPrimeMaxMhz < cpuPrimeHardwareMaxMhz - 50

    val hasLiveReadings: Boolean
        get() = cpuPrimeMhz != null ||
            cpuTempC != null ||
            ramAvailableMb != null ||
            gpuLoadPercent != null

    val thermalLabel: String
        get() = when {
            thermalStatus >= 4 -> "CRITICAL"
            thermalStatus == 3 -> "HOT"
            thermalStatus in 1..2 || isPrimeThrottled -> "THROTTLED"
            (cpuTempC ?: 0f) >= 48f -> "WARM"
            else -> "NOMINAL"
        }

    val loadMeterLevel: Int
        get() {
            val primeRatio = if (cpuPrimeMhz != null && (cpuPrimeHardwareMaxMhz ?: 0) > 0) {
                cpuPrimeMhz.toFloat() / cpuPrimeHardwareMaxMhz!!.toFloat()
            } else {
                0f
            }
            val gpuRatio = (gpuLoadPercent ?: 0) / 100f
            val thermalBoost = when {
                thermalStatus >= 3 -> 1.0f
                thermalStatus >= 1 -> 0.7f
                else -> 0f
            }
            val peak = maxOf(primeRatio, gpuRatio, thermalBoost)
            return when {
                peak >= 0.85f -> 6
                peak >= 0.68f -> 5
                peak >= 0.50f -> 4
                peak >= 0.34f -> 3
                peak >= 0.18f -> 2
                else -> 1
            }
        }
}

object DeviceTelemetryParser {
    const val TELEMETRY_SCRIPT =
        "echo \"CPU0_CUR=$(cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq 2>/dev/null)\"; " +
        "echo \"CPU4_CUR=$(cat /sys/devices/system/cpu/cpu4/cpufreq/scaling_cur_freq 2>/dev/null)\"; " +
        "echo \"CPU7_CUR=$(cat /sys/devices/system/cpu/cpu7/cpufreq/scaling_cur_freq 2>/dev/null)\"; " +
        "echo \"CPU7_MAX=$(cat /sys/devices/system/cpu/cpu7/cpufreq/scaling_max_freq 2>/dev/null)\"; " +
        "echo \"CPU7_HWMAX=$(cat /sys/devices/system/cpu/cpu7/cpufreq/cpuinfo_max_freq 2>/dev/null)\"; " +
        "echo \"GPU_BUSY=$(cat /sys/class/kgsl/kgsl-3d0/gpubusy 2>/dev/null)\"; " +
        "echo \"CPU_TEMP=$(cat /sys/class/thermal/thermal_zone25/temp 2>/dev/null)\"; " +
        "echo \"GPU_TEMP=$(cat /sys/class/thermal/thermal_zone38/temp 2>/dev/null)\"; " +
        "echo \"BATT_TEMP=$(cat /sys/class/thermal/thermal_zone81/temp 2>/dev/null)\"; " +
        "echo \"MEM_TOTAL=$(awk '/^MemTotal:/{print $2}' /proc/meminfo 2>/dev/null)\"; " +
        "echo \"MEM_AVAIL=$(awk '/^MemAvailable:/{print $2}' /proc/meminfo 2>/dev/null)\"; " +
        "echo \"THERMAL_STATUS=$(dumpsys thermalservice 2>/dev/null | grep -m1 'Thermal Status:' | awk '{print $3}')\"; " +
        "echo \"ACTIVE_HZ=$(dumpsys display 2>/dev/null | grep -m1 'renderFrameRate' | sed -n 's/.*renderFrameRate \\([0-9.]*\\).*/\\1/p')\""

    fun parse(rawOutput: String): HardwareTelemetry {
        val values = parseKeyValues(rawOutput)
        return HardwareTelemetry(
            cpuLittleMhz = values["CPU0_CUR"]?.toIntOrNull()?.div(1000),
            cpuBigMhz = values["CPU4_CUR"]?.toIntOrNull()?.div(1000),
            cpuPrimeMhz = values["CPU7_CUR"]?.toIntOrNull()?.div(1000),
            cpuPrimeMaxMhz = values["CPU7_MAX"]?.toIntOrNull()?.div(1000),
            cpuPrimeHardwareMaxMhz = values["CPU7_HWMAX"]?.toIntOrNull()?.div(1000),
            gpuLoadPercent = parseGpuBusy(values["GPU_BUSY"]),
            cpuTempC = parseMillidegreeC(values["CPU_TEMP"]),
            gpuTempC = parseMillidegreeC(values["GPU_TEMP"]),
            batteryTempC = parseMillidegreeC(values["BATT_TEMP"]),
            thermalStatus = values["THERMAL_STATUS"]?.toIntOrNull()?.coerceIn(0, 6) ?: 0,
            ramTotalMb = values["MEM_TOTAL"]?.toIntOrNull()?.div(1024),
            ramAvailableMb = values["MEM_AVAIL"]?.toIntOrNull()?.div(1024),
            activeRefreshHz = values["ACTIVE_HZ"]?.toFloatOrNull()?.roundToInt()
        )
    }

    internal fun parseKeyValues(rawOutput: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        rawOutput.lineSequence().forEach { line ->
            val idx = line.indexOf('=')
            if (idx > 0) {
                val key = line.substring(0, idx).trim()
                val value = line.substring(idx + 1).trim()
                if (value.isNotEmpty() && value != "null") {
                    result[key] = value
                }
            }
        }
        return result
    }

    private fun parseGpuBusy(raw: String?): Int? {
        val parts = raw?.trim()?.split(Regex("\\s+")) ?: return null
        if (parts.size < 2) return null
        val busy = parts[0].toLongOrNull() ?: return null
        val total = parts[1].toLongOrNull() ?: return null
        if (total <= 0L) return 0
        return ((busy * 100L) / total).toInt().coerceIn(0, 100)
    }

    private fun parseMillidegreeC(raw: String?): Float? {
        val milli = raw?.toFloatOrNull() ?: return null
        if (milli <= -100_000f) return null
        return if (milli > 1000f) milli / 1000f else milli
    }
}
