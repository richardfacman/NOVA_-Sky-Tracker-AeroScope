package com.example.skytracker.astronomy.sensor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalibrationAssistantTest {

    @Test
    fun testUncalibratedAccuracyReturnsLowConfidenceAndUncalibratedState() {
        val state = SensorFusionEngine.evaluateCalibrationState(0)
        assertFalse("Accuracy 0 must return isCalibrated = false", state.isCalibrated)
        assertTrue("Instruction must mention Figure-8 pattern", state.instruction.contains("Figure-8"))

        val conf = SensorFusionEngine.evaluateConfidenceLevel(accuracy = 0, locationAgeMs = 1000L)
        assertEquals(ConfidenceLevel.LOW, conf)
    }

    @Test
    fun testCalibratedAccuracyReturnsHighConfidence() {
        val state = SensorFusionEngine.evaluateCalibrationState(3)
        assertTrue("Accuracy 3 must return isCalibrated = true", state.isCalibrated)

        val conf = SensorFusionEngine.evaluateConfidenceLevel(accuracy = 3, locationAgeMs = 1000L)
        assertEquals(ConfidenceLevel.HIGH, conf)
    }

    @Test
    fun testStaleLocationDegradesConfidenceToLow() {
        val conf = SensorFusionEngine.evaluateConfidenceLevel(accuracy = 3, locationAgeMs = 150000L)
        assertEquals(ConfidenceLevel.LOW, conf)
    }
}
