package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DungeonDao {
    @Query("SELECT * FROM player_stats WHERE profileId = 1 LIMIT 1")
    fun getPlayerStatsFlow(): Flow<PlayerStats?>

    @Query("SELECT * FROM player_stats WHERE profileId = 1 LIMIT 1")
    suspend fun getPlayerStatsDirect(): PlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerStats(stats: PlayerStats)

    @Update
    suspend fun updatePlayerStats(stats: PlayerStats)

    @Query("SELECT * FROM dungeon_runs WHERE runId = 1 LIMIT 1")
    fun getDungeonRunFlow(): Flow<DungeonRun?>

    @Query("SELECT * FROM dungeon_runs WHERE runId = 1 LIMIT 1")
    suspend fun getDungeonRunDirect(): DungeonRun?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDungeonRun(run: DungeonRun)

    @Update
    suspend fun updateDungeonRun(run: DungeonRun)

    @Query("SELECT * FROM dungeon_rooms")
    fun getAllRoomsFlow(): Flow<List<DungeonRoom>>

    @Query("SELECT * FROM dungeon_rooms WHERE id = :id LIMIT 1")
    suspend fun getRoomById(id: String): DungeonRoom?

    @Query("SELECT * FROM dungeon_rooms WHERE x = :x AND y = :y LIMIT 1")
    suspend fun getRoomAt(x: Int, y: Int): DungeonRoom?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<DungeonRoom>)

    @Update
    suspend fun updateRoom(room: DungeonRoom)

    @Query("DELETE FROM dungeon_rooms")
    suspend fun clearRooms()
}
