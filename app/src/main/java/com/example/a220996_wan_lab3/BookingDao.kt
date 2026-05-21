package com.example.a220996_wan_lab3

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ── Component 2: DAO Interface ─────────────────────────────────────────────
@Dao
interface BookingDao {

    // Insert a booking into database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: BookingEntity)

    // Get all bookings as a Flow (auto updates UI when data changes)
    @Query("SELECT * FROM booking_table ORDER BY id DESC")
    fun getAll(): Flow<List<BookingEntity>>

    // Optional: delete a booking
    @Query("DELETE FROM booking_table WHERE id = :id")
    suspend fun delete(id: Int)
}