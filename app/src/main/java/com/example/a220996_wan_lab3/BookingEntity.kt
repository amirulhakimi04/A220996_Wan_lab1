package com.example.a220996_wan_lab3

import androidx.room.Entity
import androidx.room.PrimaryKey

// ── Component 1: Entity (data class for Room) ──────────────────────────────
@Entity(tableName = "booking_table")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id:            Int    = 0,    // auto generated unique ID
    val passengerName: String = "",
    val origin:        String = "",
    val destination:   String = "",
    val travelDate:    String = "",
    val serviceType:   String = "",
    val seatClass:     String = ""
)

