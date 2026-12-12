package com.ridetrace.detail.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridetrace.detail.data.RideSeries
import com.ridetrace.detail.data.SampleRide
import com.ridetrace.detail.data.formatClock
import com.ridetrace.detail.data.formatInt
import com.ridetrace.detail.data.formatOne
import com.ridetrace.detail.data.formatTwo
import com.ridetrace.detail.ui.theme.RideColors
import com.ridetrace.detail.ui.theme.RideTraceTheme

/** 页面入口：唯一真源是这里的 cursorSec，三处视图全部读它。 */
@Composable
fun RideDetailRoute(ride: RideSeries = remember { SampleRide.build() }) {
    var cursorSec by rememberSaveable { mutableStateOf(-1f) }

    RideDetailScreen(
        ride = ride,
        cursorSec = cursorSec.takeIf { it >= 0f },
        onCursorChange = { cursorSec = it ?: -1f }
    )
}

@Composable
fun RideDetailScreen(
    ride: RideSeries,
    cursorSec: Float?,
    onCursorChange: (Float?) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = remember(ride) { ride.summary }
    val peakPower = remember(ride) { ride.samples.maxOf { it.powerW } }
    val speedPoints = remember(ride) {
        ride.samples.map { ChartPoint(it.t.toFloat(), it.speedKmh) }
    }
    val powerPoints = remember(ride) {
        ride.samples.map { ChartPoint(it.t.toFloat(), it.powerW) }
    }
    val snapshot = remember(ride, cursorSec) { cursorSec?.let { ride.snapshotAt(it) } }

    val statItems = listOf(
        StatItem("总里程", formatTwo(summary.distanceKm), "km", RideColors.Blue),
        StatItem("骑行时长", formatClock(summary.durationSec), "", RideColors.Ink),
        StatItem("平均速度", formatOne(summary.avgSpeedKmh), "km/h", RideColors.Teal),
        StatItem("最高速度", formatOne(summary.maxSpeedKmh), "km/h", RideColors.Pink),
        StatItem("累计爬升", formatInt(summary.climbM), "m", RideColors.Green),
        StatItem("平均功率", formatInt(summary.avgPowerW), "W", RideColors.Orange)
    )

    val inspectorItems = if (snapshot != null) {
        listOf(
            InspectorItem("车速", formatOne(snapshot.speedKmh), "km/h", RideColors.Blue),
            InspectorItem("功率", formatInt(snapshot.powerW), "W", RideColors.Orange),
            InspectorItem("海拔", formatOne(snapshot.altitudeM), "m", RideColors.Teal),
            InspectorItem("电量", formatOne(snapshot.batteryPct), "%", RideColors.Green),
            InspectorItem("里程", formatTwo(snapshot.distanceKm), "km", RideColors.Purple)
        )
    } else {
        listOf(
            InspectorItem("均速", formatOne(summary.avgSpeedKmh), "km/h", RideColors.Blue),
            InspectorItem("均功", formatInt(summary.avgPowerW), "W", RideColors.Orange),
            InspectorItem("爬升", formatInt(summary.climbM), "m", RideColors.Teal),
            InspectorItem("耗电", formatOne(summary.batteryUsedPct), "%", RideColors.Green),
            InspectorItem("里程", formatTwo(summary.distanceKm), "km", RideColors.Purple)
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = RideColors.CanvasBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            ScrubberInspector(
                cursorSec = cursorSec,
                durationSec = ride.durationSec,
                title = if (cursorSec == null) "全程概览" else "游标读数 · ${formatClock(cursorSec)}",
                caption = if (cursorSec == null) "拖动滑块，或直接在图表上横向滑动"
                else "两图与面板同步，可连续查看任意时间点",
                items = inspectorItems,
                onSeek = { onCursorChange(it) },
                onClear = { onCursorChange(null) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            RideHeader()

            StatGridCard(items = statItems)

            Spacer(Modifier.height(14.dp))

            SyncedAreaChartCard(
                title = "车速曲线",
                subtitle = "峰值 ${formatOne(summary.maxSpeedKmh)} km/h · 均速 ${formatOne(summary.avgSpeedKmh)} km/h",
                unit = "km/h",
                points = speedPoints,
                durationSec = ride.durationSec,
                cursorSec = cursorSec,
                accent = RideColors.Blue,
                onScrub = onCursorChange
            )

            Spacer(Modifier.height(12.dp))

            SyncedAreaChartCard(
                title = "功率曲线",
                subtitle = "峰值 ${formatInt(peakPower)} W · 均值 ${formatInt(summary.avgPowerW)} W",
                unit = "W",
                points = powerPoints,
                durationSec = ride.durationSec,
                cursorSec = cursorSec,
                accent = RideColors.Orange,
                onScrub = onCursorChange
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "示例骑行 · 1 Hz 采样 · 时间轴 00:00 — ${formatClock(ride.durationSec)}",
                fontSize = 11.sp,
                color = RideColors.SubInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun RideHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "骑行详情",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                color = RideColors.Ink
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "今天 14:20 · 沿江绿道 · 城市道路",
                fontSize = 12.sp,
                color = RideColors.SubInk
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(RideColors.Ink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "迹",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun RideDetailScreenPreview() {
    RideTraceTheme {
        RideDetailRoute()
    }
}