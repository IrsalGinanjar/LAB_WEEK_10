package com.example.lab_week_10.database

import androidx.room.*

@Dao
interface TotalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(total: Total)

    @Update
    suspend fun update(total: Total)

    @Query("SELECT * FROM total WHERE id = 1")
    suspend fun getTotal(): Total?

    @Query("DELETE FROM total")
    suspend fun deleteAll()
}