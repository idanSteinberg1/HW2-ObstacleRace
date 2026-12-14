package com.idansteinberg.obstaclerace.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.idansteinberg.obstaclerace.interfaces.TiltCallback
import com.idansteinberg.obstaclerace.model.Speed

/**
 * Reads the accelerometer:
 * X axis - tilt left / right to move the car.
 * Y / Z axis (bonus) - tilt forward to drive faster, tilt back to drive slower.
 */
class TiltDetector(context: Context, private val tiltCallback: TiltCallback?) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastMoveTimestamp: Long = 0L

    private var currentSpeed: Speed = Speed.NORMAL

    val isAvailable: Boolean
        get() = sensor != null

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            calculateTilt(x)
            calculateSpeed(y, z)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // not needed
        }
    }

    private fun calculateTilt(x: Float) {
        val now = System.currentTimeMillis()
        if (now - lastMoveTimestamp < Constants.Sensors.MOVE_COOLDOWN)
            return

        // phone tilted to the right -> X is negative:
        if (x <= -Constants.Sensors.TILT_THRESHOLD) {
            lastMoveTimestamp = now
            tiltCallback?.tiltRight()
        } else if (x >= Constants.Sensors.TILT_THRESHOLD) {
            lastMoveTimestamp = now
            tiltCallback?.tiltLeft()
        }
    }

    private fun calculateSpeed(y: Float, z: Float) {
        val speed = when {
            y < Constants.Sensors.FAST_MAX_Y -> Speed.FAST
            z < Constants.Sensors.SLOW_MAX_Z -> Speed.SLOW
            else -> Speed.NORMAL
        }
        if (speed != currentSpeed) {
            currentSpeed = speed
            tiltCallback?.speedChanged(speed)
        }
    }

    fun start() {
        sensor?.let {
            sensorManager.registerListener(
                sensorEventListener,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(sensorEventListener)
    }
}
