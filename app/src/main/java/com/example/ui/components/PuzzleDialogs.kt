package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.*
import com.example.ui.theme.*

@Composable
fun PuzzleDialog(
    puzzle: LogicPuzzle,
    onClose: () -> Unit,
    onStatueSelected: (Int) -> Unit,
    onRotateConduit: (Int) -> Unit,
    onPlaceWeight: (String) -> Unit,
    onClearWeights: () -> Unit,
    onSubmitPatternCode: (String) -> Unit,
    onAnswerTrapRiddle: (Int) -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = DarkObisidan,
            border = borderStroke(2.dp, MysticCyan)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header with glowing emblem and close button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MysticCyan)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (puzzle.puzzleType) {
                                "PUZZLE_LIAR" -> "THE TRUTH ALTAR"
                                "PUZZLE_PIPE" -> "ENERGY FLOW MATRIX"
                                "PUZZLE_WEIGHT" -> "PEDESTAL MASS BALANCER"
                                "PUZZLE_PATTERN" -> "STONE CIPHER DECODER"
                                else -> "DANGER! TRAP DISARMAMENT"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MysticCyan,
                                letterSpacing = 1.5.sp
                            )
                        )
                    }

                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Altar interface",
                            tint = Color.Gray
                        )
                    }
                }

                Divider(color = Color(0xFF2C2C2C), thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                // Puzzle Contents
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (puzzle) {
                        is LiarLoverPuzzle -> {
                            LiarPuzzleView(puzzle = puzzle, onSelect = onStatueSelected)
                        }
                        is PowerGridPuzzle -> {
                            PowerGridPuzzleView(puzzle = puzzle, onRotate = onRotateConduit)
                        }
                        is WeightsPuzzle -> {
                            WeightsPuzzleView(puzzle = puzzle, onPlace = onPlaceWeight, onClear = onClearWeights)
                        }
                        is PatternLockPuzzle -> {
                            PatternLockPuzzleView(puzzle = puzzle, onSubmit = onSubmitPatternCode)
                        }
                        is TrapLogicPuzzle -> {
                            TrapRiddleView(puzzle = puzzle, onSelect = onAnswerTrapRiddle)
                        }
                    }
                }
            }
        }
    }
}

// 1. Liar Statue UI
@Composable
fun LiarPuzzleView(
    puzzle: LiarLoverPuzzle,
    onSelect: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "THE GUARDIAN TRIAL",
                    style = MaterialTheme.typography.labelMedium.copy(color = AncientAmber, fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = puzzle.questionPrompt,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText, lineHeight = 20.sp)
                )
            }
        }

        Text(
            text = "EXAMINE THE INSCRIPTIONS ON EACH PEDESTAL:",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray),
            modifier = Modifier.padding(top = 4.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(puzzle.statues.size) { index ->
                val statue = puzzle.statues[index]
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
                    border = borderStroke(1.dp, Color(0xFF262626)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        // Drawing miniature basalt gargoyle visage
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF252525))
                        ) {
                            Text(
                                text = "🗿",
                                fontSize = 24.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Statue of ${statue.name}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "\"${statue.dialog}\"",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MysticCyan,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            )
                        }

                        Button(
                            onClick = { onSelect(index) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242424)),
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            Text("TAP RUNE", fontSize = 10.sp, color = RadiantGreen)
                        }
                    }
                }
            }
        }
    }
}

