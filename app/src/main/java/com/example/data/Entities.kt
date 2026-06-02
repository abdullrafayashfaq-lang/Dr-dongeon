package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStats(
    @PrimaryKey val profileId: Int = 1,
    val characterName: String = "Lothar",
    val characterClass: String = "WIZARD", // WIZARD (more hints), ROGUE (more gold), WARRIOR (more HP)
    val totalGames: Int = 0,
    val totalWins: Int = 0,
    val puzzlesSolved: Int = 0,
    val highScore: Int = 0,
    val level: Int = 1,
    val xp: Int = 0
)

@Entity(tableName = "dungeon_runs")
data class DungeonRun(
    @PrimaryKey val runId: Int = 1,
    val isActive: Boolean = false,
    val levelIndex: Int = 1,
    val playerHp: Int = 100,
    val maxHp: Int = 100,
    val gold: Int = 0,
    val currentX: Int = 2,
    val currentY: Int = 4,
    val seed: Long = 42L,
    val hasMasterKey: Boolean = false,
    val hasGoldKey: Boolean = false,
    val inventoryJson: String = "[]", // Stores JSON array of items (e.g., ["ELIXIR", "HINT_SCROLL"])
    val isGameOver: Boolean = false,
    val isLevelCompleted: Boolean = false,
    val gameLogs: String = "Welcome to the crypt! Find the puzzle chambers.\n"
)

@Entity(tableName = "dungeon_rooms")
data class DungeonRoom(
    @PrimaryKey val id: String, // format: "x,y"
    val x: Int,
    val y: Int,
    val roomType: String, // START, EXIT, CHEST, PUZZLE_LIAR, PUZZLE_WEIGHT, PUZZLE_PIPE, TRAP, EMPTY
    val isExplored: Boolean = false,
    val isSolved: Boolean = false,
    val isLooted: Boolean = false,
    val northDoorType: String = "WALL", // WALL, OPEN, LOCKED_GOLD, LOCKED_MASTER
    val southDoorType: String = "WALL",
    val eastDoorType: String = "WALL",
    val westDoorType: String = "WALL",
    val puzzleDataJson: String = "" // Holds procedural config for the specific puzzle
)
