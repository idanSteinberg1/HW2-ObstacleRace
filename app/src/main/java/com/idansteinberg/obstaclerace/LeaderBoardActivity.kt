package com.idansteinberg.obstaclerace

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.idansteinberg.obstaclerace.interfaces.Callback_HighScoreClicked
import com.idansteinberg.obstaclerace.ui.HighScoreFragment
import com.idansteinberg.obstaclerace.ui.MapFragment
import com.idansteinberg.obstaclerace.utilities.Constants

class LeaderBoardActivity : AppCompatActivity() {

    private lateinit var highScoreFragment: HighScoreFragment

    private lateinit var mapFragment: MapFragment

    private lateinit var leaderBoard_BTN_menu: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leader_board)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        leaderBoard_BTN_menu = findViewById(R.id.leaderBoard_BTN_menu)
        leaderBoard_BTN_menu.setOnClickListener { finish() }

        initFragments(savedInstanceState)
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.leaderBoard_FRAME_list, HighScoreFragment(), Constants.FragmentTags.TAG_HIGH_SCORE)
                .add(R.id.leaderBoard_FRAME_map, MapFragment(), Constants.FragmentTags.TAG_MAP)
                .commitNow()
        }

        highScoreFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_HIGH_SCORE) as HighScoreFragment
        mapFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_MAP) as MapFragment

        highScoreFragment.callbackHighScoreClicked = object : Callback_HighScoreClicked {
            override fun highScoreItemClicked(lat: Double, lon: Double) {
                mapFragment.zoom(lat, lon)
            }
        }
    }
}
