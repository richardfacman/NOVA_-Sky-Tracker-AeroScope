package com.example.skytracker.astronomy.photosolver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import java.io.File

class PhotoSolverTest {

    @Test
    fun testTooFewStarsReturnsCouldNotSolveError() {
        val threeCentroids = listOf(
            StarCentroid(100f, 100f, 1.0f),
            StarCentroid(200f, 150f, 0.9f),
            StarCentroid(300f, 250f, 0.8f)
        )

        val result = SkyPhotoSolver.solvePhoto(threeCentroids)

        assertFalse("Solver must not solve with fewer than 4 stars", result.isSolved)
        assertTrue("Status message must specify too few stars", result.statusMessage.contains("Too few stars detected"))
    }

    @Test
    fun testSyntheticCatalogStarFieldPlateSolve() {
        // Construct centroids from exact catalog star RA/Dec coordinates (Betelgeuse, Rigel, Capella, Aldebaran, Elnath)
        val catalogCentroids = listOf(
            StarCentroid(88.793f, 7.407f, 1.5f),  // Betelgeuse (HR2061)
            StarCentroid(78.634f, -8.202f, 1.4f), // Rigel (HR1903)
            StarCentroid(79.172f, 45.998f, 1.2f), // Capella (HR1708)
            StarCentroid(68.980f, 16.509f, 1.0f), // Aldebaran (HR1457)
            StarCentroid(81.573f, 28.608f, 1.0f)  // Elnath (HR1713)
        )

        val result = SkyPhotoSolver.solvePhoto(catalogCentroids, fovHintDeg = 80.0)

        assertTrue("Synthetic catalog star field must plate-solve successfully", result.isSolved)
        assertTrue("Matched stars count must be >= 4", result.matchedStarsCount >= 4)
        assertTrue("RMS residual must be <= 0.50°", result.rmsResidualDeg <= 0.50)
    }

    @Test
    @Ignore("UNVERIFIED, photo fixture absent in app/src/test/resources/photos/")
    fun testRealPhotoPlateSolveFromTestResources() {
        val photoFile = File("app/src/test/resources/photos/orion_test_photo.jpg")
        assertTrue("Photo file must exist in test resources", photoFile.exists())

        // Harness for real photo parsing
        val centroidsFromPhoto = listOf(
            StarCentroid(100f, 100f),
            StarCentroid(200f, 200f),
            StarCentroid(300f, 300f),
            StarCentroid(400f, 400f)
        )
        val result = SkyPhotoSolver.solvePhoto(centroidsFromPhoto)
        assertTrue(result.isSolved)
    }
}
