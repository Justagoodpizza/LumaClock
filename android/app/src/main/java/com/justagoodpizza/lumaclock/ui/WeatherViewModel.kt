package com.justagoodpizza.lumaclock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.justagoodpizza.lumaclock.model.Coordinate
import com.justagoodpizza.lumaclock.model.Place
import com.justagoodpizza.lumaclock.model.PlaceStorage
import com.justagoodpizza.lumaclock.model.WeatherServiceException
import com.justagoodpizza.lumaclock.model.WeatherSnapshot
import com.justagoodpizza.lumaclock.service.LocationProvider
import com.justagoodpizza.lumaclock.service.WeatherService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.UUID

/**
 * Owns the active place, location permission flow, and weather loading state.
 * Ports the iOS WeatherStore.
 */
class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    data class UiState(
        val snapshot: WeatherSnapshot? = null,
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
        val placeName: String = "Current Location",
        val placeSubtitle: String = "",
        val isUsingCurrentLocation: Boolean = true,
        val awaitingLocationPermission: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val provider = LocationProvider(application)
    private val service = WeatherService()
    private var activeCoordinate: Coordinate? = null
    private var requestID = UUID.randomUUID()
    private var hasStarted = false

    init {
        provider.onLocation = { coordinate -> handleLocation(coordinate) }
        provider.onFailure = { message -> handleLocationFailure(message) }
    }

    /** Loads the saved city if there is one; otherwise asks for the device location. */
    fun start() {
        if (hasStarted) return
        hasStarted = true

        val saved = PlaceStorage.load(getApplication())
        if (saved != null) {
            activate(saved)
        } else {
            useCurrentLocation()
        }
    }

    /** Switches to a searched city and remembers it for next launch. */
    fun select(place: Place) {
        PlaceStorage.save(getApplication(), place)
        activate(place)
    }

    /** Switches back to GPS weather and forgets the saved city. */
    fun useCurrentLocation() {
        PlaceStorage.clear(getApplication())
        activeCoordinate = null
        requestID = UUID.randomUUID()
        _state.update {
            it.copy(
                isUsingCurrentLocation = true,
                placeName = "Current Location",
                placeSubtitle = "",
                snapshot = null,
                errorMessage = null,
                isLoading = true,
                awaitingLocationPermission = false
            )
        }
        ensurePermissionThenRequest()
    }

    /** Re-fetches the active place. Safe to call from pull-to-refresh or buttons. */
    fun reload() {
        val coordinate = activeCoordinate
        if (coordinate != null) {
            viewModelScope.launch { loadWeather(coordinate) }
        } else if (_state.value.isUsingCurrentLocation) {
            requestID = UUID.randomUUID()
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            ensurePermissionThenRequest()
        }
    }

    /** Refreshes data older than ten minutes when the app returns to the foreground. */
    fun refreshIfStale() {
        val current = _state.value
        if (!hasStarted || current.isLoading || activeCoordinate == null) return

        val snapshot = current.snapshot
        if (snapshot != null) {
            if (System.currentTimeMillis() - snapshot.fetchedAtMillis > 600_000) {
                reload()
            }
        } else if (current.errorMessage != null) {
            reload()
        }
    }

    /** Called by the UI after the runtime location permission dialog resolves. */
    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(awaitingLocationPermission = false) }
        if (granted) {
            if (_state.value.isUsingCurrentLocation) {
                provider.requestLocation()
            }
        } else {
            _state.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Location access is off. Choose a city to see its weather."
                )
            }
        }
    }

    private fun ensurePermissionThenRequest() {
        if (provider.hasPermission()) {
            provider.requestLocation()
        } else {
            _state.update { it.copy(awaitingLocationPermission = true) }
        }
    }

    private fun activate(place: Place) {
        activeCoordinate = Coordinate(latitude = place.latitude, longitude = place.longitude)
        requestID = UUID.randomUUID()
        _state.update {
            it.copy(
                isUsingCurrentLocation = false,
                placeName = place.name,
                placeSubtitle = place.subtitle,
                snapshot = null,
                errorMessage = null,
                isLoading = true,
                awaitingLocationPermission = false
            )
        }
        val coordinate = activeCoordinate ?: return
        viewModelScope.launch { loadWeather(coordinate) }
    }

    private fun handleLocation(coordinate: Coordinate) {
        if (!_state.value.isUsingCurrentLocation) return
        activeCoordinate = coordinate
        viewModelScope.launch { loadWeather(coordinate) }
    }

    private fun handleLocationFailure(message: String) {
        if (!_state.value.isUsingCurrentLocation) return
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    private suspend fun loadWeather(coordinate: Coordinate) {
        val id = requestID
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        val result = try {
            service.fetchWeather(coordinate.latitude, coordinate.longitude)
        } catch (error: Exception) {
            if (requestID != id) return
            _state.update {
                it.copy(isLoading = false, errorMessage = friendlyMessageFor(error))
            }
            return
        }

        if (requestID != id) return
        _state.update { it.copy(snapshot = result, isLoading = false) }
    }

    companion object {
        fun friendlyMessageFor(error: Throwable): String = when (error) {
            is WeatherServiceException ->
                error.message ?: "Couldn't load the weather right now. Please try again."
            is java.net.SocketTimeoutException ->
                "The weather service took too long to respond. Try again."
            is UnknownHostException, is ConnectException ->
                "Couldn't reach the weather service. Try again in a moment."
            is java.io.IOException ->
                "You're offline. Reconnect and try again."
            else ->
                "Couldn't load the weather right now. Please try again."
        }
    }
}