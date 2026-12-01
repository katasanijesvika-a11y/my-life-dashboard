package com.example.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat

class StepCounterManager(
    private val context: Context,
    private val onTotalStepsReported: (sensorValue: Int, isCumulativeCounter: Boolean) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounterSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

    private var registered = false

    fun hasHardwareStepSensor(): Boolean = stepCounterSensor != null || stepDetectorSensor != null

    fun hasActivityPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun startListening(): Boolean {
        if (registered || !hasActivityPermission()) return registered
        val sensor = stepCounterSensor ?: stepDetectorSensor ?: return false
        registered = sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        return registered
    }

    fun stopListening() {
        if (registered) {
            sensorManager.unregisterListener(this)
            registered = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val totalSinceBoot = event.values.firstOrNull()?.toInt() ?: return
                onTotalStepsReported(totalSinceBoot, true)
            }
            Sensor.TYPE_STEP_DETECTOR -> {
                val delta = event.values.firstOrNull()?.toInt() ?: 1
                onTotalStepsReported(delta, false)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
