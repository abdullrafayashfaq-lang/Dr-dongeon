package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerStats
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    stats: PlayerStats?,
    onStartGame: (name: String, charClass: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nameInput by remember { mutableStateOf("Hero") }
    var selectedClass by remember { mutableStateOf("WIZARD") } // WIZARD, ROGUE, WARRIOR

    // Dot grid background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkObisidan)
            .drawBehind {
                val step = 24.dp.toPx()
                val radius = 1.0.dp.toPx()
                val gridColor = RadiantGreen // #D0BCFF Lavender
                var x = 0f
                while (x < size.width) {
                    var y = 0f
                    while (y < size.height) {
                        drawCircle(
                            color = gridColor,
                            radius = radius,
                            center = androidx.compose.ui.geometry.Offset(x, y),
                            alpha = 0.08f
                        )
                        y += step
                    }
                    x += step
                }
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle Brand Ribbon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SlateGray.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(RadiantGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FLOOR CHAMBERS ONLINE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = RadiantGreen,
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title Header Emblem Card (Matching rounded-[32px] in HTML)
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateGray),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "DUNGEON CRYPTA",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = PureWhite,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "LOGIC MAZE CHAMPIONSHIP",
                        fontSize = 11.sp,
                        color = RadiantGreen,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Deduce pathways, align energy crystals, weigh relic keys, and outsmart riddle wards to escape the deep chambers.",
                        fontSize = 11.sp,
                        color = MutedText,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Choose Class Section
            Text(
                text = "SELECT YOUR CONQUEROR CLASS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MutedText,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ClassBadgeCard(
                    className = "WIZARD",
                    badge = "🔮",
                    desc = "+2 Elixirs initially",
                    isSelected = (selectedClass == "WIZARD"),
                    onSelect = { selectedClass = "WIZARD" },
                    modifier = Modifier.weight(1f)
                )
                ClassBadgeCard(
                    className = "ROGUE",
                    badge = "🗡️",
                    desc = "Starts with 50 gold",
                    isSelected = (selectedClass == "ROGUE"),
                    onSelect = { selectedClass = "ROGUE" },
                    modifier = Modifier.weight(1f)
                )
                ClassBadgeCard(
                    className = "WARRIOR",
                    badge = "🛡️",
                    desc = "Has Max 140 HP",
                    isSelected = (selectedClass == "WARRIOR"),
                    onSelect = { selectedClass = "WARRIOR" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Name inputs with premium outline colours
            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 12) nameInput = it },
                label = { Text("Challenger Character Name", color = MutedText, fontSize = 11.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = MutedText,
                    focusedBorderColor = RadiantGreen,
                    unfocusedBorderColor = SlateGray,
                    focusedContainerColor = DeepCharcoal.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Enter Dungeon Trigger Button (Modern 2xl visual shadow button shape)
            Button(
                onClick = { onStartGame(nameInput.ifEmpty { "Lothar" }, selectedClass) },
                colors = ButtonDefaults.buttonColors(containerColor = RadiantGreen),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "DESCEND INTO CRYPTS",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Lifetime stats block
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateGray),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "🏆 ANCIENT CONQUEROR STATS",
                        fontSize = 10.sp,
                        color = RadiantGreen,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatLabelValue("Total Trials", "${stats?.totalGames ?: 0}")
                        StatLabelValue("Escapes", "${stats?.totalWins ?: 0}")
                        StatLabelValue("Altars Solved", "${stats?.puzzlesSolved ?: 0}")
                        StatLabelValue("Best Score", "${stats?.highScore ?: 0}g")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ClassBadgeCard(
    className: String,
    badge: String,
    desc: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0xFF201B30) else DeepCharcoal)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) RadiantGreen else SlateGray,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelect() }
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(badge, fontSize = 24.sp)
            Text(
                text = className,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) RadiantGreen else PureWhite
            )
            Text(
                text = desc,
                fontSize = 8.5.sp,
                color = MutedText,
                textAlign = TextAlign.Center,
                lineHeight = 11.sp
            )
        }
    }
}

@Composable
fun StatLabelValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = MutedText, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PureWhite)
    }
}
