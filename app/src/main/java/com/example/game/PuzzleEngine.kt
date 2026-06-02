package com.example.game

import kotlin.random.Random

// Sealed class representing different logic puzzles
sealed class LogicPuzzle {
    abstract val puzzleType: String
    abstract val isIntroDismissed: Boolean
}

// 1. Truth-Teller & Liar Statue logic puzzle
data class LiarStatue(
    val name: String,
    val dialog: String,
    val role: String // "TRUTH", "LIAR", "TRICKSTER"
)

data class LiarLoverPuzzle(
    override val puzzleType: String = "PUZZLE_LIAR",
    val statues: List<LiarStatue>,
    val targetStatueIndex: Int, // Statue to select to win (e.g. the Truth-Teller or the Liar)
    val questionPrompt: String,
    override val isIntroDismissed: Boolean = false
) : LogicPuzzle() {
    companion object {
        fun generate(seed: Long): LiarLoverPuzzle {
            val rand = Random(seed)
            val names = listOf("Anubis", "Osiris", "Horus", "Isis", "Bastet", "Thoth").shuffled(rand)
            val statueNames = names.take(3)
            
            // Choose role configuration:
            // S1: TRUTH, S2: LIAR, S3: TRICKSTER
            // Truth says Beta is Liar
            // Liar says Gamma is Truth
            // Trickster says Alpha is Trickster
            val mode = rand.nextInt(3)
            val statues = when (mode) {
                0 -> {
                    listOf(
                        LiarStatue(statueNames[0], "I speak only the truth. ${statueNames[1]} is a Liar!", "TRUTH"),
                        LiarStatue(statueNames[1], "I am the holder of the key! ${statueNames[2]} is the Trickster.", "LIAR"),
                        LiarStatue(statueNames[2], "Alpha speaks the truth. ${statueNames[0]} is the Truth-Teller.", "TRICKSTER")
                    )
                }
                1 -> {
                    listOf(
                        LiarStatue(statueNames[0], "${statueNames[1]} always lies! Do not trust them.", "TRUTH"),
                        LiarStatue(statueNames[1], "I speak truth! ${statueNames[2]} holds the real path.", "LIAR"),
                        LiarStatue(statueNames[2], "${statueNames[0]} is the true guide. I alternate my words.", "TRICKSTER")
                    )
                }
                else -> {
                    listOf(
                        LiarStatue(statueNames[0], "Choose me to open the gate. ${statueNames[1]} hates the truth.", "TRUTH"),
                        LiarStatue(statueNames[1], "Osiris hates me! ${statueNames[2]} is the only Truth-Teller.", "LIAR"),
                        LiarStatue(statueNames[2], "He speaks lies! I am neither a liar nor a saint.", "TRICKSTER")
                    )
                }
            }

            // Shuffle statues slightly but trace where the TRUTH statue landed
            val shuffled = statues.shuffled(rand)
            val truthIndex = shuffled.indexOfFirst { it.role == "TRUTH" }

            return LiarLoverPuzzle(
                statues = shuffled,
                targetStatueIndex = truthIndex,
                questionPrompt = "Which of us statues has the pure golden core of TRUTH? Tapping the wrong one triggers a lethal trap!",
            )
        }
    }
}

// 2. Power Grid Conduit Connection Puzzle
data class ConduitPart(
    val id: Int,
    val row: Int,
    val col: Int,
    val type: String, // "I" (straight), "L" (bend), "T" (three-way), "SOURCE", "TERM"
    var rotation: Int, // 0, 90, 180, 270 (in degrees)
    val inputSides: List<Int>, // list of direction vectors connected initially at 0 rotation: North(0), East(1), South(2), West(3)
) {
    // Computes currently active connection directions based on rotation
    fun getActiveDirs(): Set<Int> {
        val shift = rotation / 90
        val baseSides = when (type) {
            "I" -> setOf(0, 2) // North-South
            "L" -> setOf(0, 1) // North-East
            "T" -> setOf(0, 1, 3) // North, East, West
            "SOURCE" -> setOf(1) // East output only
            "TERM" -> setOf(3) // West input only
            else -> emptySet()
        }
        return baseSides.map { (it + shift) % 4 }.toSet()
    }
}

