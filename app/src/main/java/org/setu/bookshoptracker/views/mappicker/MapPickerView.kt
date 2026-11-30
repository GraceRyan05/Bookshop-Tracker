package org.setu.bookshoptracker.views.mappicker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Bookshop

class MapPickerView : AppCompatActivity() {

    private lateinit var presenter: MapPickerPresenter
    private lateinit var map: MapView
    private var marker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        presenter = MapPickerPresenter(this)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        presenter.doInitMap()

        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                presenter.doSetLocation(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                presenter.doSetLocation(point)
                return true
            }
        }
        map.overlays.add(MapEventsOverlay(receiver))

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            presenter.doConfirmLocation()
        }
    }

    fun initMapPosition(start: GeoPoint, title: String) {
        map.controller.setZoom(18.0)
        map.controller.setCenter(start)
        showSelectedMarker(start, title)
    }

    fun showSelectedMarker(point: GeoPoint, title: String) {
        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = title
        map.invalidate()
    }

    fun showExistingBookshopMarkers(bookshops: List<Bookshop>) {
        bookshops.forEach { shop ->
            val point = GeoPoint(shop.lat, shop.lng)

            val shopMarker = Marker(map).apply {
                position = point
                title = shop.name
                snippet = shop.address
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }

            map.overlays.add(shopMarker)
        }

        map.invalidate()
    }

    fun finishWithResult(intent: Intent) {
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        map.onPause()
        super.onPause()
    }
}