package com.idansteinberg.obstaclerace.utilities

object Constants {
    object GameLogic {
        const val LANES: Int = 5
        const val ROWS: Int = 10 // obstacle rows above the car - a longer road
        const val LIVES: Int = 3
        const val MIN_ROCK_GAP: Int = 2 // at least one empty row between rock rows
        const val MAX_ROCK_GAP: Int = 3
        const val ROCK_CHANCE: Float = 0.7f
        const val SECOND_ROCK_CHANCE: Float = 0.3f
        const val COIN_CHANCE: Float = 0.35f
        const val COIN_POINTS: Int = 10
    }

    object Timer {
        const val DELAY_SLOW: Long = 600L
        const val DELAY_FAST: Long = 300L
        const val DELAY_SENSOR: Long = 450L
        const val DELAY_SENSOR_FAST: Long = 250L
        const val DELAY_SENSOR_SLOW: Long = 700L
        const val GAME_OVER_DELAY: Long = 1000L
    }

    object Sensors {
        const val TILT_THRESHOLD: Float = 3.0f // m/s^2 on the X axis
        const val MOVE_COOLDOWN: Long = 300L // ms between two lane changes
        const val FAST_MAX_Y: Float = 3.5f // phone tilted forward (almost flat) -> faster
        const val SLOW_MAX_Z: Float = -2.0f // phone tilted back (top toward you) -> slower
    }

    object Signals {
        const val VIBRATION_DURATION: Long = 400L
    }

    object HighScores {
        const val MAX_RECORDS: Int = 10
    }

    object Map {
        const val DEFAULT_LAT: Double = 31.5
        const val DEFAULT_LON: Double = 34.9
        const val DEFAULT_ZOOM: Double = 7.0
        const val SCORE_ZOOM: Double = 16.0
        const val ANIMATION_SPEED: Long = 800L
    }

    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
    }

    object IntentKeys {
        const val GAME_MODE: String = "GAME_MODE"
    }

    object SP_KEYS {
        const val DATA_FILE: String = "DATA_FILE"
        const val HIGH_SCORES: String = "HIGH_SCORES"
    }

    object FragmentTags {
        const val TAG_HIGH_SCORE: String = "HIGH_SCORE_FRAGMENT"
        const val TAG_MAP: String = "MAP_FRAGMENT"
    }

    object StateKeys {
        const val ROAD: String = "ROAD"
        const val CAR_LANE: String = "CAR_LANE"
        const val LIVES: String = "LIVES"
        const val DISTANCE: String = "DISTANCE"
        const val COINS: String = "COINS"
        const val LAT: String = "LAT"
        const val LON: String = "LON"
    }
}
