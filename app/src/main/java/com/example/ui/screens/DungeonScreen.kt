package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DungeonRoom
import com.example.data.DungeonRun
import com.example.ui.components.DuoDungeonCanvas
import com.example.ui.components.MiniMap
import com.example.ui.theme.*

@Composable
fun DungeonScreen(
    run: DungeonRun?,
    rooms: List<DungeonRoom>,
    currentRoom: DungeonRoom?,
    characterClass: String,
    onMove: (String) -> Unit,
    onInteract: () -> Unit,
    onLoot: () -> Unit,
    onDrinkPotion: () -> Unit,
    onNextLevel: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (run == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RadiantGreen)
        }
        return
    }

    // Parse elixirs safely
    val potionCount = try {
        val raw = run.inventoryJson.trim()
        val list = mutableListOf<String>()
        if (raw.startsWith("[") && raw.length > 2) {
            val cleaned = raw.substring(1, raw.length - 1)
            cleaned.split(",").map { it.replace("\"", "").trim() }.forEach {
                if (it.isNotEmpty()) list.add(it)
            }
        }
        list.count { it == "ELIXIR" }
    } catch (e: Exception) {
        0
    }

    // Auto scrolling for combat console logs
    val logsList = run.gameLogs.trim().split("\n")
    val listState = rememberLazyListState()
    LaunchedEffect(logsList.size) {
        if (logsList.isNotEmpty()) {
            listState.animateScrollToItem(logsList.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkObisidan)
            .padding(14.dp)
    ) {
        // --- 1. HUD Status Ribbon ---
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateGray),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // HP Metrics progress bar (Vitality theme soft rose-red)
                Column(modifier = Modifier.weight(1.4f)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💖 Vitality".uppercase(),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RedLava,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${run.playerHp}/${run.maxHp} HP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { run.playerHp.toFloat() / run.maxHp.toFloat() },
                        color = RedLava,
                        trackColor = Color(0xFF2E3036),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Stats gold and current dungeon depths
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.1f)
                ) {
                    // Gold count
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ESSENCE", fontSize = 7.sp, color = MutedText, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        Text("💰 ${run.gold}g", fontSize = 11.sp, color = AncientAmber, fontWeight = FontWeight.Bold)
                    }

                    // Level depth
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DEPTH", fontSize = 7.sp, color = MutedText, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        Text("LVL ${run.levelIndex}", fontSize = 11.sp, color = MysticCyan, fontWeight = FontWeight.Bold)
                    }

                    // Key inventory indicators
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (run.hasGoldKey) {
                            Text("🔑", fontSize = 13.sp)
                        }
                        if (run.hasMasterKey) {
                            Text("🌟", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // --- 2. Main Visual Viewport (Interactive 2D Dungeon Layout) ---
        // Styled with standard subtle dot grids
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0F1115))
                .border(1.5.dp, SlateGray, shape = RoundedCornerShape(28.dp))
                .drawBehind {
                    val step = 20.dp.toPx()
                    val radius = 0.8.dp.toPx()
                    val gridColor = RadiantGreen
                    var x = 0f
                    while (x < size.width) {
                        var y = 0f
                        while (y < size.height) {
                            drawCircle(
                                color = gridColor,
                                radius = radius,
                                center = androidx.compose.ui.geometry.Offset(x, y),
                                alpha = 0.04f
                            )
                            y += step
                        }
                        x += step
                    }
                }
                .padding(4.dp)
        ) {
            if (currentRoom != null) {
                DuoDungeonCanvas(
                    room = currentRoom,
                    characterClass = characterClass,
                    onInteractiveTap = {
                        if (currentRoom.roomType == "CHEST" && !currentRoom.isLooted) {
                            onLoot()
                        } else if (currentRoom.roomType.startsWith("PUZZLE") || currentRoom.roomType == "TRAP") {
                            onInteract()
                        }
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("WARPS LOST IN INTERSTELLAR CRYPT", color = RedLava, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 3. Split Command Panel (Minimap + Console Logs + DPad) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // LEFT PANEL: MiniMap
            MiniMap(
                rooms = rooms,
                currentX = run.currentX,
                currentY = run.currentY,
                modifier = Modifier
                    .width(135.dp)
                    .fillMaxHeight()
            )

            // RIGHT PANEL: Log Terminal console + D-Pad inside a split row
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Console terminal logs Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(Color(0xFF0C0D10), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, SlateGray, shape = RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items = logsList) { log ->
                            Text(
                                text = log,
                                fontSize = 8.5.sp,
                                color = when {
                                    log.contains("✅") || log.contains("ESC") -> RadiantGreen
                                    log.contains("💥") || log.contains("💀") -> RedLava
                                    log.contains("🔑") || log.contains("Loot") -> AncientAmber
                                    else -> MutedText
                                },
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Action + direction layout row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tactile interactive button bar
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1.1f)
                    ) {
                        if (currentRoom != null) {
                            if (currentRoom.roomType == "CHEST" && !currentRoom.isLooted) {
                                Button(
                                    onClick = onLoot,
                                    colors = ButtonDefaults.buttonColors(containerColor = RadiantGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.fillMaxWidth().height(28.dp)
                                ) {
                                    Text("OPEN CHEST", fontSize = 8.5.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            } else if ((currentRoom.roomType.startsWith("PUZZLE") || currentRoom.roomType == "TRAP") && !currentRoom.isSolved) {
                                Button(
                                    onClick = onInteract,
                                    colors = ButtonDefaults.buttonColors(containerColor = MysticCyan),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.fillMaxWidth().height(28.dp)
                                ) {
                                    Text("ACTIVATE RUNE", fontSize = 8.5.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Drink Elixir
                        Button(
                            onClick = onDrinkPotion,
                            enabled = (potionCount > 0 && run.playerHp < run.maxHp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepCharcoal,
                                disabledContainerColor = Color(0xFF14161A),
                                contentColor = RadiantGreen,
                                disabledContentColor = Color.DarkGray
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (potionCount > 0) RadiantGreen.copy(alpha = 0.4f) else SlateGray),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.fillMaxWidth().height(28.dp)
                        ) {
                            Text("DRINK POTION ($potionCount)", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }

                        // Quit trigger
                        Button(
                            onClick = onQuit,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SlateGray),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.fillMaxWidth().height(24.dp)
                        ) {
                            Text("QUIT TO SLATE", fontSize = 8.sp, color = MutedText)
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Spatial Navigation D-Pad (Layout columns/rows)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(96.dp)
                    ) {
                        // Row 1: NORTH
                        IconButton(
                            onClick = { onMove("NORTH") },
                            modifier = Modifier
                                .size(30.dp)
                                .background(DeepCharcoal, RoundedCornerShape(8.dp))
                                .border(1.dp, SlateGray, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move North", tint = PureWhite)
                        }

                        // Row 2: WEST + SOUTH + EAST
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            IconButton(
                                onClick = { onMove("WEST") },
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(DeepCharcoal, RoundedCornerShape(8.dp))
                                    .border(1.dp, SlateGray, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Move West", tint = PureWhite)
                            }

                            IconButton(
                                onClick = { onMove("SOUTH") },
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(DeepCharcoal, RoundedCornerShape(8.dp))
                                    .border(1.dp, SlateGray, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move South", tint = PureWhite)
                            }

                            IconButton(
                                onClick = { onMove("EAST") },
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(DeepCharcoal, RoundedCornerShape(8.dp))
                                    .border(1.dp, SlateGray, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Move East", tint = PureWhite)
                            }
                        }
                    }
                }
            }
        }

        // --- 4. Modals Overlays (Levels Won / Games Dead) ---
        if (run.isLevelCompleted) {
            Dialog(onDismissRequest = {}) {
                Surface(
                    color = DeepCharcoal,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, RadiantGreen),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("✨ STAGE SOLVED! ✨", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RadiantGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "You managed to decode the gate runes, bypassed the laser arrays, retrieved ancient treasures, and solved the logical paradoxes!",
                            fontSize = 11.sp,
                            color = MutedText,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNextLevel,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RadiantGreen)
                        ) {
                            Text("DESCEND DEEPER (LEVEL ${run.levelIndex + 1})", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (run.isGameOver) {
            Dialog(onDismissRequest = {}) {
                Surface(
                    color = DeepCharcoal,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, RedLava),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("💀 DEFEATED 💀", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RedLava)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Your logic shields collapsed and health charges zeroed. The locks of Dungeon Crypta claimed another victim...",
                            fontSize = 11.sp,
                            color = MutedText,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onQuit,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RedLava)
                        ) {
                            Text("RETURN TO HOME", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