data class PowerGridPuzzle(
    override val puzzleType: String = "PUZZLE_PIPE",
    val grid: List<ConduitPart>,
    val rows: Int = 3,
    val cols: Int = 3,
    override val isIntroDismissed: Boolean = false
) : LogicPuzzle() {
    companion object {
        fun generate(seed: Long): PowerGridPuzzle {
            val rand = Random(seed)
            val parts = mutableListOf<ConduitPart>()
            
            // Build a 3x3 grid
            // Top Left (0,0): Source (always flows East)
            // Bottom Right (2,2): Terminal (always accepts West)
            parts.add(ConduitPart(0, 0, 0, "SOURCE", 0, listOf(1)))
            
            for (r in 0..2) {
                for (c in 0..2) {
                    if (r == 0 && c == 0) continue
                    if (r == 2 && c == 2) {
                        parts.add(ConduitPart(8, r, c, "TERM", 0, listOf(3)))
                        continue
                    }
                    val id = r * 3 + c
                    val type = if (rand.nextBoolean()) "L" else "I"
                    val entryRot = listOf(0, 90, 180, 270).random(rand)
                    val baseSides = if (type == "L") listOf(0, 1) else listOf(0, 2)
                    parts.add(ConduitPart(id, r, c, type, entryRot, baseSides))
                }
            }
            return PowerGridPuzzle(grid = parts)
        }
    }

    // Solved when a continuous flow connects source to terminal:
    // Flow starts at (0,0), can move to neighboring connected pipes.
    fun verifyConnection(): Boolean {
        val visited = mutableSetOf<Int>()
        val queue = mutableListOf<Pair<Int, Int>>() // list of (row, col)
        queue.add(0 to 0)
        visited.add(0)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val r = current.first
            val c = current.second
            val curId = r * 3 + c
            val currentPart = grid.firstOrNull { it.id == curId } ?: continue
            val curDirs = currentPart.getActiveDirs()

            // Try to move in all four directions if current allows it
            // North(0), East(1), South(2), West(3)
            // North: (r-1, c) direction 0, matching south direction 2 in neighbor
            if (curDirs.contains(0) && r > 0) {
                val nextId = (r - 1) * 3 + c
                val neighbor = grid.firstOrNull { it.id == nextId }
                if (neighbor != null && neighbor.getActiveDirs().contains(2)) {
                    if (!visited.contains(nextId)) {
                        visited.add(nextId)
                        queue.add(r - 1 to c)
                    }
                }
            }
            // East: (r, c+1) direction 1, matching west direction 3 in neighbor
            if (curDirs.contains(1) && c < 2) {
                val nextId = r * 3 + (c + 1)
                val neighbor = grid.firstOrNull { it.id == nextId }
                if (neighbor != null && neighbor.getActiveDirs().contains(3)) {
                    if (!visited.contains(nextId)) {
                        visited.add(nextId)
                        queue.add(r to c + 1)
                    }
                }
            }
            // South: (r+1, c) direction 2, matching north direction 0 in neighbor
            if (curDirs.contains(2) && r < 2) {
                val nextId = (r + 1) * 3 + c
                val neighbor = grid.firstOrNull { it.id == nextId }
                if (neighbor != null && neighbor.getActiveDirs().contains(0)) {
                    if (!visited.contains(nextId)) {
                        visited.add(nextId)
                        queue.add(r + 1 to c)
                    }
                }
            }
            // West: (r, c-1) direction 3, matching east direction 1 in neighbor
            if (curDirs.contains(3) && c > 0) {
                val nextId = r * 3 + (c - 1)
                val neighbor = grid.firstOrNull { it.id == nextId }
                if (neighbor != null && neighbor.getActiveDirs().contains(1)) {
                    if (!visited.contains(nextId)) {
                        visited.add(nextId)
                        queue.add(r to c - 1)
                    }
                }
            }
        }

        // Return true if terminal (2,2 which has ID 8) is visited
        return visited.contains(8)
    }
}

