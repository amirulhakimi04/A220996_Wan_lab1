package com.example.a220996_wan_lab3

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// ── Task 2: Data Class with at least 2 fields ─────────────────────────────
data class BookingData(
    val passengerName: String = "",
    val destination:   String = "",
    val origin:        String = "",
    val travelDate:    String = "",
    val serviceType:   String = "",
    val seatClass:     String = ""
)

// ── Task 2: ViewModel to hold BookingData instance ────────────────────────
class BookingViewModel : ViewModel() {

    var bookingData by mutableStateOf(BookingData())
        private set

    // 👇 Add this — stores list of confirmed bookings
    var bookingHistory by mutableStateOf(listOf<BookingData>())
        private set

    fun updatePassengerName(name: String) {
        bookingData = bookingData.copy(passengerName = name)
    }
    fun updateDestination(destination: String) {
        bookingData = bookingData.copy(destination = destination)
    }
    fun updateOrigin(origin: String) {
        bookingData = bookingData.copy(origin = origin)
    }
    fun updateTravelDate(date: String) {
        bookingData = bookingData.copy(travelDate = date)
    }
    fun updateServiceType(service: String) {
        bookingData = bookingData.copy(serviceType = service)
    }
    fun updateSeatClass(seatClass: String) {
        bookingData = bookingData.copy(seatClass = seatClass)
    }

    // 👇 Add this — saves current booking to history
    fun confirmBooking() {
        bookingHistory = bookingHistory + bookingData
    }

    fun clearBooking() {
        bookingData = BookingData()
    }
}