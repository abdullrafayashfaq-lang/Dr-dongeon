package com.example.data

import com.example.game.DungeonGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.random.Random

class GameRepository(private val dao: DungeonDao) {

    val playerStats: Flow<PlayerStats?> = dao.getPlayerStatsFlow()
    val currentRun: Flow<DungeonRun?> = dao.getDungeonRunFlow()
    val allRooms: Flow<List<DungeonRoom>> = dao.getAllRoomsFlow()

    // Resets database state and provisions a procedurally generated level 1 run
    suspend fun startNewGame(playerName: String, characterClass: String) = withContext(Dispatchers.IO) {
        val seed = System.currentTimeMillis()
        val levelIndex = 1
        
        // Define Class Perks: Max HP
        val maxHp = when (characterClass) {
            "WARRIOR" -> 140
            "ROGUE" -> 110
            else -> 90 // WIZARD (+2 starting hint potions)
        }
        
        // Setup initial items
        val inventory = when (characterClass) {
            "WIZARD" -> "[\"ELIXIR\", \"ELIXIR\"]"
            "WARRIOR" -> "[\"ELIXIR\"]"
            else -> "[]" // Rogue starts with 50 starting gold
        }
        val startingGold = if (characterClass == "ROGUE") 50 else 10
        
        // 1. Wipe and generate rooms
        dao.clearRooms()
        val generatedRooms = DungeonGenerator.generateDungeon(levelIndex, seed)
        dao.insertRooms(generatedRooms)
        
        // 2. Initialize current run
        val firstLogs = "--- CONQUEROR'S LOG: LEVEL $levelIndex ---\n" +
                "You, $playerName the $characterClass, step into the cold crypt.\n" +
                "You feel a pulse of logic wards throughout these walls.\n" +
                "The exit lies directly NORTH, but a master-locked gate blocks it.\n" +
                "Gather clues, solve the logical altars, and escape!\n"
        
        val newRun = DungeonRun(
            isActive = true,
            levelIndex = levelIndex,
            playerHp = maxHp,
            maxHp = maxHp,
            gold = startingGold,
            currentX = 2,
            currentY = 4, // START Room (2,4)
            seed = seed,
            hasMasterKey = false,
            hasGoldKey = false,
            inventoryJson = inventory,
            isGameOver = false,
            isLevelCompleted = false,
            gameLogs = firstLogs
        )
        dao.insertDungeonRun(newRun)
        
        // 3. Maintain Player Stats
        val existingStats = dao.getPlayerStatsDirect()
        val newStats = if (existingStats == null) {
            PlayerStats(
                characterName = playerName,
                characterClass = characterClass,
                totalGames = 1,
                totalWins = 0,
                puzzlesSolved = 0,
                highScore = startingGold,
                level = 1,
                xp = 0
            )
        } else {
            existingStats.copy(
                characterName = playerName,
                characterClass = characterClass,
                totalGames = existingStats.totalGames + 1,
                xp = existingStats.xp + 5 // Small XP for participating
            )
        }
        dao.insertPlayerStats(newStats)
    }

    // Handles movement through adjacent open doors
    suspend fun movePlayer(direction: String) = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        if (run.isGameOver || run.isLevelCompleted) return@withContext

        var tx = run.currentX
        var ty = run.currentY

        when (direction) {
            "NORTH" -> ty -= 1
            "SOUTH" -> ty += 1
            "EAST"  -> tx += 1
            "WEST"  -> tx -= 1
        }

        // Room entity checks
        val currentRoom = dao.getRoomAt(run.currentX, run.currentY) ?: return@withContext
        val destRoom = dao.getRoomAt(tx, ty) ?: return@withContext

        // Check if movement is allowed via door status
        val doorType = when (direction) {
            "NORTH" -> currentRoom.northDoorType
            "SOUTH" -> currentRoom.southDoorType
            "EAST"  -> currentRoom.eastDoorType
            "WEST"  -> currentRoom.westDoorType
            else    -> "WALL"
        }

        val logs = StringBuilder(run.gameLogs)
        var goldKeyUsed = run.hasGoldKey
        var masterKeyUsed = run.hasMasterKey

