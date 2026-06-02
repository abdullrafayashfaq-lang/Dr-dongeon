package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DungeonRoom
import com.example.ui.theme.*

@Composable
fun MiniMap(
    rooms: List<DungeonRoom>,
    currentX: Int,
    currentY: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(DeepCharcoal, shape = RoundedCornerShape(16.dp))
            .border(1.dp, SlateGray, shape = RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "MAP SENSORS",
            style = MaterialTheme.typography.labelSmall.copy(
                color = RadiantGreen,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 5x5 Matrix of Rooms
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (y in 0 until 5) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (x in 0 until 5) {
                        val room = rooms.firstOrNull { it.x == x && it.y == y }
                        val isCurrent = (x == currentX && y == currentY)
                        
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isCurrent -> Color(0xFF241E3A) // Translucent deep lavender
                                        room == null || !room.isExplored -> Color(0xFF090A0D) // Dark abyss
                                        room.roomType == "EXIT" -> Color(0xFF131D33)
                                        room.isSolved -> Color(0xFF17191D)
                                        else -> Color(0xFF23252C) // Explorer unrevealed
                                    }
                                )
                                .border(
                                    width = when {
                                        isCurrent -> 1.5.dp
                                        room?.isExplored == true -> 1.dp
                                        else -> 0.5.dp
                                    },
                                    color = when {
                                        isCurrent -> RadiantGreen
                                        room?.isExplored == true -> SlateGray
                                        else -> Color(0xFF15171D)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                )
                        ) {
                            if (room?.isExplored == true) {
                                val label = when (room.roomType) {
                                    "START" -> "S"
                                    "EXIT"  -> "E"
                                    "CHEST" -> "C"
                                    "PUZZLE_LIAR", "PUZZLE_WEIGHT", "PUZZLE_PIPE" -> "P"
                                    "TRAP"  -> "T"
                                    else    -> ""
                                }

                                val labelColor = when {
                                    isCurrent -> RadiantGreen
                                    room.roomType == "CHEST" -> AncientAmber
                                    room.roomType == "EXIT"  -> MysticCyan
                                    room.roomType == "TRAP"   -> RedLava
                                    room.isSolved -> Color.DarkGray
                                    else -> MutedText
                                }

                                Text(
                                    text = if (isCurrent) "●" else label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = labelColor
                                )
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.size(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            MapLegendItem("P", "Altar", MysticCyan)
            MapLegendItem("C", "Chest", AncientAmber)
            MapLegendItem("T", "Trap", RedLava)
        }
    }
}

@Composable
fun MapLegendItem(symbol: String, label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = symbol,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(end = 2.dp)
        )
        Text(
            text = label,
            fontSize = 8.sp,
            color = MutedText
        )
    }
}
