package com.example.a220996_wan_lab3

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


// ── Component 5: ViewModel (calls repository, exposes StateFlow) ───────────
class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookingRepository
    private val firestoreRepository = FirestoreRepository()

    private val _reports = MutableStateFlow<List<DisruptionReport>>(emptyList())
    val reports: StateFlow<List<DisruptionReport>> = _reports.asStateFlow()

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

    // Load reports from Firestore
    fun loadReports() {
        viewModelScope.launch {
            firestoreRepository.getReports().collect { reportList ->
                _reports.value = reportList
            }
        }
    }

    // Add a new report
    fun addReport(report: DisruptionReport) {
        viewModelScope.launch {
            firestoreRepository.addReport(report)
        }
    }

    // Delete a report
    fun deleteReport(id: String) {
        viewModelScope.launch {
            firestoreRepository.deleteReport(id)
        }
    }

    // ── Weather API ────────────────────────────────────────────────────────────
    private val _weatherData = MutableStateFlow<WeatherResponse?>(null)
    val weatherData: StateFlow<WeatherResponse?> = _weatherData.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    fun fetchWeather(city: String) {
        viewModelScope.launch {
            _weatherLoading.value = true
            _weatherError.value   = null
            try {
                val result = WeatherApi.service.getWeather(
                    city   = city,
                    apiKey = "343ae897a0d0e9581f37375a70e98f76"  //  key
                )
                _weatherData.value = result
            } catch (e: Exception) {
                _weatherError.value = "Could not fetch weather for $city"
            } finally {
                _weatherLoading.value = false
            }
        }
    }

    // ── GPS Location ───────────────────────────────────────────────────────────
    private val _userLocation = MutableStateFlow<UserLocation?>(null)
    val userLocation: StateFlow<UserLocation?> = _userLocation.asStateFlow()

    private val _locationLoading = MutableStateFlow(false)
    val locationLoading: StateFlow<Boolean> = _locationLoading.asStateFlow()

    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()

    fun fetchLocation(context: android.content.Context) {
        viewModelScope.launch {
            _locationLoading.value = true
            _locationError.value   = null
            try {
                val locationHelper = LocationHelper(context)
                val location       = locationHelper.getCurrentLocation()
                _userLocation.value = location
            } catch (e: Exception) {
                _locationError.value = "Could not get location. Please enable GPS."
            } finally {
                _locationLoading.value = false
            }
        }
    }
}