// 2. Power Grid Conduit UI (Custom Rotary visual cells)
@Composable
fun PowerGridPuzzleView(
    puzzle: PowerGridPuzzle,
    onRotate: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "⚡ TAP CONDUIT CELLS TO ROTATE PATHS. Align power links from top-left SOURCE to bottom-right RECEPTOR block.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText, lineHeight = 18.sp),
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Drawing: 3x3
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth(0.9f)
                .background(Color.Black, shape = RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFF222222), shape = RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (r in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (c in 0..2) {
                            val part = puzzle.grid.firstOrNull { it.row == r && it.col == c }
                            if (part != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (part.type == "SOURCE" || part.type == "TERM") Color(0xFF1B2C1B) else Color(0xFF1A1A1A))
                                        .border(
                                            width = 1.dp,
                                            color = if (part.type == "SOURCE") RadiantGreen else if (part.type == "TERM") MysticCyan else Color(0xFF333333),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onRotate(part.id) }
                                ) {
                                    // Custom draw conduit graphics on a mini canvas to represent pipe links
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width / 2
                                        val cy = size.height / 2
                                        val ext = size.width * 0.4f
                                        val strokeW = 6f

                                        // Source always has output pointing to East
                                        if (part.type == "SOURCE") {
                                            drawCircle(RadiantGreen, radius = 10f, center = Offset(cx, cy))
                                            drawLine(RadiantGreen, Offset(cx, cy), Offset(cx + ext, cy), strokeWidth = strokeW)
                                        } 
                                        // Terminal has input matching West
                                        else if (part.type == "TERM") {
                                            drawCircle(MysticCyan, radius = 10f, center = Offset(cx, cy))
                                            drawLine(MysticCyan, Offset(cx - ext, cy), Offset(cx, cy), strokeWidth = strokeW)
                                        } 
                                        else {
                                            // Handle rotated parts nicely
                                            // I: opposite directions. If 0 deg they connect North-South. Recalculated by active dirs
                                            val dirs = part.getActiveDirs() // returns set of active directions
                                            val activeColor = RadiantGreen
                                            
                                            drawCircle(Color(0xFF333333), radius = 5f, center = Offset(cx, cy))
                                            
                                            // Draw active pipes lines
                                            if (dirs.contains(0)) drawLine(activeColor, Offset(cx, cy), Offset(cx, cy - ext), strokeWidth = strokeW)
                                            if (dirs.contains(1)) drawLine(activeColor, Offset(cx, cy), Offset(cx + ext, cy), strokeWidth = strokeW)
                                            if (dirs.contains(2)) drawLine(activeColor, Offset(cx, cy), Offset(cx, cy + ext), strokeWidth = strokeW)
                                            if (dirs.contains(3)) drawLine(activeColor, Offset(cx, cy), Offset(cx - ext, cy), strokeWidth = strokeW)
                                        }
                                    }

                                    // Small letter help
                                    val txt = when (part.type) {
                                        "SOURCE" -> "SRC"
                                        "TERM" -> "OUT"
                                        "L" -> "◺"
                                        "I" -> "┃"
                                        else -> ""
                                    }
                                    
                                    if (part.type == "SOURCE" || part.type == "TERM") {
                                        Text(
                                            text = txt,
                                            fontSize = 9.sp,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(4.dp).align(Alignment.BottomCenter)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(64.dp))
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "TAP CHIPS TO ROTATE 90°",
            style = MaterialTheme.typography.labelSmall.copy(color = RadiantGreen, fontWeight = FontWeight.Bold)
        )
    }
}

