package com.ridetrace.detail.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridetrace.detail.data.formatClock
import com.ridetrace.detail.ui.theme.RideColors

data class InspectorItem(
    val label: String,
    val value: String,
    val unit: String,
    val color: Color = RideColors.Ink
)

/**
 * 模块 3：底部游标控制面板（固定在页面底部）。
 * 上排 5 列瞬时读数 + 水平 Slider + 右上角「清除游标」。
 */
@Composable
fun ScrubberInspector(
    cursorSec: Float?,
    durationSec: Float,
    title: String,
    caption: String,
    items: List<InspectorItem>,
    onSeek: (Float) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RideColors.CardWhite,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RideColors.Ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(text = caption, fontSize = 11.sp, color = RideColors.SubInk)
                }
                TextButton(
                    onClick = onClear,
                    enabled = cursorSec != null,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "清除游标",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (cursorSec != null) RideColors.Blue
                        else RideColors.SubInk.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                items.forEach { item ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            color = RideColors.SubInk,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (item.unit.isEmpty()) item.value else "${item.value} ${item.unit}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.color,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }

            Slider(
                value = cursorSec ?: 0f,
                onValueChange = onSeek,
                valueRange = 0f..durationSec.coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = RideColors.Ink,
                    activeTrackColor = RideColors.Ink,
                    inactiveTrackColor = RideColors.TrackGray,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:00", fontSize = 10.sp, color = RideColors.SubInk)
                Text(formatClock(durationSec), fontSize = 10.sp, color = RideColors.SubInk)
            }

            Spacer(Modifier.width(4.dp))
        }
    }
}