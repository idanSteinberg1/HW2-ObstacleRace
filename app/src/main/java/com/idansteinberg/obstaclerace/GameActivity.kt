package com.idansteinberg.obstaclerace

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textview.MaterialTextView
import com.idansteinberg.obstaclerace.interfaces.TiltCallback
import com.idansteinberg.obstaclerace.logic.GameManager
import com.idansteinberg.obstaclerace.model.GameMode
import com.idansteinberg.obstaclerace.model.Score
import com.idansteinberg.obstaclerace.model.Speed
import com.idansteinberg.obstaclerace.utilities.Constants
import com.idansteinberg.obstaclerace.utilities.LocationHelper
import com.idansteinberg.obstaclerace.utilities.ScoreManager
import com.idansteinberg.obstaclerace.utilities.SignalManager
import com.idansteinberg.obstaclerace.utilities.TiltDetector

class GameActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var gameMode: GameMode

    private var tiltDetector: TiltDetector? = null

    private var sensorSpeed: Speed = Speed.NORMAL

    private var lat: Double? = null

    private var lon: Double? = null

    private lateinit var game_LL_road: LinearLayoutCompat

    private lateinit var game_FAB_left: FloatingActionButton

    private lateinit var game_FAB_right: FloatingActionButton

    private lateinit var game_LBL_odometer: MaterialTextView

    private lateinit var game_LBL_coins: MaterialTextView

    private lateinit var game_LBL_mode: MaterialTextView

    private lateinit var game_IMG_hearts: Array<AppCompatImageView>

    // Road grid - regular ImageViews (no Canvas):
    private lateinit var game_IMG_cells: Array<Array<AppCompatImageView>>

    private lateinit var game_IMG_cars: Array<AppCompatImageView>

    private val handler: Handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            gameTick()
            if (!gameManager.isGameOver)
                handler.postDelayed(this, currentDelay())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "GameActivity onCreate")

        gameMode = intent.getStringExtra(Constants.IntentKeys.GAME_MODE)
            ?.let { name -> GameMode.entries.firstOrNull { it.name == name } }
            ?: GameMode.BUTTONS_SLOW

        findViews()
        gameManager = GameManager(lifeCount = game_IMG_hearts.size)
        savedInstanceState?.let { restoreInstanceState(it) }
        initViews()

        if (gameMode == GameMode.SENSOR)
            initTiltDetector()

        LocationHelper.requestLocation(this) { location ->
            lat = location.latitude
            lon = location.longitude
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(Constants.StateKeys.ROAD, gameManager.roadState)
        outState.putInt(Constants.StateKeys.CAR_LANE, gameManager.carLane)
        outState.putInt(Constants.StateKeys.LIVES, gameManager.lives)
        outState.putInt(Constants.StateKeys.DISTANCE, gameManager.distance)
        outState.putInt(Constants.StateKeys.COINS, gameManager.coins)
        lat?.let { outState.putDouble(Constants.StateKeys.LAT, it) }
        lon?.let { outState.putDouble(Constants.StateKeys.LON, it) }
    }

    private fun restoreInstanceState(savedInstanceState: Bundle) {
        val road = savedInstanceState.getIntArray(Constants.StateKeys.ROAD) ?: return
        gameManager.restore(
            roadState = road,
            carLane = savedInstanceState.getInt(Constants.StateKeys.CAR_LANE),
            lives = savedInstanceState.getInt(Constants.StateKeys.LIVES),
            distance = savedInstanceState.getInt(Constants.StateKeys.DISTANCE),
            coins = savedInstanceState.getInt(Constants.StateKeys.COINS)
        )
        if (savedInstanceState.containsKey(Constants.StateKeys.LAT)) {
            lat = savedInstanceState.getDouble(Constants.StateKeys.LAT)
            lon = savedInstanceState.getDouble(Constants.StateKeys.LON)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "GameActivity onStart")
        tiltDetector?.start()
        startTicking()
    }

    override fun onStop() {
        super.onStop()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "GameActivity onStop")
        tiltDetector?.stop()
        stopTicking()
    }

    private fun findViews() {
        game_LL_road = findViewById(R.id.game_LL_road)
        game_FAB_left = findViewById(R.id.game_FAB_left)
        game_FAB_right = findViewById(R.id.game_FAB_right)
        game_LBL_odometer = findViewById(R.id.game_LBL_odometer)
        game_LBL_coins = findViewById(R.id.game_LBL_coins)
        game_LBL_mode = findViewById(R.id.game_LBL_mode)
        game_IMG_hearts = arrayOf(
            findViewById(R.id.game_IMG_heart0),
            findViewById(R.id.game_IMG_heart1),
            findViewById(R.id.game_IMG_heart2)
        )
    }

    private fun initViews() {
        buildRoad()

        val sensorMode = gameMode == GameMode.SENSOR
        game_FAB_left.visibility = if (sensorMode) View.GONE else View.VISIBLE
        game_FAB_right.visibility = if (sensorMode) View.GONE else View.VISIBLE
        game_LBL_mode.text = getString(
            when (gameMode) {
                GameMode.BUTTONS_SLOW -> R.string.mode_slow
                GameMode.BUTTONS_FAST -> R.string.mode_fast
                GameMode.SENSOR -> R.string.mode_sensor_hint
            }
        )

        game_FAB_left.setOnClickListener { moveCar(left = true) }
        game_FAB_right.setOnClickListener { moveCar(left = false) }
        refreshUI()
    }

    private fun initTiltDetector() {
        tiltDetector = TiltDetector(this, object : TiltCallback {
            override fun tiltLeft() {
                moveCar(left = true)
            }

            override fun tiltRight() {
                moveCar(left = false)
            }

            override fun speedChanged(speed: Speed) {
                sensorSpeed = speed
                refreshModeLabel()
            }
        })
        if (tiltDetector?.isAvailable != true)
            SignalManager.getInstance().toast(getString(R.string.no_sensor))
    }

    /** Builds the lanes: each lane is a vertical column of ImageViews, the car cell is the last one. */
    private fun buildRoad() {
        game_IMG_cells = Array(Constants.GameLogic.ROWS) {
            Array(Constants.GameLogic.LANES) { createCell() }
        }
        game_IMG_cars = Array(Constants.GameLogic.LANES) {
            createCell().apply { setImageResource(R.drawable.ic_car) }
        }

        for (lane in 0 until Constants.GameLogic.LANES) {
            if (lane > 0)
                game_LL_road.addView(createLaneDivider())

            val column = LinearLayoutCompat(this).apply {
                orientation = LinearLayoutCompat.VERTICAL
                layoutParams = LinearLayoutCompat.LayoutParams(0, LinearLayoutCompat.LayoutParams.MATCH_PARENT, 1f)
            }
            for (row in 0 until Constants.GameLogic.ROWS)
                column.addView(game_IMG_cells[row][lane])
            column.addView(game_IMG_cars[lane])
            game_LL_road.addView(column)
        }
    }

    private fun createCell(): AppCompatImageView =
        AppCompatImageView(this).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT, 0, 1f)
            val padding = resources.getDimensionPixelSize(R.dimen.cell_padding)
            setPadding(padding, padding, padding, padding)
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.INVISIBLE
        }

    /** A dashed lane line - dash, gap, dash, gap... */
    private fun createLaneDivider(): View {
        val divider = LinearLayoutCompat(this).apply {
            orientation = LinearLayoutCompat.VERTICAL
            layoutParams = LinearLayoutCompat.LayoutParams(
                resources.getDimensionPixelSize(R.dimen.lane_divider_width),
                LinearLayoutCompat.LayoutParams.MATCH_PARENT
            )
        }
        val dashColor = ContextCompat.getColor(this, R.color.lane_divider)
        repeat((Constants.GameLogic.ROWS + 1) * 2) { index ->
            divider.addView(View(this).apply {
                layoutParams = LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT, 0, 1f)
                if (index % 2 == 0)
                    setBackgroundColor(dashColor)
            })
        }
        return divider
    }

    private fun moveCar(left: Boolean) {
        if (gameManager.isGameOver)
            return
        val result =
            if (left)
                gameManager.moveLeft()
            else
                gameManager.moveRight()
        handleResult(result)
    }

    private fun gameTick() {
        handleResult(gameManager.tick())
    }

    private fun handleResult(result: GameManager.TickResult) {
        if (result.coinCollected) {
            SignalManager.getInstance().playSound(R.raw.coin)
        }

        if (result.crashed) {
            Log.d(Constants.Logging.GAME_STATUS, "Crash! lives left: ${gameManager.lives}")
            SignalManager.getInstance().playSound(R.raw.crash)
            SignalManager.getInstance().vibrate()
            if (!result.gameOver)
                SignalManager.getInstance().toast(getString(R.string.crash))
        }

        refreshUI()

        if (result.gameOver)
            gameOver()
    }

    private fun gameOver() {
        Log.d(Constants.Logging.GAME_STATUS, "Game Over! score: ${gameManager.score}")
        stopTicking()

        val place = ScoreManager.getInstance().addScore(
            Score(
                score = gameManager.score,
                distance = gameManager.distance,
                coins = gameManager.coins,
                lat = lat,
                lon = lon,
                timestamp = System.currentTimeMillis()
            )
        )

        val message =
            if (place > 0) getString(R.string.game_over_new_record, gameManager.score, place)
            else getString(R.string.game_over, gameManager.score)
        SignalManager.getInstance().toast(message, SignalManager.ToastLength.LONG)

        // let the player see the crash for a moment, then show the high scores:
        handler.postDelayed({
            startActivity(Intent(this, LeaderBoardActivity::class.java))
            finish()
        }, Constants.Timer.GAME_OVER_DELAY)
    }

    private fun currentDelay(): Long =
        when (gameMode) {
            GameMode.BUTTONS_SLOW -> Constants.Timer.DELAY_SLOW
            GameMode.BUTTONS_FAST -> Constants.Timer.DELAY_FAST
            GameMode.SENSOR -> when (sensorSpeed) {
                Speed.SLOW -> Constants.Timer.DELAY_SENSOR_SLOW
                Speed.NORMAL -> Constants.Timer.DELAY_SENSOR
                Speed.FAST -> Constants.Timer.DELAY_SENSOR_FAST
            }
        }

    private fun refreshModeLabel() {
        if (gameMode != GameMode.SENSOR)
            return
        game_LBL_mode.text = getString(
            when (sensorSpeed) {
                Speed.SLOW -> R.string.speed_slow
                Speed.NORMAL -> R.string.mode_sensor_hint
                Speed.FAST -> R.string.speed_fast
            }
        )
    }

    private fun refreshUI() {
        // road:
        for (row in 0 until Constants.GameLogic.ROWS) {
            for (lane in 0 until Constants.GameLogic.LANES) {
                showCell(game_IMG_cells[row][lane], gameManager.cellAt(row, lane))
            }
        }
        // car row - the car, a crash, or a rock / coin passing next to the car:
        game_IMG_cars.forEachIndexed { lane, cellView ->
            if (lane == gameManager.carLane) {
                cellView.setImageResource(if (gameManager.isCrashing) R.drawable.ic_boom else R.drawable.ic_car)
                cellView.visibility = View.VISIBLE
            } else {
                showCell(cellView, gameManager.cellAt(Constants.GameLogic.ROWS, lane))
            }
        }
        // hearts:
        game_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.lives)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // odometer + coins:
        game_LBL_odometer.text = getString(R.string.odometer, gameManager.distance)
        game_LBL_coins.text = getString(R.string.coins, gameManager.coins)
    }

    private fun showCell(cellView: AppCompatImageView, cell: GameManager.Cell) {
        when (cell) {
            GameManager.Cell.EMPTY -> cellView.visibility = View.INVISIBLE
            GameManager.Cell.ROCK -> {
                cellView.setImageResource(R.drawable.ic_rock)
                cellView.visibility = View.VISIBLE
            }

            GameManager.Cell.COIN -> {
                cellView.setImageResource(R.drawable.ic_coin)
                cellView.visibility = View.VISIBLE
            }
        }
    }

    private fun startTicking() {
        if (gameManager.isGameOver)
            return
        // never schedule the same Runnable twice
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, currentDelay())
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }
}
