package org.setu.bookshoptracker.views.mappicker

import android.content.Intent
import org.osmdroid.util.GeoPoint
import org.setu.bookshoptracker.AppData
import timber.log.Timber

class MapPickerPresenter(private val view: MapPickerView) {

    var selectedPoint: GeoPoint? = null
    var locationTitle: String = "Selected Location"

    init {
        val lat = view.intent.getDoubleExtra("latitude", 52.245954)
        val lon = view.intent.getDoubleExtra("longitude", -7.139539)
        locationTitle = view.intent.getStringExtra("title") ?: "Selected Location"
        selectedPoint = GeoPoint(lat, lon)
    }

    fun doSetLocation(point: GeoPoint) {
        selectedPoint = point
        Timber.d("Presenter: Selected location lat=${point.latitude}, lng=${point.longitude}")
        view.showSelectedMarker(point, locationTitle)
    }

    fun doConfirmLocation() {
        val point = selectedPoint ?: return
        val result = Intent()
            .putExtra("latitude", point.latitude)
            .putExtra("longitude", point.longitude)

        view.finishWithResult(result)
    }

    fun doInitMap() {
        val start = selectedPoint ?: GeoPoint(52.245954, -7.139539)
        view.initMapPosition(start, locationTitle)

        val bookshops = AppData.bookshops.findAll()
        view.showExistingBookshopMarkers(bookshops)
    }
}