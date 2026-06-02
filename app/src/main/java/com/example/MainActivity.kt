package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.ui.GameViewModel
import com.example.ui.GameViewModelFactory
import com.example.ui.components.PuzzleDialog
import com.example.ui.screens.DungeonScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Rig up the Room Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = GameRepository(database.dungeonDao())
        val factory = GameViewModelFactory(repository)

        setContent {
            MyApplicationTheme {
                // 2. Fetch the Game View Model with simple factory
                val viewModel: GameViewModel = viewModel(factory = factory)
                
                val stats by viewModel.playerStats.collectAsState()
                val run by viewModel.currentRun.collectAsState()
                val rooms by viewModel.allRooms.collectAsState()
                val activePuzzle by viewModel.activePuzzle.collectAsState()
                val currentRoom by viewModel.currentRoom.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    // 3. Simple State-based Screen Router
                    if (run != null && run!!.isActive) {
                        DungeonScreen(
                            run = run,
                            rooms = rooms,
                            currentRoom = currentRoom,
                            characterClass = stats?.characterClass ?: "WIZARD",
                            onMove = { dir -> viewModel.move(dir) },
                            onInteract = { viewModel.loadPuzzleOfCurrentRoom() },
                            onLoot = { viewModel.lootChest() },
                            onDrinkPotion = { viewModel.consumeElixir() },
                            onNextLevel = { viewModel.clickNextLevel() },
                            onQuit = { viewModel.startGame("", "WIZARD") }, // Resets current game active status
                            modifier = Modifier.padding(innerPadding)
                        )

                        // 4. Overlaid Puzzle Dialogue modal
                        activePuzzle?.let { puzzle ->
                            PuzzleDialog(
                                puzzle = puzzle,
                                onClose = { viewModel.closePuzzle() },
                                onStatueSelected = { idx -> viewModel.selectLiarStatue(idx) },
                                onRotateConduit = { id -> viewModel.rotateConduitPart(id) },
                                onPlaceWeight = { relic -> viewModel.placeWeightRelic(relic) },
                                onClearWeights = { viewModel.clearWeightLayout() },
                                onSubmitPatternCode = { code -> viewModel.submitCombinationCode(code) },
                                onAnswerTrapRiddle = { idx -> viewModel.answerTrapRiddle(idx) }
                            )
                        }
                    } else {
                        HomeScreen(
                            stats = stats,
                            onStartGame = { name, charClass ->
                                viewModel.startGame(name, charClass)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
