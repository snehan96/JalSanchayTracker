package com.mindmatrix.jalsanchaytracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RainfallDao {
    @Insert
    suspend fun insert(entry: RainfallEntry)

    @Query("SELECT * FROM rainfall_entries ORDER BY id DESC")
    fun getAllEntries(): Flow<List<RainfallEntry>>

    @Delete
    suspend fun delete(entry: RainfallEntry)
}