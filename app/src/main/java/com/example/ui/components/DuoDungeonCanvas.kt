package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.DungeonRoom
import com.example.ui.theme.AncientAmber
import com.example.ui.theme.MysticCyan
import com.example.ui.theme.RadiantGreen
import com.example.ui.theme.RedLava

@Composable
fun DuoDungeonCanvas(
    room: DungeonRoom,
    characterClass: String,
    onInteractiveTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clickable {
                // Tapping the central object triggers looting chests or opening logic puzzles
                onInteractiveTap()
            }
    ) {
        val width = size.width
        val height = size.height
        val minDim = minOf(width, height)
        val outerWallThickness = minDim * 0.08f

        // 1. Draw floor stone tile grids
        val tileRows = 5
        val tileCols = 5
        val tileW = width / tileCols
        val tileH = height / tileRows

        for (r in 0 until tileRows) {
            for (c in 0 until tileCols) {
                val tileColor = if ((r + c) % 2 == 0) Color(0xFF1E1E1E) else Color(0xFF161616)
                drawRect(
                    color = tileColor,
                    topLeft = Offset(c * tileW, r * tileH),
                    size = Size(tileW, tileH)
                )
                
                // Draw tile crack lines for retro dungeon aesthetic
                drawRect(
                    color = Color(0xFF252525),
                    topLeft = Offset(c * tileW, r * tileH),
                    size = Size(tileW, tileH),
                    style = Stroke(width = 1.5f)
                )
            }
        }

        // 2. Draw surrounding cold stone walls
        // Top Wall
        drawRect(color = Color(0xFF0F0F0F), topLeft = Offset(0f, 0f), size = Size(width, outerWallThickness))
        // Bottom Wall
        drawRect(color = Color(0xFF0F0F0F), topLeft = Offset(0f, height - outerWallThickness), size = Size(width, outerWallThickness))
        // Left Wall
        drawRect(color = Color(0xFF0F0F0F), topLeft = Offset(0f, 0f), size = Size(outerWallThickness, height))
        // Right Wall
        drawRect(color = Color(0xFF0F0F0F), topLeft = Offset(width - outerWallThickness, 0f), size = Size(outerWallThickness, height))

        // Wall panel indicators
        drawRect(color = Color(0xFF262626), topLeft = Offset(0f, 0f), size = Size(width, outerWallThickness), style = Stroke(width = 2f))
        drawRect(color = Color(0xFF262626), topLeft = Offset(0f, height - outerWallThickness), size = Size(width, outerWallThickness), style = Stroke(width = 2f))
        
        // 3. Draw Doors
        val doorWidth = minDim * 0.22f
        val doorHeight = outerWallThickness

        // Helper to draw a door threshold
        fun drawDoorGate(offset: Offset, isVertical: Boolean, type: String) {
            val dSize = if (isVertical) Size(doorHeight, doorWidth) else Size(doorWidth, doorHeight)
            val color = when (type) {
                "WALL" -> Color(0xFF0F0F0F)
                "OPEN" -> Color(0xFF2C3E50) // Open corridor dark deep
                "LOCKED_GOLD" -> AncientAmber // Gold gate
                "LOCKED_MASTER" -> MysticCyan // Blue sapphire warden portal
                else -> Color(0xFF2C3E50)
            }

            drawRect(color = color, topLeft = offset, size = dSize)

            // Dynamic gates drawings
            if (type == "LOCKED_GOLD" || type == "LOCKED_MASTER") {
                // Draw lock bars / padlocks
                val barThickness = if (isVertical) 3f else 3f
                val count = 4
                for (i in 0 until count) {
                    val step = (if (isVertical) dSize.height else dSize.width) / count
                    if (isVertical) {
                        drawLine(
                            color = Color.Black,
                            start = Offset(offset.x, offset.y + i * step + step / 2),
                            end = Offset(offset.x + dSize.width, offset.y + i * step + step / 2),
                            strokeWidth = barThickness
                        )
                    } else {
                        drawLine(
                            color = Color.Black,
                            start = Offset(offset.x + i * step + step / 2, offset.y),
                            end = Offset(offset.x + i * step + step / 2, offset.y + dSize.height),
                            strokeWidth = barThickness
                        )
                    }
                }
            } else if (type == "OPEN") {
                // Draw floor steps threshold lines
                if (isVertical) {
                    drawLine(Color.Gray, Offset(offset.x, offset.y), Offset(offset.x, offset.y + dSize.height), 2f)
                    drawLine(Color.Gray, Offset(offset.x + dSize.width, offset.y), Offset(offset.x + dSize.width, offset.y + dSize.height), 2f)
                } else {
                    drawLine(Color.Gray, Offset(offset.x, offset.y), Offset(offset.x + dSize.width, offset.y), 2f)
                    drawLine(Color.Gray, Offset(offset.x, offset.y + dSize.height), Offset(offset.x + dSize.width, offset.y + dSize.height), 2f)
                }
            }
        }

        // North Door (Top)
        drawDoorGate(Offset((width - doorWidth) / 2, 0f), false, room.northDoorType)
        // South Door (Bottom)
        drawDoorGate(Offset((width - doorWidth) / 2, height - outerWallThickness), false, room.southDoorType)
        // East Door (Right)
        drawDoorGate(Offset(width - outerWallThickness, (height - doorWidth) / 2), true, room.eastDoorType)
        // West Door (Left)
        drawDoorGate(Offset(0f, (height - doorWidth) / 2), true, room.westDoorType)

        // 4. Draw Central Room Object
        val cx = width / 2
        val cy = height / 2
        val objRadius = minDim * 0.12f

        when (room.roomType) {
            "START" -> {
                // Golden Glyph on Floor
                drawCircle(color = AncientAmber, radius = objRadius, center = Offset(cx, cy), style = Stroke(width = 3f))
                drawCircle(color = AncientAmber.copy(alpha = 0.2f), radius = objRadius * 0.7f, center = Offset(cx, cy))
                // Inner rune star
                val starPath = Path().apply {
                    moveTo(cx, cy - objRadius * 0.6f)
                    lineTo(cx + objRadius * 0.4f, cy + objRadius * 0.4f)
                    lineTo(cx - objRadius * 0.5f, cy - objRadius * 0.1f)
                    lineTo(cx + objRadius * 0.5f, cy - objRadius * 0.1f)
                    lineTo(cx - objRadius * 0.4f, cy + objRadius * 0.4f)
                    close()
                }
                drawPath(path = starPath, color = AncientAmber, style = Stroke(width = 2f))
            }
            "EXIT" -> {
                // Portal of Starlight
                drawCircle(color = MysticCyan, radius = objRadius * 1.2f, center = Offset(cx, cy), style = Stroke(width = 4f))
                drawCircle(color = Color(0xFF0F2C59), radius = objRadius * 1.1f, center = Offset(cx, cy))
                // Draw swirl stars inside escape
                for (i in 0 until 6) {
                    val angle = (2 * Math.PI * i / 6).toFloat()
                    val xo = (Math.cos(angle.toDouble()) * (objRadius * 0.61f)).toFloat()
                    val yo = (Math.sin(angle.toDouble()) * (objRadius * 0.61f)).toFloat()
                    drawCircle(color = Color.White, radius = 3f, center = Offset(cx + xo, cy + yo))
                }
            }
            "CHEST" -> {
                // Chest graphic
                val chestW = objRadius * 1.5f
                val chestH = objRadius * 1.1f
                val cornerX = cx - chestW / 2
                val cornerY = cy - chestH / 2

                if (room.isLooted) {
                    // Open Chest view
                    drawRect(color = Color(0xFF3E2723), topLeft = Offset(cornerX, cornerY), size = Size(chestW, chestH))
                    // Opened lid drawn popped up
                    drawRect(color = Color(0xFF5D4037), topLeft = Offset(cornerX - 5f, cornerY - chestH * 0.4f), size = Size(chestW + 10f, chestH * 0.4f))
                    // Inner iron lining
                    drawRect(color = Color.DarkGray, topLeft = Offset(cornerX, cornerY), size = Size(chestW, chestH), style = Stroke(2f))
                } else {
                    // Solid locked chests
                    // Wood base
                    drawRect(color = Color(0xFF5D4037), topLeft = Offset(cornerX, cornerY), size = Size(chestW, chestH))
                    // Gold bands
                    drawRect(color = AncientAmber, topLeft = Offset(cornerX + chestW * 0.15f, cornerY), size = Size(chestW * 0.12f, chestH))
                    drawRect(color = AncientAmber, topLeft = Offset(cornerX + chestW * 0.73f, cornerY), size = Size(chestW * 0.12f, chestH))
                    // Iron lock center plates
                    drawCircle(color = Color.Black, radius = 8f, center = Offset(cx, cy))
                    drawCircle(color = AncientAmber, radius = 5f, center = Offset(cx, cy))
                }
            }
            "PUZZLE_LIAR", "PUZZLE_WEIGHT", "PUZZLE_PIPE" -> {
                // Runic Altar
                val outlineColor = if (room.isSolved) RadiantGreen else MysticCyan
                // Draw octagonal rune block
                val p = Path().apply {
                    val r = objRadius
                    moveTo(cx - r * 0.5f, cy - r)
                    lineTo(cx + r * 0.5f, cy - r)
                    lineTo(cx + r, cy - r * 0.5f)
                    lineTo(cx + r, cy + r * 0.5f)
                    lineTo(cx + r * 0.5f, cy + r)
                    lineTo(cx - r * 0.5f, cy + r)
                    lineTo(cx - r, cy + r * 0.5f)
                    lineTo(cx - r, cy - r * 0.5f)
                    close()
                }
                drawPath(path = p, color = Color(0xFF111111))
                drawPath(path = p, color = outlineColor, style = Stroke(width = 3.5f))

                // Pulsing inner symbol
                if (room.isSolved) {
                    // Draw a beautiful check glyph
                    val check = Path().apply {
                        moveTo(cx - objRadius * 0.4f, cy)
                        lineTo(cx - objRadius * 0.1f, cy + objRadius * 0.3f)
                        lineTo(cx + objRadius * 0.5f, cy - objRadius * 0.3f)
                    }
                    drawPath(path = check, color = RadiantGreen, style = Stroke(width = 4f))
                } else {
                    // Draw interactive question node
                    drawCircle(color = MysticCyan, radius = 6f, center = Offset(cx, cy))
                    drawCircle(color = MysticCyan, radius = objRadius * 0.5f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
                    
                    // Draw concentric rings pulsing
                    drawCircle(
                        color = MysticCyan.copy(alpha = 0.4f),
                        radius = objRadius * 0.8f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    )
                }
            }
            "TRAP" -> {
                // Trap room has floor grids or laser hazards
                val outlineColor = if (room.isSolved) RadiantGreen else RedLava
                
                // Draw cross danger lines on floor
                if (!room.isSolved) {
                    drawLine(color = RedLava.copy(alpha = 0.3f), start = Offset(0f, 0f), end = Offset(width, height), strokeWidth = 3f)
                    drawLine(color = RedLava.copy(alpha = 0.3f), start = Offset(width, 0f), end = Offset(0f, height), strokeWidth = 3f)
                }
                
                // Draw a circular metal grill
                drawCircle(color = Color(0xFF2A2A2A), radius = objRadius, center = Offset(cx, cy))
                drawCircle(color = outlineColor, radius = objRadius, center = Offset(cx, cy), style = Stroke(3f))
                
                // Spikes or safety hatch indicator
                if (room.isSolved) {
                    // Truncated spikes
                    drawCircle(color = RadiantGreen, radius = 6f, center = Offset(cx, cy))
                } else {
                    // Spikes pointing up!
                    val count = 5
                    for (i in 0 until count) {
                        val offsetAngle = (2 * Math.PI * i / count).toFloat()
                        val sx = (Math.cos(offsetAngle.toDouble()) * (objRadius * 0.7f)).toFloat()
                        val sy = (Math.sin(offsetAngle.toDouble()) * (objRadius * 0.7f)).toFloat()
                        
                        // Draw spike triangle
                        val spike = Path().apply {
                            moveTo(cx, cy)
                            lineTo(cx + sx * 0.8f - sy * 0.2f, cy + sy * 0.8f + sx * 0.2f)
                            lineTo(cx + sx, cy + sy)
                            close()
                        }
                        drawPath(path = spike, color = RedLava)
                    }
                }
            }
            "EMPTY" -> {
                // Just draw a subtle dungeon crack star on the center floor
                drawCircle(color = Color(0xFF222222), radius = 10f, center = Offset(cx, cy))
            }
        }

        // 5. Draw Player Character Centered
        // Slightly offset below center so they stand by the altar, or right on it if START/EMPTY
        val pyOffset = if (room.roomType == "START" || room.roomType == "EMPTY" || room.roomType == "EXIT") 0f else objRadius * 0.8f
        val playerX = cx
        val playerY = cy + pyOffset
        val pRadius = minDim * 0.055f

        // Class themed player avatar!
        val classColor = when (characterClass) {
            "WIZARD" -> Color(0xFF2979FF) // Electric Wizard Blue
            "WARRIOR" -> Color(0xFFE0E0E0) // Shimmering Knight Iron
            else -> RadiantGreen // Shadowy Rogue Green
        }

        // Pulse aura
        drawCircle(
            color = classColor.copy(alpha = 0.35f),
            radius = pRadius * 1.5f,
            center = Offset(playerX, playerY)
        )

        // Core head/armor body
        drawCircle(
            color = classColor,
            radius = pRadius,
            center = Offset(playerX, playerY)
        )

        // Draw staff or sword or hood
        when (characterClass) {
            "WIZARD" -> {
                // Staff weapon
                drawLine(
                    color = AncientAmber,
                    start = Offset(playerX - pRadius * 1.1f, playerY + pRadius),
                    end = Offset(playerX - pRadius * 1.1f, playerY - pRadius * 1.8f),
                    strokeWidth = 3f
                )
                // Staff crystal core
                drawCircle(
                    color = MysticCyan,
                    radius = 4f,
                    center = Offset(playerX - pRadius * 1.1f, playerY - pRadius * 1.8f)
                )
            }
            "WARRIOR" -> {
                // Iron Shield
                drawCircle(
                    color = Color.Gray,
                    radius = pRadius * 0.6f,
                    center = Offset(playerX + pRadius * 1.1f, playerY + pRadius * 0.2f)
                )
                drawCircle(
                    color = Color.LightGray,
                    radius = pRadius * 0.4f,
                    center = Offset(playerX + pRadius * 1.1f, playerY + pRadius * 0.2f)
                )
            }
            "ROGUE" -> {
                // Rogue hood face slit (Two bright eyes)
                drawCircle(color = Color.Black, radius = pRadius * 0.5f, center = Offset(playerX, playerY - pRadius * 0.2f))
                drawCircle(color = RadiantGreen, radius = 2.5f, center = Offset(playerX - 4f, playerY - pRadius * 0.2f))
                drawCircle(color = RadiantGreen, radius = 2.5f, center = Offset(playerX + 4f, playerY - pRadius * 0.2f))
            }
        }
    }
}