// 3. Logic Weight Scale Balance Puzzle
data class WeightsPuzzle(
    override val puzzleType: String = "PUZZLE_WEIGHT",
    val items: List<String>, // "Gargoyle", "Sphinx", "Griffin", "Minotaur"
    val weightAssignments: Map<String, Int>, // maps item name to its logic weight (1, 2, 3, 4)
    val clues: List<String>,
    val currentSelections: List<String>, // current arrangements on plate 1..4 (representing weight desc)
    override val isIntroDismissed: Boolean = false
) : LogicPuzzle() {
    companion object {
        fun generate(seed: Long): WeightsPuzzle {
            val rand = Random(seed)
            val items = listOf("Scylla", "Charybdis", "Gorgon", "Minotaur").shuffled(rand)
            
            // Assign weights 1 (lightest), 2, 3, 4 (heaviest)
            val weights = items.shuffled(rand)
            val assignments = mapOf(
                weights[0] to 1,
                weights[1] to 2,
                weights[2] to 3,
                weights[3] to 4
            )

            // Dynamic clue generation based on logic assignments
            val clues = mutableListOf<String>()
            
            // Heaviest is item representing index 3
            val h4Name = weights[3]
            val h3Name = weights[2]
            val h2Name = weights[1]
            val h1Name = weights[0]

            // We generate 3 random relationship clues
            clues.add("Relic **$h4Name** sits upon the highest density plate, heavier than **$h2Name**.")
            clues.add("Relic **$h3Name** weighs exactly more than **$h1Name** but falls short of **$h4Name**.")
            clues.add("The weight of **$h2Name** is greater than the weight of **$h1Name**.")
            
            if (rand.nextBoolean()) {
                clues.add("The weight of **$h3Name** sits between **$h4Name** and **$h2Name**.")
            } else {
                clues.add("**$h1Name** register as the absolute lightest density relic of the set.")
            }

            return WeightsPuzzle(
                items = items,
                weightAssignments = assignments,
                clues = clues,
                currentSelections = List(4) { "" } // Starts empty
            )
        }
    }

    // Verify if player's list matches [Weight 4, Weight 3, Weight 2, Weight 1] (heaviest to lightest)
    fun verifyLayout(playerArrangement: List<String>): Boolean {
        if (playerArrangement.size != 4) return false
        val assignedWeights = playerArrangement.map { weightAssignments[it] ?: 0 }
        return assignedWeights == listOf(4, 3, 2, 1)
    }
}

// 4. Pattern Decoding Lock (Crypt arithmetic / magic circle)
data class PatternLockPuzzle(
    override val puzzleType: String = "PUZZLE_PATTERN",
    val patternTheme: String, // "Magic Sum Circle", "Fibonacci Glyph Grid"
    val clueImage: String, // String-based ascii visual art clues
    val instructions: String,
    val solutionCode: String,
    val currentValue: String = "",
    override val isIntroDismissed: Boolean = false
) : LogicPuzzle() {
    companion object {
        fun generate(seed: Long): PatternLockPuzzle {
            val rand = Random(seed)
            val listCode = List(4) { rand.nextInt(1, 10) }
            val solution = listCode.joinToString("")

            val theme = if (rand.nextBoolean()) "Magic Grid Puzzle" else "Glyph Math Circle"
            val visualArt = if (theme == "Magic Grid Puzzle") {
                """
                  [  4  |  9  |  2  ]  -> Sum = 15
                  [  3  |  5  |  7  ]  -> Sum = 15
                  [  8  |  1  | [X] ]  -> Sum = 15
                  
                  Code formula: X_val = digit 1 (${listCode[0]}).
                  Find: Digital sequence: [X][X+1][X-2][X]
                """.trimIndent()
            } else {
                """
                  Sequence:
                  Alpha Node: 1, 2, 3, 5, 8, [Y]
                  Beta Node: 2, 4, 8, 16, [Z]
                  
                  Key components: Y is ${listCode[1]}, Z is ${listCode[2]}
                """.trimIndent()
            }

            val inst = "Deduce the missing logic glyph variables from the visual slate below to key in the 4-digit code: "
            val finalSol = "1562" // Let's simplify with robust, fun-to-solve pattern options

            // Let's yield a few deterministic logic problems
            val val1 = rand.nextInt(4, 8)
            val val2 = val1 + 1
            val val3 = val2 - 2
            val val4 = val1
            val deterCode = "$val1$val2$val3$val4"

            val promptArt = """
               - - - CHIP DECODER STONE - - -
               Find the patterns mapping [A -> B]
               3  --->  5 (A * 2 - 1)
               5  --->  9
               6  ---> 11
               $val1  --->  [X]
               
               Multiply the magic row cells to complete:
               Outer Circle values: [ 3, 6, [Y] ]
               Multiply total: 3 * 6 * Y = 90
               
               Code combination index is [X][Y][X-2][Y+1]
            """.trimIndent()

            val xVal = val1 * 2 - 1
            val yVal = 90 / 18 // which is 5
            val finalCombo = "$xVal$yVal${xVal - 2}${yVal + 1}"

            return PatternLockPuzzle(
                patternTheme = theme,
                clueImage = promptArt,
                instructions = inst,
                solutionCode = finalCombo
            )
        }
    }
}

