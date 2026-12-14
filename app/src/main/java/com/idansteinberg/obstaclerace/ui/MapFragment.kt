package com.idansteinberg.obstaclerace.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.idansteinberg.obstaclerace.R
import com.idansteinberg.obstaclerace.utilities.Constants
import com.idansteinberg.obstaclerace.utilities.ScoreManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

/** OpenStreetMap (osmdroid) - shows where every high score was set. */
class MapFragment : Fragment() {

    private lateinit var map_MAP_view: MapView

    private var lat: Double? = null

    private var lon: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initMapConfiguration(requireContext())
        savedInstanceState?.let {
            if (it.containsKey(Constants.StateKeys.LAT)) {
                lat = it.getDouble(Constants.StateKeys.LAT)
                lon = it.getDouble(Constants.StateKeys.LON)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v: View = inflater.inflate(R.layout.fragment_map, container, false)
        findViews(v)
        initViews()
        return v
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        refreshUI(animate = false)
    }

    override fun onResume() {
        super.onResume()
        map_MAP_view.onResume()
    }

    override fun onPause() {
        super.onPause()
        map_MAP_view.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        lat?.let { outState.putDouble(Constants.StateKeys.LAT, it) }
        lon?.let { outState.putDouble(Constants.StateKeys.LON, it) }
    }

    private fun initMapConfiguration(context: Context) {
        val configuration = Configuration.getInstance()
        configuration.userAgentValue = context.packageName
        // keep the map tiles in the app's own cache folder:
        val basePath = File(context.cacheDir, "osmdroid")
        configuration.osmdroidBasePath = basePath
        configuration.osmdroidTileCache = File(basePath, "tiles")
    }

    private fun findViews(v: View) {
        map_MAP_view = v.findViewById(R.id.map_MAP_view)
    }

    private fun initViews() {
        map_MAP_view.setTileSource(TileSourceFactory.MAPNIK)
        map_MAP_view.setMultiTouchControls(true)
        map_MAP_view.controller.setZoom(Constants.Map.DEFAULT_ZOOM)
        map_MAP_view.controller.setCenter(GeoPoint(Constants.Map.DEFAULT_LAT, Constants.Map.DEFAULT_LON))
        addScoreMarkers()
    }

    /** A marker for every high score that has a location. */
    private fun addScoreMarkers() {
        val scores = ScoreManager.getInstance().getTopScores()
        scores.forEachIndexed { index, score ->
            val scoreLat = score.lat ?: return@forEachIndexed
            val scoreLon = score.lon ?: return@forEachIndexed
            val marker = Marker(map_MAP_view).apply {
                position = GeoPoint(scoreLat, scoreLon)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = getString(R.string.marker_title, index + 1, score.score)
            }
            map_MAP_view.overlays.add(marker)
        }

        // start on the best score that has a location:
        if (lat == null) {
            scores.firstOrNull { it.hasLocation }?.let {
                lat = it.lat
                lon = it.lon
            }
        }
        map_MAP_view.invalidate()
    }

    fun zoom(lat: Double, lon: Double) {
        this.lat = lat
        this.lon = lon
        refreshUI(animate = true)
    }

    private fun refreshUI(animate: Boolean) {
        if (view == null || !::map_MAP_view.isInitialized)
            return
        val lat = lat ?: return
        val lon = lon ?: return

        val point = GeoPoint(lat, lon)
        if (animate) {
            map_MAP_view.controller.animateTo(point, Constants.Map.SCORE_ZOOM, Constants.Map.ANIMATION_SPEED)
        } else {
            map_MAP_view.controller.setZoom(Constants.Map.SCORE_ZOOM)
            map_MAP_view.controller.setCenter(point)
        }
    }
}
