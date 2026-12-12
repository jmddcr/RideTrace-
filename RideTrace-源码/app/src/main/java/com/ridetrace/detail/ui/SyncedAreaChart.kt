package com.ridetrace.detail.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridetrace.detail.data.formatAxis
import com.ridetrace.detail.data.formatClock
import com.ridetrace.detail.data.niceCeil
import com.ridetrace.detail.ui.theme.RideColors
import kotlin.math.max

/** 图表内部点：t 秒 -> 值。 */
data class ChartPoint(val t: Float, val v: Float)

private val ChartInset = 7.dp

/**
 * 模块 2：单个面积图卡片（车速 / 功率各一张）。
 *
 * - 带底部半透明渐变填充的折线
 * - 垂直虚线游标 + 数据点高亮圆点
 * - 图上横向滑动即 scrub，回调把时间丢给上层，两张图与底部面板共用同一个 cursor
 */
@Composable
fun SyncedAreaChartCard(
    title: String,
    subtitle: String,
    unit: String,
    points: List<ChartPoint>,
    durationSec: Float,
    cursorSec: Float?,
    accent: Color,
    onScrub: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val vMax = remember(points) {
        niceCeil(max(1f, points.maxOfOrNull { it.v } ?: 1f))
    }
    val insetPx = with(LocalDensity.current) { ChartInset.toPx() }
    val currentOnScrub by rememberUpdatedState(onScrub)
    var canvasWidth by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = RideColors.CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, RideColors.LineGray)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RideColors.Ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 11.sp, color = RideColors.SubInk)
                }
                if (cursorSec != null) {
                    Box(
                        modifier = Modifier
                            .background(RideColors.TileGray, RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = formatClock(cursorSec),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = RideColors.Ink
                        )
                    }
                } else {
                    Text(text = unit, fontSize = 11.sp, color = RideColors.SubInk)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.height(108.dp)) {
                // Y 轴刻度（最大值 / 中值 / 0）
                Column(
                    modifier = Modifier
                        .width(32.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    AxisLabel(formatAxis(vMax))
                    AxisLabel(formatAxis(vMax / 2f))
                    AxisLabel("0")
                }

                Spacer(Modifier.width(6.dp))

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clipToBounds()
                        .onSizeChanged { canvasWidth = it.width }
                        // 横向拖动才接管手势：竖直方向仍然交给外层滚动
                        .pointerInput(canvasWidth, durationSec, insetPx) {
                            if (canvasWidth <= 0) return@pointerInput
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    currentOnScrub(
                                        timeAt(offset.x, canvasWidth, insetPx, durationSec)
                                    )
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    currentOnScrub(
                                        timeAt(change.position.x, canvasWidth, insetPx, durationSec)
                                    )
                                }
                            )
                        }
                        // 轻点也能把游标落到该时间点
                        .pointerInput(canvasWidth, durationSec, insetPx) {
                            detectTapGestures { offset ->
                                currentOnScrub(
                                    timeAt(offset.x, canvasWidth, insetPx, durationSec)
                                )
                            }
                        }
                ) {
                    drawAreaChart(
                        points = points,
                        durationSec = durationSec,
                        vMax = vMax,
                        cursorSec = cursorSec,
                        accent = accent,
                        inset = insetPx
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // 共享的时间刻度：两张图用同一组起止时间与同一个中值
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(38.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AxisLabel("00:00", TextAlign.Start)
                    AxisLabel(formatClock(durationSec / 2f), TextAlign.Center)
                    AxisLabel(formatClock(durationSec), TextAlign.End)
                }
            }
        }
    }
}

@Composable
private fun AxisLabel(text: String, align: TextAlign = TextAlign.End) {
    Text(
        text = text,
        fontSize = 9.sp,
        color = RideColors.SubInk,
        textAlign = align,
        maxLines = 1
    )
}

/** 画布横坐标 -> 时间（秒），与绘制时的左右留白严格一致，保证游标不会跑偏。 */
private fun timeAt(x: Float, widthPx: Int, insetPx: Float, durationSec: Float): Float {
    val plotWidth = (widthPx - 2f * insetPx).coerceAtLeast(1f)
    val fraction = ((x - insetPx) / plotWidth).coerceIn(0f, 1f)
    return fraction * durationSec
}

private fun DrawScope.drawAreaChart(
    points: List<ChartPoint>,
    durationSec: Float,
    vMax: Float,
    cursorSec: Float?,
    accent: Color,
    inset: Float
) {
    if (points.isEmpty() || durationSec <= 0f) return

    val left = inset
    val right = size.width - inset
    val plotWidth = (right - left).coerceAtLeast(1f)
    val top = 2.dp.toPx()
    val bottom = size.height - 1.dp.toPx()
    val plotHeight = (bottom - top).coerceAtLeast(1f)

    fun xOf(t: Float) = left + (t / durationSec).coerceIn(0f, 1f) * plotWidth
    fun yOf(v: Float) = bottom - (v / vMax).coerceIn(0f, 1f) * plotHeight

    // 网格：顶 / 中 / 底三条极浅横线
    for (i in 0..2) {
        val y = top + plotHeight * i / 2f
        drawLine(
            color = RideColors.LineGray,
            start = Offset(left, y),
            end = Offset(right, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // 折线（按像素预算降采样，最多约 420 段，滑动时不掉帧）
    val stride = max(1, points.size / 420)
    val linePath = Path()
    var started = false
    var index = 0
    while (index < points.size) {
        val p = points[index]
        val x = xOf(p.t)
        val y = yOf(p.v)
        if (started) linePath.lineTo(x, y) else { linePath.moveTo(x, y); started = true }
        index += stride
    }
    val last = points.last()
    if ((points.size - 1) % stride != 0) {
        linePath.lineTo(xOf(last.t), yOf(last.v))
    }

    // 底部半透明渐变填充
    val fillPath = Path().apply {
        addPath(linePath)
        lineTo(xOf(last.t), bottom)
        lineTo(xOf(points.first().t), bottom)
        close()
    }
    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.03f)),
            startY = top,
            endY = bottom
        )
    )

    drawPath(
        path = linePath,
        color = accent,
        style = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // 游标：垂直虚线 + 数据点高亮圆点
    if (cursorSec != null) {
        val cx = xOf(cursorSec)
        drawLine(
            color = RideColors.CursorGray,
            start = Offset(cx, top),
            end = Offset(cx, bottom),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(5.dp.toPx(), 4.dp.toPx()),
                0f
            )
        )
        val cy = yOf(valueAt(points, cursorSec))
        drawCircle(color = Color.White, radius = 6.2.dp.toPx(), center = Offset(cx, cy))
        drawCircle(color = accent, radius = 4.1.dp.toPx(), center = Offset(cx, cy))
    }
}

/** 二分找游标所在区间后线性插值，和底部面板的读数保持同一套算法。 */
private fun valueAt(points: List<ChartPoint>, t: Float): Float {
    if (points.isEmpty()) return 0f
    if (t <= points.first().t) return points.first().v
    if (t >= points.last().t) return points.last().v
    var lo = 0
    var hi = points.lastIndex
    while (lo + 1 < hi) {
        val mid = (lo + hi) ushr 1
        if (points[mid].t <= t) lo = mid else hi = mid
    }
    val a = points[lo]
    val b = points[hi]
    val span = b.t - a.t
    if (span <= 0.0001f) return a.v
    return a.v + (b.v - a.v) * ((t - a.t) / span)
}