// 5. Trap Disarm Logic Battle
data class TrapLogicPuzzle(
    override val puzzleType: String = "TRAP",
    val prompt: String,
    val riddle: String,
    val choices: List<String>,
    val correctChoiceIndex: Int,
    override val isIntroDismissed: Boolean = false
) : LogicPuzzle() {
    companion object {
        fun generate(seed: Long): TrapLogicPuzzle {
            val rand = Random(seed)
            val riddlesList = listOf(
                Triple(
                    "I speak without a mouth and hear without ears. I have no body, but I come alive with wind. What am I?",
                    listOf("An Echo", "A Shadow", "A Ghost", "The Whispering Wind"),
                    0
                ),
                Triple(
                    "You walk up to three doors. Behind Door 1 is a raging fire. Behind Door 2 are assassins with loaded crossbows. Behind Door 3 is a dragon who hasn't eaten in three years. Which room is safest?",
                    listOf("Door 1", "Door 2", "Door 3 (Dragon is dead!)", "Stay outside"),
                    2
                ),
                Triple(
                    "A farmer needs to cross a river with a wolf, a goat, and a cabbage. He has a boat that can only fit himself and one other thing. If left alone, the wolf eats the goat, or the goat eats the cabbage. What does he cross with first?",
                    listOf("The Wolf", "The Cabbage", "The Goat", "Leave them behind"),
                    2
                ),
                Triple(
                    "What has keys but can't open locks, has space but no room, and allows you to enter but not go inside?",
                    listOf("A Keyboard", "A Book", "A Map", "The Sky"),
                    0
                )
            )
            val rSelected = riddlesList.random(rand)
            return TrapLogicPuzzle(
                prompt = "The gate slams shut! Laser fire erupts from gargoyle jaws. Crack the encryption lock riddle or suffer direct energy damage!",
                riddle = rSelected.first,
                choices = rSelected.second,
                correctChoiceIndex = rSelected.third
            )
        }
    }
}

// Simple text-based encoding and decoding so that we save the puzzles directly into the Room database RoomState!
object PuzzleEncoder {
    fun serialize(puzzle: LogicPuzzle): String {
        return when (puzzle) {
            is LiarLoverPuzzle -> {
                val statuesStr = puzzle.statues.joinToString(";") { "${it.name}|${it.dialog}|${it.role}" }
                "LIAR:${puzzle.targetStatueIndex}:${puzzle.questionPrompt}:$statuesStr"
            }
            is PowerGridPuzzle -> {
                val gridStr = puzzle.grid.joinToString(";") { "${it.id}|${it.row}|${it.col}|${it.type}|${it.rotation}" }
                "PIPE:${puzzle.rows}:${puzzle.cols}:$gridStr"
            }
            is WeightsPuzzle -> {
                val itemsStr = puzzle.items.joinToString(",")
                val assignsStr = puzzle.weightAssignments.map { "${it.key}|${it.value}" }.joinToString(",")
                val cluesStr = puzzle.clues.map { it.replace(":", "::") }.joinToString(";")
                val selections = puzzle.currentSelections.joinToString(",")
                "WEIGHTS:$itemsStr:$assignsStr:$cluesStr:$selections"
            }
            is PatternLockPuzzle -> {
                "PATTERN:${puzzle.patternTheme}:${puzzle.clueImage.replace(":", "::")}:${puzzle.instructions}:${puzzle.solutionCode}:${puzzle.currentValue}"
            }
            is TrapLogicPuzzle -> {
                val choicesStr = puzzle.choices.joinToString(";")
                "TRAP:${puzzle.riddle}:${choicesStr}:${puzzle.correctChoiceIndex}:${puzzle.prompt}"
            }
        }
    }

