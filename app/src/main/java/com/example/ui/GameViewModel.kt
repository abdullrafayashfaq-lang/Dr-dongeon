package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.game.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    // Main Flows connected directly to the reactive database
    val playerStats: StateFlow<PlayerStats?> = repository.playerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentRun: StateFlow<DungeonRun?> = repository.currentRun
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allRooms: StateFlow<List<DungeonRoom>> = repository.allRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently active logic puzzle overlay state
    private val _activePuzzle = MutableStateFlow<LogicPuzzle?>(null)
    val activePuzzle: StateFlow<LogicPuzzle?> = _activePuzzle.asStateFlow()

    // Helper to keep track of current room matching coordinates
    val currentRoom: StateFlow<DungeonRoom?> = combine(allRooms, currentRun) { rooms, run ->
        if (run == null) null
        else rooms.firstOrNull { it.x == run.currentX && it.y == run.currentY }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun startGame(playerName: String, characterClass: String) {
        viewModelScope.launch {
            repository.startNewGame(playerName, characterClass)
            _activePuzzle.value = null
        }
    }

    fun move(direction: String) {
        viewModelScope.launch {
            repository.movePlayer(direction)
            // Auto close puzzle and examine new room
            _activePuzzle.value = null
        }
    }

    fun lootChest() {
        viewModelScope.launch {
            repository.lootChest()
        }
    }

    fun consumeElixir() {
        viewModelScope.launch {
            repository.useHealthPotion()
        }
    }

    fun clickNextLevel() {
        viewModelScope.launch {
            repository.proceedToNextLevel()
            _activePuzzle.value = null
        }
    }

    // Triggered when client interacts or launches a puzzle in their current room
    fun loadPuzzleOfCurrentRoom() {
        val room = currentRoom.value ?: return
        if (room.isSolved && room.roomType != "TRAP") return // Already disarmed/solved
        
        val puzzleObj = PuzzleEncoder.deserialize(room.roomType, room.puzzleDataJson)
        _activePuzzle.value = puzzleObj
    }

    fun closePuzzle() {
        _activePuzzle.value = null
    }

    // Interactive action: Player selects statue index in Liar/Truth puzzle
    fun selectLiarStatue(selectedIndex: Int) {
        val puzzle = _activePuzzle.value as? LiarLoverPuzzle ?: return
        viewModelScope.launch {
            if (selectedIndex == puzzle.targetStatueIndex) {
                // Succeeded! Key found
                repository.solveRoomPuzzle(
                    customRewards = "The chosen statue glows with holy sapphire light! A secret drawer clicks open inside the altar.",
                    foundKey = "GOLD"
                )
                _activePuzzle.value = null
            } else {
                // Failed! Dart Trap
                val stats = puzzle.statues.getOrNull(selectedIndex)
                val statueName = stats?.name ?: "Altar"
                repository.applyTrapDamage(
                    damage = 20,
                    explanation = "You touch $statueName's ruby eyes! Red smoke fills the air, activating dart spray traps"
                )
                _activePuzzle.value = null
            }
        }
    }

    // Interactive action: Player rotates power grid conduit tile
    fun rotateConduitPart(partId: Int) {
        val puzzle = _activePuzzle.value as? PowerGridPuzzle ?: return
        val updatedGrid = puzzle.grid.map {
            if (it.id == partId) {
                it.copy(rotation = (it.rotation + 90) % 360)
            } else it
        }
        val updatedPuzzle = puzzle.copy(grid = updatedGrid)
        _activePuzzle.value = updatedPuzzle

        // Save progress to DB room
        viewModelScope.launch {
            val room = currentRoom.value ?: return@launch
            val serialized = PuzzleEncoder.serialize(updatedPuzzle)
            repository.updateRoomStateConfig(room.copy(puzzleDataJson = serialized))

            // Verify solution
            if (updatedPuzzle.verifyConnection()) {
                repository.solveRoomPuzzle(
                    customRewards = "⚡ ELECTRUM POWER CONNECTED! Blue energy flows along the conduit pipes to disarm the vault locks."
                )
                _activePuzzle.value = null
            }
        }
    }

    // Interactive action: Player places weight plate relic
    fun placeWeightRelic(relicName: String) {
        val puzzle = _activePuzzle.value as? WeightsPuzzle ?: return
        
        // Find first empty space in currentSelections and replace with relicName
        val emptyIndex = puzzle.currentSelections.indexOfFirst { it.isEmpty() }
        if (emptyIndex == -1) return // Already full

        val newSelections = puzzle.currentSelections.toMutableList()
        newSelections[emptyIndex] = relicName

        val updatedPuzzle = puzzle.copy(currentSelections = newSelections)
        _activePuzzle.value = updatedPuzzle

        // Save progress details to DB
        viewModelScope.launch {
            val room = currentRoom.value ?: return@launch
            val serialized = PuzzleEncoder.serialize(updatedPuzzle)
            repository.updateRoomStateConfig(room.copy(puzzleDataJson = serialized))

            // Verify if all slots are filled
            if (newSelections.none { it.isEmpty() }) {
                if (updatedPuzzle.verifyLayout(newSelections)) {
                    repository.solveRoomPuzzle(
                        customRewards = "⚙️ Pressure plate gears lock into the floor perfectly! The Master Key Relic rises.",
                        foundKey = "MASTER"
                    )
                    _activePuzzle.value = null
                } else {
                    // Fail - deals damage and clears selections to restart
                    repository.applyTrapDamage(
                        damage = 15,
                        explanation = "Incorrect density weight match! Lightning surges from the pedestals"
                    )
                    // Reset puzzle selections
                    val resetPuzzle = puzzle.copy(currentSelections = List(4) { "" })
                    _activePuzzle.value = resetPuzzle
                    val resetSerialized = PuzzleEncoder.serialize(resetPuzzle)
                    repository.updateRoomStateConfig(room.copy(puzzleDataJson = resetSerialized))
                }
            }
        }
    }

    // Clear weights layout to redo
    fun clearWeightLayout() {
        val puzzle = _activePuzzle.value as? WeightsPuzzle ?: return
        val updatedPuzzle = puzzle.copy(currentSelections = List(4) { "" })
        _activePuzzle.value = updatedPuzzle

        viewModelScope.launch {
            val room = currentRoom.value ?: return@launch
            val serialized = PuzzleEncoder.serialize(updatedPuzzle)
            repository.updateRoomStateConfig(room.copy(puzzleDataJson = serialized))
        }
    }

    // Interactive action: Input combination pattern lock
    fun submitCombinationCode(code: String) {
        val puzzle = _activePuzzle.value as? PatternLockPuzzle ?: return
        viewModelScope.launch {
            if (code.trim() == puzzle.solutionCode) {
                repository.solveRoomPuzzle(
                    customRewards = "🔓 ACCESS GRANTED! The encrypted slab swings open. You found rare treasures inside context safes!"
                )
                _activePuzzle.value = null
            } else {
                repository.applyTrapDamage(
                    damage = 15,
                    explanation = "WRONG COMBINATION! High pressure toxic gas sprays from the side vents"
                )
            }
        }
    }

    // Interactive action: Answer Trap riddle
    fun answerTrapRiddle(selectedIndex: Int) {
        val puzzle = _activePuzzle.value as? TrapLogicPuzzle ?: return
        viewModelScope.launch {
            if (selectedIndex == puzzle.correctChoiceIndex) {
                repository.solveRoomPuzzle(
                    customRewards = "🛡️ Safely solved the riddle logic! Laser tripwires are short-circuited."
                )
                _activePuzzle.value = null
            } else {
                repository.applyTrapDamage(
                    damage = 22,
                    explanation = "INCORRECT DECODING! Razor spikes shoot from the slab floor traps"
                )
                _activePuzzle.value = null
            }
        }
    }
}

// Simple Factory for loading GameViewModel in Composable cleanly
class GameViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
