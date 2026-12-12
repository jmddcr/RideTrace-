package com.ridetrace.detail.data

import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * 示例骑行：20 分 36 秒、1 Hz、共 1237 个采样点，确定性生成（固定随机种子）。
 * 接入真实数据后删掉本文件即可，[RideSeries] 不关心数据来源。
 */
object SampleRide {

    const val DURATION_SEC = 1236 // 20:36

    fun build(): RideSeries {
        val rnd = Random(20261206)
        val samples = ArrayList<RideSample>(DURATION_SEC + 1)

        var speed = 0f
        var prevSpeed = 0f
        var altitude = 12.4f
        var battery = 93.0f
        var distance = 0f

        for (t in 0..DURATION_SEC) {
            val minute = t / 60f

            // 巡航目标速度：两个不同周期的正弦叠加，模拟城市路况的起伏
            val cruise = 21.5f + 5.4f * sin(minute * 0.52f) + 2.4f * sin(minute * 1.73f + 2.1f)
            val target = when {
                t < 18 -> 3f + t * 1.3f                 // 起步
                t in 372..404 -> 0f                     // 等红灯
                t in 700..726 -> 4f                     // 车流缓行
                t in 1002..1024 -> 0f                   // 第二个红灯
                t > 1206 -> 9f                          // 收尾滑行
                else -> cruise.coerceIn(14f, 31.5f)
            }

            speed = (speed + (target - speed) * 0.22f + (rnd.nextFloat() - 0.5f) * 0.55f)
                .coerceIn(0f, 33.2f)
            if (target == 0f && speed < 0.7f) speed = 0f

            val accel = speed - prevSpeed
            prevSpeed = speed

            // 整瓦功率：滚阻 + 风阻近似 + 加速项 + 抖动，纯演示用
            val base = 9.4f * speed + 38f
            val power = (base + accel * 108f + (rnd.nextFloat() - 0.5f) * 36f).coerceIn(0f, 1480f)

            altitude += sin(t / 213f) * 0.062f
            battery -= 0.0088f
            distance += speed / 3600f

            samples += RideSample(
                t = t,
                speedKmh = round1(speed),
                powerW = power.roundToInt().toFloat(),
                altitudeM = round1(altitude),
                batteryPct = round1(battery),
                distanceKm = round1(distance)
            )
        }
        return RideSeries(samples)
    }

    private fun round1(v: Float): Float = (v * 10f).roundToInt() / 10f
}