package com.idansteinberg.obstaclerace.interfaces

import com.idansteinberg.obstaclerace.model.Speed

interface TiltCallback {
    fun tiltLeft()
    fun tiltRight()
    fun speedChanged(speed: Speed)
}
