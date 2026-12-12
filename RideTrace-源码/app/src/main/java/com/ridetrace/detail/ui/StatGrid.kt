package com.ridetrace.detail.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridetrace.detail.ui.theme.RideColors

data class StatItem(
    val label: String,
    val value: String,
    val unit: String,
    val color: Color
)

/**
 * 模块 1：顶部指标网格。
 * 一个圆角白卡，内部 4 列栅格摆放 6 个灰色圆角小色块（6 项时第二行留 2 个空位，保持列对齐）。
 */
@Composable
fun StatGridCard(
    items: List<StatItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = RideColors.CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, RideColors.LineGray)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        StatTile(item = item, modifier = Modifier.weight(1f))
                    }
                    // 补齐占位，保证第二行的两块与第一行同一列宽
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(item: StatItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(RideColors.TileGray)
            .padding(horizontal = 9.dp, vertical = 10.dp)
    ) {
        Text(
            text = item.label,
            fontSize = 10.sp,
            color = RideColors.SubInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)) {
                    append(item.value)
                }
                if (item.unit.isNotEmpty()) {
                    withStyle(SpanStyle(fontSize = 9.sp, fontWeight = FontWeight.Medium)) {
                        append(" ")
                        append(item.unit)
                    }
                }
            },
            color = item.color,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}