        when (doorType) {
            "WALL" -> {
                logs.append("You bump into a solid obsidian stone wall to the $direction!\n")
                dao.updateDungeonRun(run.copy(gameLogs = logs.toString()))
                return@withContext
            }
            "LOCKED_GOLD" -> {
                if (run.hasGoldKey) {
                    goldKeyUsed = false // Key consumed or unlocked
                    logs.append("The Gold Gate opens! You unlock the passage using your skeleton key.\n")
                    
                    // Unlock the door in both rooms
                    val updatedCurrent = currentRoom.copy(northDoorType = "OPEN")
                    val updatedDest = destRoom.copy(southDoorType = "OPEN")
                    dao.updateRoom(updatedCurrent)
                    dao.updateRoom(updatedDest)
                } else {
                    logs.append("The path $direction is blocked by a massive heavy GOLD GATE. A gold skull pattern glows. Solve the Eastern Altar to retrieve the key!\n")
                    dao.updateDungeonRun(run.copy(gameLogs = logs.toString()))
                    return@withContext
                }
            }
            "LOCKED_MASTER" -> {
                if (run.hasMasterKey) {
                    masterKeyUsed = false // consumed
                    logs.append("THE DUNGEON PORTAL UNLOCKS! The runes flash bright sapphire. You open the portal to freedom!\n")
                    
                    // Unlock the portal door
                    val updatedCurrent = currentRoom.copy(northDoorType = "OPEN")
                    val updatedDest = destRoom.copy(southDoorType = "OPEN")
                    dao.updateRoom(updatedCurrent)
                    dao.updateRoom(updatedDest)
                } else {
                    logs.append("A grand blue iron gate seals the portal. It demands the legendary 'Master Key Relic'. The puzzles hold the clues.\n")
                    dao.updateDungeonRun(run.copy(gameLogs = logs.toString()))
                    return@withContext
                }
            }
        }

        // Complete movement
        val updatedDestRoom = destRoom.copy(isExplored = true)
        dao.updateRoom(updatedDestRoom)

        logs.append("You step $direction into a ${updatedDestRoom.roomType} chamber.\n")
        
        // If room is trap and not solved yet, warn
        if (updatedDestRoom.roomType == "TRAP" && !updatedDestRoom.isSolved) {
            logs.append("⚠️ INTRUDER TRIGGER RAPID FIRE! A logical riddle blocks your disarm module.\n")
        }

        // If room is EXIT, mark level completed!
        val isLevelComplete = (updatedDestRoom.roomType == "EXIT")
        if (isLevelComplete) {
            logs.append("✨ ESCAPE SUCCESSFUL! You solved the dungeon trials and found the starry portal out.\n")
            
            // Gain dynamic highscore and stats update
            val stats = dao.getPlayerStatsDirect()
            if (stats != null) {
                val scoreGain = run.gold + 100 // Escape bonus
                val revisedXP = stats.xp + 50
                val revisedLevel = if (revisedXP >= stats.level * 100) stats.level + 1 else stats.level
                dao.insertPlayerStats(stats.copy(
                    totalWins = stats.totalWins + 1,
                    highScore = maxOf(stats.highScore, scoreGain),
                    xp = revisedXP,
                    level = revisedLevel
                ))
            }
        }

