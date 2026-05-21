package com.example.a220996_wan_lab3


import kotlinx.coroutines.flow.Flow

// ── Component 4: Repository (connects ViewModel ↔ DAO) ────────────────────
class BookingRepository(private val bookingDao: BookingDao) {

    // Exposes all bookings from database to ViewModel
    val allBookings: Flow<List<BookingEntity>> = bookingDao.getAll()

    // Insert booking into database
    suspend fun insert(booking: BookingEntity) {
        bookingDao.insert(booking)
    }

    // Delete booking from database
    suspend fun delete(id: Int) {
        bookingDao.delete(id)
    }
}