// 3. Logic Weight Balance UI
@Composable
fun WeightsPuzzleView(
    puzzle: WeightsPuzzle,
    onPlace: (String) -> Unit,
    onClear: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Ancient clue scroll scrollbox
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1C15)),
            border = borderStroke(1.dp, AncientAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "📝 TRANSLATED HEIRLOOM SCROLLS:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = AncientAmber,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                puzzle.clues.forEach { clue ->
                    Text(
                        text = "• ${clue.replace("**", "")}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MutedText,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }

        // Active selection plates status
        Text(
            text = "PRESSURE PLATES ARRANGEMENT:",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (i in 0 until 4) {
                val relic = puzzle.currentSelections.getOrNull(i) ?: ""
                val plateNum = i + 1
                val densityText = when (plateNum) {
                    1 -> "HEAVIEST (4)"
                    2 -> "HEAVY (3)"
                    3 -> "MEDIUM (2)"
                    4 -> "LIGHTEST (1)"
                    else -> ""
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                    border = borderStroke(1.dp, if (relic.isNotEmpty()) AncientAmber else Color(0xFF2C2C2C)),
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "PLATE $plateNum",
                            fontSize = 8.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        
                        if (relic.isNotEmpty()) {
                            Text(relic, fontSize = 11.sp, color = AncientAmber, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text("⚖️", fontSize = 14.sp)
                        } else {
                            Text("[EMPTY]", fontSize = 9.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Text(
                            text = densityText,
                            fontSize = 7.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Action controls
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "AVAILABLE RELIC PIECES:",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
            )

            Button(
                onClick = onClear,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242017)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "", size = 12.dp, tint = AncientAmber)
                Spacer(modifier = Modifier.width(4.dp))
                Text("RESET PLATES", fontSize = 9.sp, color = AncientAmber)
            }
        }

        // List available items that haven't been placed yet
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (relic in puzzle.items) {
                val isPlaced = puzzle.currentSelections.contains(relic)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPlaced) Color(0xFF0C0C0C) else Color(0xFF1C1C1C))
                        .border(1.dp, if (isPlaced) Color(0xFF222222) else AncientAmber, RoundedCornerShape(8.dp))
                        .clickable(!isPlaced) { onPlace(relic) }
                ) {
                    Text(
                        text = relic,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlaced) Color.DarkGray else PureWhite
                    )
                }
            }
        }
    }
}

// 4. Pattern combination lock UI
@Composable
fun PatternLockPuzzleView(
    puzzle: PatternLockPuzzle,
    onSubmit: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            border = borderStroke(1.dp, MysticCyan),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                item {
                    Text(
                        text = "ANCIENT STONE INSCRIPTION SLABS:",
                        style = MaterialTheme.typography.labelSmall.copy(color = MysticCyan, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = puzzle.clueImage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MutedText,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "INSTRUCTION PROTOCOL:",
                    style = MaterialTheme.typography.labelSmall.copy(color = AncientAmber, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = puzzle.instructions,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText, lineHeight = 16.sp)
                )
            }
        }

        // Numeric entry dialer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { if (it.length <= 6) textInput = it },
                label = { Text("Enter 4-Digit Dial Sequence", color = Color.Gray, fontSize = 11.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = MutedText,
                    focusedBorderColor = MysticCyan,
                    unfocusedBorderColor = Color(0xFF3C3C3C)
                ),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = { onSubmit(textInput) },
                colors = ButtonDefaults.buttonColors(containerColor = MysticCyan),
                modifier = Modifier.height(56.dp)
            ) {
                Text("SUBMIT DIALS", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

// 5. Sphinx Riddle Trap view UI
@Composable
fun TrapRiddleView(
    puzzle: TrapLogicPuzzle,
    onSelect: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1C1C)),
            border = borderStroke(1.dp, RedLava),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🚨 SENSORS ALERT: SECURE TRAP CHAMBER",
                    style = MaterialTheme.typography.labelSmall.copy(color = RedLava, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = puzzle.prompt,
                    style = MaterialTheme.typography.bodyMedium.copy(color = PureWhite, lineHeight = 18.sp)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SPHINX ENCRYPTION ENIGMA:",
                    style = MaterialTheme.typography.labelSmall.copy(color = AncientAmber, fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = puzzle.riddle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = PureWhite,
                        lineHeight = 22.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                )
            }
        }

        Text(
            text = "DEDUCT AND DECODE THE TRUTHFUL PATHWAY:",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(puzzle.choices.size) { index ->
                val choice = puzzle.choices[index]
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF181515))
                        .border(1.dp, Color(0xFF3A2424), RoundedCornerShape(8.dp))
                        .clickable { onSelect(index) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF331C1C))
                        ) {
                            Text(
                                text = ('A' + index).toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RedLava
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = choice,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MutedText,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

// Utility stroke border
private fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) =
    androidx.compose.foundation.BorderStroke(width, color)

// Simple helper icon sizing
@Composable
private fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp,
    tint: Color
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
