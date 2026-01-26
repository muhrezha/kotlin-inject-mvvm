package co.id.rezha.professional.data.repositories

import javax.inject.Inject

class LastLocationRepository @Inject constructor() {
    private var lastLocation: String = ""

    fun getLastLocation(): String = lastLocation

    fun setLastLocation(location: String) {
        lastLocation = location
    }
}