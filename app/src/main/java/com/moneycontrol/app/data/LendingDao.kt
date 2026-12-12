package com.moneycontrol.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LendingDao {
    @Insert
    suspend fun insert(record: LendingRecord): Long

    @Update
    suspend fun update(record: LendingRecord)

    @Delete
    suspend fun delete(record: LendingRecord)

    @Query("SELECT * FROM lending_records WHERE isSettled = 0 ORDER BY dueDate ASC")
    fun getUnsettled(): Flow<List<LendingRecord>>

    @Query("SELECT * FROM lending_records ORDER BY createdAt DESC")
    fun getAll(): Flow<List<LendingRecord>>

    @Query("SELECT * FROM lending_records WHERE dueDate BETWEEN :start AND :end AND isSettled = 0")
    suspend fun getDueBetween(start: Long, end: Long): List<LendingRecord>

    @Query("SELECT * FROM lending_records WHERE id = :id")
    suspend fun getById(id: Long): LendingRecord?
}
