package com.idansteinberg.obstaclerace

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.idansteinberg.obstaclerace.model.GameMode
import com.idansteinberg.obstaclerace.utilities.Constants
import com.idansteinberg.obstaclerace.utilities.LocationHelper
import com.idansteinberg.obstaclerace.utilities.SignalManager

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton

    private lateinit var menu_BTN_fast: MaterialButton

    private lateinit var menu_BTN_sensor: MaterialButton

    private lateinit var menu_BTN_high_scores: MaterialButton

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            if (result.values.none { it })
                SignalManager.getInstance().toast(
                    getString(R.string.location_denied),
                    SignalManager.ToastLength.LONG
                )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "MenuActivity onCreate")

        findViews()
        initViews()

        if (savedInstanceState == null)
            askLocationPermission()
    }

    private fun findViews() {
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensor = findViewById(R.id.menu_BTN_sensor)
        menu_BTN_high_scores = findViewById(R.id.menu_BTN_high_scores)
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { startGame(GameMode.BUTTONS_SLOW) }
        menu_BTN_fast.setOnClickListener { startGame(GameMode.BUTTONS_FAST) }
        menu_BTN_sensor.setOnClickListener { startGame(GameMode.SENSOR) }
        menu_BTN_high_scores.setOnClickListener {
            startActivity(Intent(this, LeaderBoardActivity::class.java))
        }
    }

    /** The location is saved with every high score, so we ask for it once in the menu. */
    private fun askLocationPermission() {
        if (LocationHelper.hasPermission(this))
            return
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun startGame(gameMode: GameMode) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra(Constants.IntentKeys.GAME_MODE, gameMode.name)
        startActivity(intent)
    }
}
