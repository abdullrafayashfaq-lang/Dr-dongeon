package com.example.game

import com.example.data.DungeonRoom
import kotlin.random.Random

object DungeonGenerator {
    
    // Generates a 5x5 dungeon layout with guaranteed solvable path and logic triggers
    fun generateDungeon(levelIndex: Int, seed: Long): List<DungeonRoom> {
        val rand = Random(seed + levelIndex)
        val rooms = mutableListOf<DungeonRoom>()
        
        // Define coordinates of our 5x5 Grid (x, y)
        // 0..4, 0..4
        // START is (2, 4) at the bottom
        // EXIT is (2, 0) at the top
        
        val gridWidth = 5
        val gridHeight = 5
        
        // Let's pre-define room types for our grid
        val roomTypes = Array(gridWidth) { Array(gridHeight) { "EMPTY" } }
        
        // Solid positions
        roomTypes[2][4] = "START"
        roomTypes[2][0] = "EXIT"
        
        // Distribute important puzzle rooms
        // We need 4 puzzle types: PUZZLE_LIAR, PUZZLE_WEIGHT, PUZZLE_PIPE, TRAP, CHEST
        val puzzlePlacements = listOf(
            (1 to 3) to "PUZZLE_LIAR", // Hologram Altar
            (3 to 3) to "TRAP",         // Spike Traps / Sphinx Riddle
            (1 to 1) to "PUZZLE_PIPE", // Pipe Energy Conduit Matrix
            (3 to 1) to "PUZZLE_WEIGHT", // Crypt Weight Plate Relics
            (0 to 2) to "CHEST",        // Vault Chest (holds Health Elixirs / Gold)
            (4 to 2) to "CHEST"         // Golden chest
        )
        
        for (place in puzzlePlacements) {
            val (coords, type) = place
            val (cx, cy) = coords
            roomTypes[cx][cy] = type
        }
        
        // For remaining rooms, randomize empty or light puzzle
        for (x in 0 until gridWidth) {
            for (y in 0 until gridHeight) {
                if (roomTypes[x][y] == "EMPTY") {
                    // Small chance of trap or gold pile
                    val choice = rand.nextInt(10)
                    roomTypes[x][y] = when {
                        choice < 1 -> "TRAP"
                        choice < 3 -> "CHEST"
                        else -> "EMPTY"
                    }
                }
            }
        }
        
        // Build connectivity (doors)
        // A door exists between cell A and B if they are adjacent on the grid and within bounds.
        // We will define doors for each room.
        for (x in 0 until gridWidth) {
            for (y in 0 until gridHeight) {
                val currentType = roomTypes[x][y]
                
                // Doors configurations: WALL or OPEN or LOCKED_GOLD or LOCKED_MASTER
                var northDoor = if (y > 0) "OPEN" else "WALL"
                var southDoor = if (y < gridHeight - 1) "OPEN" else "WALL"
                var eastDoor = if (x < gridWidth - 1) "OPEN" else "WALL"
                var westDoor = if (x > 0) "OPEN" else "WALL"
                
                // Specific lock conditions to mandate logic puzzle solving:
                // 1. The Exit Portal at (2,0) is locked from the south door (2,1 -> 2,0 is LOCKED_MASTER, requiring Master Key which you get from Weight puzzle)
                if (x == 2 && y == 1) {
                    northDoor = "LOCKED_MASTER"
                }
                if (x == 2 && y == 0) {
                    southDoor = "LOCKED_MASTER"
                }
                
                // 2. The Golden Chest / puzzle rooms can have a gate
                // Let's lock the entrance to the Weight Plates at (3,1) needing a Gold Key from Liar puzzle
                if (x == 3 && y == 2) {
                    northDoor = "LOCKED_GOLD"
                }
                if (x == 3 && y == 1) {
                    southDoor = "LOCKED_GOLD"
                }
                
                // Generate state configs for the puzzles in advance
                val puzzleJson = when (currentType) {
                    "PUZZLE_LIAR" -> {
                        val puzzleObj = LiarLoverPuzzle.generate(rand.nextLong())
                        PuzzleEncoder.serialize(puzzleObj)
                    }
                    "PUZZLE_WEIGHT" -> {
                        val puzzleObj = WeightsPuzzle.generate(rand.nextLong())
                        PuzzleEncoder.serialize(puzzleObj)
                    }
                    "PUZZLE_PIPE" -> {
                        val puzzleObj = PowerGridPuzzle.generate(rand.nextLong())
                        PuzzleEncoder.serialize(puzzleObj)
                    }
                    "TRAP" -> {
                        val puzzleObj = TrapLogicPuzzle.generate(rand.nextLong())
                        PuzzleEncoder.serialize(puzzleObj)
                    }
                    else -> ""
                }
                
                rooms.add(
                    DungeonRoom(
                        id = "$x,$y",
                        x = x,
                        y = y,
                        roomType = currentType,
                        isExplored = (x == 2 && y == 4), // start room starts explored
                        isSolved = (currentType == "START" || currentType == "EMPTY" || currentType == "CHEST"),
                        isLooted = false,
                        northDoorType = northDoor,
                        southDoorType = southDoor,
                        eastDoorType = eastDoor,
                        westDoorType = westDoor,
                        puzzleDataJson = puzzleJson
                    )
                )
            }
        }
        
        return rooms
    }
}