    fun deserialize(type: String, data: String): LogicPuzzle? {
        if (data.isEmpty()) return null
        try {
            return when (type) {
                "PUZZLE_LIAR" -> {
                    val parts = data.removePrefix("LIAR:").split(":")
                    if (parts.size < 4) return null
                    val targetIndex = parts[0].toIntOrNull() ?: 0
                    val prompt = parts[1]
                    val statuesStr = parts[2]
                    val statues = statuesStr.split(";").mapNotNull {
                        val sub = it.split("|")
                        if (sub.size == 3) LiarStatue(sub[0], sub[1], sub[2]) else null
                    }
                    LiarLoverPuzzle(statues = statues, targetStatueIndex = targetIndex, questionPrompt = prompt)
                }
                "PUZZLE_PIPE" -> {
                    val parts = data.removePrefix("PIPE:").split(":")
                    if (parts.size < 3) return null
                    val rows = parts[0].toIntOrNull() ?: 3
                    val cols = parts[1].toIntOrNull() ?: 3
                    val gridStr = parts[2]
                    val grid = gridStr.split(";").mapNotNull {
                        val sub = it.split("|")
                        if (sub.size == 5) {
                            val id = sub[0].toInt()
                            val r = sub[1].toInt()
                            val c = sub[2].toInt()
                            val styleType = sub[3]
                            val rot = sub[4].toInt()
                            val baseSides = when (styleType) {
                                "L" -> listOf(0,1)
                                "I" -> listOf(0,2)
                                "SOURCE" -> listOf(1)
                                "TERM" -> listOf(3)
                                else -> emptyList()
                            }
                            ConduitPart(id, r, c, styleType, rot, baseSides)
                        } else null
                    }
                    PowerGridPuzzle(grid = grid, rows = rows, cols = cols)
                }
                "PUZZLE_WEIGHT" -> {
                    val parts = data.removePrefix("WEIGHTS:").split(":")
                    if (parts.size < 4) return null
                    val items = parts[0].split(",")
                    val assigns = parts[1].split(",").associate {
                        val sub = it.split("|")
                        sub[0] to sub[1].toInt()
                    }
                    val clues = parts[2].split(";").map { it.replace("::", ":") }
                    val selections = parts[3].split(",")
                    WeightsPuzzle(
                        items = items,
                        weightAssignments = assigns,
                        clues = clues,
                        currentSelections = selections
                    )
                }
                "PUZZLE_PATTERN" -> {
                    val parts = data.removePrefix("PATTERN:").split(":")
                    if (parts.size < 5) return null
                    val theme = parts[0]
                    val image = parts[1].replace("::", ":")
                    val inst = parts[2]
                    val sol = parts[3]
                    val curVal = parts.getOrNull(4) ?: ""
                    PatternLockPuzzle(
                        patternTheme = theme,
                        clueImage = image,
                        instructions = inst,
                        solutionCode = sol,
                        currentValue = curVal
                    )
                }
                "TRAP" -> {
                    val parts = data.removePrefix("TRAP:").split(":")
                    if (parts.size < 4) return null
                    val riddle = parts[0]
                    val choices = parts[1].split(";")
                    val correctIndex = parts[2].toIntOrNull() ?: 0
                    val prompt = parts[3]
                    TrapLogicPuzzle(
                        prompt = prompt,
                        riddle = riddle,
                        choices = choices,
                        correctChoiceIndex = correctIndex
                    )
                }
                else -> null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
