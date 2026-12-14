package com.idansteinberg.obstaclerace.logic

import com.idansteinberg.obstaclerace.utilities.Constants
import kotlin.random.Random

/**
 * Game logic only - no Android UI code here.
 * The road is a matrix of [rows] x [lanes]. Every tick the road moves one row down.
 * What leaves the last row reaches the car row: a rock in the car's lane is a crash,
 * a coin in the car's lane is collected.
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

    private val road: Array<Array<Cell>> = Array(rows) { Array(lanes) { Cell.EMPTY } }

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

    val isGameOver: Boolean
        get() = lives <= 0

    val score: Int
        get() = distance + coins * Constants.GameLogic.COIN_POINTS

    fun cellAt(row: Int, lane: Int): Cell = road[row][lane]

    fun moveLeft() {
        if (!isGameOver && carLane > 0)
            carLane--
    }

    fun moveRight() {
        if (!isGameOver && carLane < lanes - 1)
            carLane++
    }

    fun tick(): TickResult {
        if (isGameOver)
            return TickResult(gameOver = true)

        // what is in the last row is about to reach the car row:
        val arriving = road[rows - 1][carLane]

        // move the road one row down:
        for (row in rows - 1 downTo 1)
            road[row - 1].copyInto(road[row])
        road[0].fill(Cell.EMPTY)

        distance++
        spawnRow()

        return when (arriving) {
            Cell.ROCK -> {
                lives--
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
        if (roadState.size != rows * lanes)
            return // board size has changed, keep new game data
        val cells = Cell.entries
        for (row in 0 until rows)
            for (lane in 0 until lanes)
                road[row][lane] = cells.getOrElse(roadState[row * lanes + lane]) { Cell.EMPTY }
        this.carLane = carLane.coerceIn(0, lanes - 1)
        this.lives = lives.coerceIn(1, lifeCount)
        this.distance = distance.coerceAtLeast(0)
        this.coins = coins.coerceAtLeast(0)
    }
}
