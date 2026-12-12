package com.ridetrace.detail.data

import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/** 1 Hz 采样点，t 为距出发的秒数。 */
data class RideSample(
    val t: Int,
    val speedKmh: Float,
    val powerW: Float,
    val altitudeM: Float,
    val batteryPct: Float,
    val distanceKm: Float
)

/** 游标处的瞬时读数（底部面板的 5 列）。 */
data class RideSnapshot(
    val speedKmh: Float,
    val powerW: Float,
    val altitudeM: Float,
    val batteryPct: Float,
    val distanceKm: Float
)

/** 全程汇总，用于顶部指标网格与“未选游标”时的面板。 */
data class RideSummary(
    val distanceKm: Float,
    val durationSec: Float,
    val avgSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val climbM: Float,
    val avgPowerW: Float,
    val batteryUsedPct: Float
)

/**
 * 一段骑行的完整序列。所有 UI 只依赖这里：换成本地数据库 / 蓝牙遥测缓存时，
 * 只要仍然返回 List<RideSample>，页面和游标逻辑一行都不用改。
 */
class RideSeries(val samples: List<RideSample>) {

    init {
        require(samples.size >= 2) { "至少需要两个采样点" }
    }

    val durationSec: Float = samples.last().t.toFloat()

    /** 线性插值取任意时刻的瞬时值，保证拖动游标时数字是连续的而不是跳格。 */
    fun snapshotAt(sec: Float): RideSnapshot {
        val clamped = sec.coerceIn(0f, durationSec)
        val i = clamped.toInt().coerceIn(0, samples.lastIndex - 1)
        val a = samples[i]
        val b = samples[i + 1]
        val span = (b.t - a.t).toFloat().takeIf { it > 0.0001f } ?: 1f
        val f = ((clamped - a.t) / span).coerceIn(0f, 1f)
        return RideSnapshot(
            speedKmh = lerp(a.speedKmh, b.speedKmh, f),
            powerW = lerp(a.powerW, b.powerW, f),
            altitudeM = lerp(a.altitudeM, b.altitudeM, f),
            batteryPct = lerp(a.batteryPct, b.batteryPct, f),
            distanceKm = lerp(a.distanceKm, b.distanceKm, f)
        )
    }

    val summary: RideSummary by lazy {
        val hours = durationSec / 3600f
        val totalKm = samples.last().distanceKm
        val moving = samples.filter { it.speedKmh > 1f }
        val climb = samples.zipWithNext { a, b -> max(0f, b.altitudeM - a.altitudeM) }.sum()
        RideSummary(
            distanceKm = totalKm,
            durationSec = durationSec,
            avgSpeedKmh = if (hours > 0f) totalKm / hours else 0f,
            maxSpeedKmh = samples.maxOf { it.speedKmh },
            climbM = climb,
            avgPowerW = if (moving.isEmpty()) 0f else moving.sumOf { it.powerW.toDouble() }.toFloat() / moving.size,
            batteryUsedPct = samples.first().batteryPct - samples.last().batteryPct
        )
    }

    private fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f
}

// ---------- 展示格式化 ----------

/** 秒 -> mm:ss */
fun formatClock(sec: Float): String {
    val total = sec.toInt().coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
}

fun formatOne(v: Float): String = String.format(Locale.US, "%.1f", v)

fun formatTwo(v: Float): String = String.format(Locale.US, "%.2f", v)

fun formatInt(v: Float): String = v.roundToInt().toString()

/** 把坐标轴上限抬到一个“好看”的整数刻度。 */
fun niceCeil(raw: Float): Float {
    if (raw <= 0f) return 1f
    val magnitude = 10f.pow(kotlin.math.floor(kotlin.math.log10(raw.toDouble())).toFloat())
    val normalized = raw / magnitude
    val nice = when {
        normalized <= 1f -> 1f
        normalized <= 2f -> 2f
        normalized <= 2.5f -> 2.5f
        normalized <= 5f -> 5f
        else -> 10f
    }
    return nice * magnitude
}

/** 轴标签：整数就不带小数点。 */
fun formatAxis(v: Float): String =
    if (abs(v - v.roundToInt()) < 0.05f) formatInt(v) else formatOne(v)

fun formatDurationLabel(sec: Float): String = formatClock(ceil(sec).toFloat())