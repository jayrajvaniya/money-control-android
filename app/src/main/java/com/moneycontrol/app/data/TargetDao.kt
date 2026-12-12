package com.moneycontrol.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetDao {
    @Insert
    suspend fun insert(target: Target): Long

    @Update
    suspend fun update(target: Target)

    @Delete
    suspend fun delete(target: Target)

    @Query("SELECT * FROM targets WHERE isActive = 1 ORDER BY id DESC")
    fun getActiveTargets(): Flow<List<Target>>

    @Query("SELECT * FROM targets ORDER BY id DESC")
    fun getAllTargets(): Flow<List<Target>>
}

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<Category>)

    @Delete
    suspend fun delete(category: Category)

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAll(): Flow<List<Category>>
}
