package com.idansteinberg.obstaclerace.logic

import com.idansteinberg.obstaclerace.utilities.Constants
import kotlin.random.Random

/**
 * Game logic only - no Android UI code here.
 * The road is a matrix of [rows] x [lanes] plus one more row at the bottom - the car row.
 * Every tick the road moves one row down. A rock that moves into the car's cell hits the car,
 * a coin that moves into the car's cell is collected. Moving the car into a rock or a coin works the same way.
 */
class GameManager(
    private val rows: Int = Constants.GameLogic.ROWS,
    private val lanes: Int = Constants.GameLogic.LANES,
    private val lifeCount: Int = Constants.GameLogic.LIVES
) {

    enum class Cell { EMPTY, ROCK, COIN }

    data class TickResult(
        val crashed: Boolean = false,
        val coinCollected: Boolean = false,
        val gameOver: Boolean = false
    )

    private val carRow: Int = rows

    private val road: Array<Array<Cell>> = Array(rows + 1) { Array(lanes) { Cell.EMPTY } }

    private var ticksSinceRock: Int = 0

    var carLane: Int = lanes / 2
        private set

    var lives: Int = lifeCount
        private set

    /** Odometer - how many rows the car has driven */
    var distance: Int = 0
        private set

    var coins: Int = 0
        private set

    /** The car was hit on this tick - the UI shows the crash until the next tick */
    var isCrashing: Boolean = false
        private set

    val isGameOver: Boolean
        get() = lives <= 0

    val score: Int
        get() = distance + coins * Constants.GameLogic.COIN_POINTS

    /** [row] can be 0..rows, the last row is the car row */
    fun cellAt(row: Int, lane: Int): Cell = road[row][lane]

    fun moveLeft(): TickResult {
        if (isGameOver || carLane == 0)
            return TickResult()
        carLane--
        return checkCarCell()
    }

    fun moveRight(): TickResult {
        if (isGameOver || carLane == lanes - 1)
            return TickResult()
        carLane++
        return checkCarCell()
    }

    fun tick(): TickResult {
        if (isGameOver)
            return TickResult(gameOver = true)
        isCrashing = false

        // move the road one row down (the car row drops off the road):
        for (row in carRow downTo 1)
            road[row - 1].copyInto(road[row])
        road[0].fill(Cell.EMPTY)

        distance++
        spawnRow()

        return checkCarCell()
    }

    /** What is in the car's cell right now - a rock is a crash, a coin is collected. */
    private fun checkCarCell(): TickResult {
        val cell = road[carRow][carLane]
        road[carRow][carLane] = Cell.EMPTY
        return when (cell) {
            Cell.ROCK -> {
                lives--
                isCrashing = true
                TickResult(crashed = true, gameOver = isGameOver)
            }

            Cell.COIN -> {
                coins++
                TickResult(coinCollected = true)
            }

            Cell.EMPTY -> TickResult()
        }
    }

    private fun spawnRow() {
        val rockLanes = mutableSetOf<Int>()

        ticksSinceRock++
        if (ticksSinceRock >= Constants.GameLogic.MIN_ROCK_GAP &&
            (ticksSinceRock >= Constants.GameLogic.MAX_ROCK_GAP ||
                    Random.nextFloat() < Constants.GameLogic.ROCK_CHANCE)
        ) {
            rockLanes.add(Random.nextInt(lanes))
            // sometimes a second rock - there are always free lanes left:
            if (Random.nextFloat() < Constants.GameLogic.SECOND_ROCK_CHANCE)
                rockLanes.add(Random.nextInt(lanes))
            ticksSinceRock = 0
        }
        rockLanes.forEach { road[0][it] = Cell.ROCK }

        if (Random.nextFloat() < Constants.GameLogic.COIN_CHANCE) {
            val freeLanes = (0 until lanes).filter { it !in rockLanes }
            if (freeLanes.isNotEmpty())
                road[0][freeLanes.random()] = Cell.COIN
        }
    }

    /** Flattened road - used for onSaveInstanceState */
    val roadState: IntArray
        get() = road.flatMap { row -> row.map { it.ordinal } }.toIntArray()

    fun restore(roadState: IntArray, carLane: Int, lives: Int, distance: Int, coins: Int) {
        if (roadState.size != (rows + 1) * lanes)
            return // board size has changed, keep new game data
        val cells = Cell.entries
        for (row in 0..carRow)
            for (lane in 0 until lanes)
                road[row][lane] = cells.getOrElse(roadState[row * lanes + lane]) { Cell.EMPTY }
        this.carLane = carLane.coerceIn(0, lanes - 1)
        this.lives = lives.coerceIn(1, lifeCount)
        this.distance = distance.coerceAtLeast(0)
        this.coins = coins.coerceAtLeast(0)
    }
}
