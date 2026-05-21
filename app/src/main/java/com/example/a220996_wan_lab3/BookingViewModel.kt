package com.example.a220996_wan_lab3

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ── Component 5: ViewModel (calls repository, exposes StateFlow) ───────────
class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookingRepository

    // ── StateFlow exposes booking history to UI ────────────────────────────
    val bookingHistory: StateFlow<List<BookingEntity>>

    init {
        val dao = BookingDatabase.getDatabase(application).bookingDao()
        repository = BookingRepository(dao)
        bookingHistory = repository.allBookings.stateIn(
            scope         = viewModelScope,
            started       = SharingStarted.WhileSubscribed(5000),
            initialValue  = emptyList()
        )
    }

    // ── Current booking form data (still uses mutableStateOf) ─────────────
    var bookingData by mutableStateOf(BookingData())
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

    // ── Save confirmed booking to Room database ────────────────────────────
    fun confirmBooking() {
        viewModelScope.launch {
            repository.insert(
                BookingEntity(
                    passengerName = bookingData.passengerName,
                    origin        = bookingData.origin,
                    destination   = bookingData.destination,
                    travelDate    = bookingData.travelDate,
                    serviceType   = bookingData.serviceType,
                    seatClass     = bookingData.seatClass
                )
            )
        }
    }

    fun clearBooking() {
        bookingData = BookingData()
    }

    fun deleteBooking(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }
}