        dao.updateDungeonRun(run.copy(
            currentX = tx,
            currentY = ty,
            hasGoldKey = goldKeyUsed,
            hasMasterKey = masterKeyUsed,
            isLevelCompleted = isLevelComplete,
            gameLogs = logs.toString()
        ))
    }

    // Solve an active puzzle room
    suspend fun solveRoomPuzzle(customRewards: String = "", foundKey: String = "") = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        val currentRoom = dao.getRoomAt(run.currentX, run.currentY) ?: return@withContext
        if (currentRoom.isSolved) return@withContext

        val updatedRoom = currentRoom.copy(isSolved = true)
        dao.updateRoom(updatedRoom)

        val logs = StringBuilder(run.gameLogs)
        logs.append("✅ SOLVED! Crux solved: Ward disarmed safely. You gain logic sparks!\n")
        
        var goldEarned = run.gold + 40
        var xpEarned = 15
        
        var isGoldKey = run.hasGoldKey
        var isMasterKey = run.hasMasterKey

        if (foundKey == "GOLD") {
            isGoldKey = true
            logs.append("🔑 SKELETON GOLD KEY FOUND inside the matching altar.\n")
        } else if (foundKey == "MASTER") {
            isMasterKey = true
            logs.append("🌟 MASTER KEY relic extracted from the pressure weight matrices!\n")
        }

        if (customRewards.isNotEmpty()) {
            logs.append("$customRewards\n")
        }

        // Update run state
        dao.updateDungeonRun(run.copy(
            gold = goldEarned,
            hasGoldKey = isGoldKey,
            hasMasterKey = isMasterKey,
            gameLogs = logs.toString()
        ))

        // Update stats counter
        val stats = dao.getPlayerStatsDirect()
        if (stats != null) {
            dao.insertPlayerStats(stats.copy(
                puzzlesSolved = stats.puzzlesSolved + 1,
                xp = stats.xp + xpEarned
            ))
        }
    }

    // Apply logic check penalties / traps
    suspend fun applyTrapDamage(damage: Int, explanation: String) = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        val updatedHp = maxOf(0, run.playerHp - damage)
        val logs = StringBuilder(run.gameLogs)
        logs.append("💥 DETONATION! $explanation. You take $damage logic shock damage!\n")
        
        val isOver = updatedHp <= 0
        if (isOver) {
            logs.append("💀 DEATH SEQUENCE! Your logic energy depleted. You fall in the dusty corridors...\n")
        }

        dao.updateDungeonRun(run.copy(
            playerHp = updatedHp,
            isGameOver = isOver,
            gameLogs = logs.toString()
        ))
    }

    // Loots chests in a looted room
    suspend fun lootChest() = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        val room = dao.getRoomAt(run.currentX, run.currentY) ?: return@withContext
        if (room.roomType != "CHEST" || room.isLooted) return@withContext

        val updatedRoom = room.copy(isLooted = true, isSolved = true)
        dao.updateRoom(updatedRoom)

        val coins = (15..45).random()
        val itemsList = mutableListOf<String>()
        
        // Parse current inventory Json
        val currentInv = try {
            val list = mutableListOf<String>()
            val raw = run.inventoryJson.trim()
            if (raw.startsWith("[") && raw.length > 2) {
                val cleaned = raw.substring(1, raw.length - 1)
                cleaned.split(",").map { it.replace("\"", "").trim() }.forEach {
                    if (it.isNotEmpty()) list.add(it)
                }
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }

        val logs = StringBuilder(run.gameLogs)
        logs.append("🎁 Looted Treasure Chest! Found $coins shimmering gold coins.\n")
        
        // Random chance of finding Elixir
        if (Random(System.currentTimeMillis()).nextBoolean()) {
            currentInv.add("ELIXIR")
            logs.append("🧪 Found a glowing Health Elixir! (Usable to restore 40 HP in critical times).\n")
        }

        // Encode inventory array
        val newInvJson = currentInv.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }

        dao.updateDungeonRun(run.copy(
            gold = run.gold + coins,
            inventoryJson = newInvJson,
            gameLogs = logs.toString()
        ))
    }

    // Consumes health elixir
    suspend fun useHealthPotion() = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        val currentInv = try {
            val list = mutableListOf<String>()
            val raw = run.inventoryJson.trim()
            if (raw.startsWith("[") && raw.length > 2) {
                val cleaned = raw.substring(1, raw.length - 1)
                cleaned.split(",").map { it.replace("\"", "").trim() }.forEach {
                    if (it.isNotEmpty()) list.add(it)
                }
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }

        val elixIndex = currentInv.indexOf("ELIXIR")
        if (elixIndex != -1) {
            currentInv.removeAt(elixIndex)
            val healedHp = minOf(run.maxHp, run.playerHp + 45)
            val newInvJson = currentInv.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
            val logs = StringBuilder(run.gameLogs)
            logs.append("🧪 Gulp! You drank the Health Elixir, restoring 45 Logic HP.\n")

            dao.updateDungeonRun(run.copy(
                playerHp = healedHp,
                inventoryJson = newInvJson,
                gameLogs = logs.toString()
            ))
        }
    }

    // Updates puzzle internal room layout (e.g. tile positions)
    suspend fun updateRoomStateConfig(room: DungeonRoom) = withContext(Dispatchers.IO) {
        dao.updateRoom(room)
    }

    // Increases level index and generates a harder dungeon
    suspend fun proceedToNextLevel() = withContext(Dispatchers.IO) {
        val run = dao.getDungeonRunDirect() ?: return@withContext
        val nextLevel = run.levelIndex + 1
        val freshSeed = System.currentTimeMillis()

        dao.clearRooms()
        val generatedRooms = DungeonGenerator.generateDungeon(nextLevel, freshSeed)
        dao.insertRooms(generatedRooms)

        val nextLogs = "--- CONQUEROR'S LOG: LEVEL $nextLevel ---\n" +
                "You venture deeper into the Crypt, approaching Level $nextLevel.\n" +
                "The room layouts feel more twisted. New wards lock the passages.\n" +
                "Master the scale weights, complete the conduits, and survive!\n"

        dao.updateDungeonRun(run.copy(
            isActive = true,
            levelIndex = nextLevel,
            currentX = 2,
            currentY = 4,
            isLevelCompleted = false,
            seed = freshSeed,
            hasGoldKey = false,
            hasMasterKey = false,
            gameLogs = nextLogs
        ))
    }
}
