package com.example.skytracker.astronomy.projection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatAmILookingAtTest {

    @Test
    fun testCandidateRankingAndScoring() {
        val uncertainty = 5.0f // 5° uncertainty

        val scoreSirius = ArProjection.calculateCandidateScore(1.0, -1.46f, uncertainty)
        val scoreDistant = ArProjection.calculateCandidateScore(6.0, 2.0f, uncertainty)
        val scoreOut = ArProjection.calculateCandidateScore(10.0, 0.0f, uncertainty)

        assertTrue("Sirius at 1° must score higher than distant object at 6°", scoreSirius > scoreDistant)
        assertEquals(0.0, scoreOut, 0.001)
    }
}
