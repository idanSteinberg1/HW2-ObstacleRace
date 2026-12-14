package com.idansteinberg.obstaclerace.model

data class Score(
    val score: Int,
    val distance: Int,
    val coins: Int,
    val lat: Double?,
    val lon: Double?,
    val timestamp: Long
) {
    val hasLocation: Boolean
        get() = lat != null && lon != null
}
