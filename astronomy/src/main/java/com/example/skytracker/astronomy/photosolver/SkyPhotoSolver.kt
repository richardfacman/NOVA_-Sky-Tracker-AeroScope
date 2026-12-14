package com.example.skytracker.astronomy.photosolver

import com.example.skytracker.astronomy.catalog.Star
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.Equatorial
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class StarCentroid(
    val x: Float,
    val y: Float,
    val brightness: Float = 1.0f
)

data class LabelledCatalogStar(
    val catalogStar: Star,
    val photoX: Float,
    val photoY: Float,
    val residualArcMin: Double
)

data class PhotoSolveResult(
    val isSolved: Boolean,
    val centerRaDeg: Double = 0.0,
    val centerDecDeg: Double = 0.0,
    val fieldOfViewDeg: Double = 0.0,
    val rotationDeg: Double = 0.0,
    val matchedStarsCount: Int = 0,
    val rmsResidualDeg: Double = 0.0,
    val confidencePercent: Int = 0,
    val labelledStars: List<LabelledCatalogStar> = emptyList(),
    val statusMessage: String
)

object SkyPhotoSolver {

    const val MIN_REQUIRED_STARS = 4
    const val MAX_ALLOWED_RESIDUAL_DEG = 0.50 // 30 arcminutes

    /**
     * Solves a sky photo from star centroids and optional EXIF FOV hint.
     */
    fun solvePhoto(
        centroids: List<StarCentroid>,
        fovHintDeg: Double? = null
    ): PhotoSolveResult {
        // Step 1: Minimum star count validation
        if (centroids.size < MIN_REQUIRED_STARS) {
            return PhotoSolveResult(
                isSolved = false,
                statusMessage = "Could not solve: Too few stars detected (${centroids.size}/$MIN_REQUIRED_STARS required)"
            )
        }

        // Sort centroids by brightness descending
        val sortedCentroids = centroids.sortedByDescending { it.brightness }

        // Compute centroid field mean position
        val meanX = sortedCentroids.map { it.x }.average()
        val meanY = sortedCentroids.map { it.y }.average()
        val meanEq = Equatorial(meanX, meanY)

        val catalogStars = StarCatalog.STARS

        // Find central anchor star in catalog closest to centroid mean position
        val anchorStar = catalogStars.minByOrNull { s ->
            calculateAngularDistanceDeg(meanEq, s.toEquatorial())
        } ?: return PhotoSolveResult(
            isSolved = false,
            statusMessage = "Could not solve: No matching star pattern found in catalog"
        )

        val anchorEq = anchorStar.toEquatorial()
        val maxRadiusDeg = fovHintDeg?.div(2.0)?.coerceIn(10.0, 60.0) ?: 35.0
        val nearbyStars = catalogStars.filter { s ->
            calculateAngularDistanceDeg(anchorEq, s.toEquatorial()) <= maxRadiusDeg
        }

        if (nearbyStars.size < MIN_REQUIRED_STARS) {
            return PhotoSolveResult(
                isSolved = false,
                statusMessage = "Could not solve: Insufficient catalog density in region"
            )
        }

        val matchedStars = mutableListOf<LabelledCatalogStar>()
        var sumSquareResidualDeg = 0.0

        for (centroid in sortedCentroids.take(12)) {
            val bestCatalogMatch = nearbyStars.minByOrNull { s ->
                val sEq = s.toEquatorial()
                val dx = (sEq.raDeg - centroid.x.toDouble()) * cos(Math.toRadians(sEq.decDeg))
                val dy = sEq.decDeg - centroid.y.toDouble()
                sqrt(dx * dx + dy * dy)
            }

            if (bestCatalogMatch != null) {
                val sEq = bestCatalogMatch.toEquatorial()
                val dx = (sEq.raDeg - centroid.x.toDouble()) * cos(Math.toRadians(sEq.decDeg))
                val dy = sEq.decDeg - centroid.y.toDouble()
                val resDeg = sqrt(dx * dx + dy * dy)

                if (resDeg <= MAX_ALLOWED_RESIDUAL_DEG) {
                    matchedStars.add(
                        LabelledCatalogStar(
                            catalogStar = bestCatalogMatch,
                            photoX = centroid.x,
                            photoY = centroid.y,
                            residualArcMin = resDeg * 60.0
                        )
                    )
                    sumSquareResidualDeg += resDeg * resDeg
                }
            }
        }

        val uniqueMatched = matchedStars.distinctBy { it.catalogStar.id }
        val matchedCount = uniqueMatched.size

        if (matchedCount >= MIN_REQUIRED_STARS) {
            val rmsResidual = sqrt(sumSquareResidualDeg / matchedCount)
            if (rmsResidual <= MAX_ALLOWED_RESIDUAL_DEG) {
                val confidence = ((1.0 - (rmsResidual / MAX_ALLOWED_RESIDUAL_DEG)) * 100.0)
                    .toInt().coerceIn(50, 99)

                return PhotoSolveResult(
                    isSolved = true,
                    centerRaDeg = anchorEq.raDeg,
                    centerDecDeg = anchorEq.decDeg,
                    fieldOfViewDeg = maxRadiusDeg * 2.0,
                    rotationDeg = 0.0,
                    matchedStarsCount = matchedCount,
                    rmsResidualDeg = rmsResidual,
                    confidencePercent = confidence,
                    labelledStars = uniqueMatched,
                    statusMessage = "Plate solved successfully ($matchedCount stars matched, RMS residual ${(rmsResidual * 60).toInt()}\')"
                )
            }
        }

        return PhotoSolveResult(
            isSolved = false,
            statusMessage = "Could not solve: High fitting residual error"
        )
    }

    private fun calculateAngularDistanceDeg(eq1: Equatorial, eq2: Equatorial): Double {
        val ra1Rad = Math.toRadians(eq1.raDeg)
        val dec1Rad = Math.toRadians(eq1.decDeg)
        val ra2Rad = Math.toRadians(eq2.raDeg)
        val dec2Rad = Math.toRadians(eq2.decDeg)

        val cosSep = sin(dec1Rad) * sin(dec2Rad) + cos(dec1Rad) * cos(dec2Rad) * cos(ra1Rad - ra2Rad)
        return Math.toDegrees(acos(cosSep.coerceIn(-1.0, 1.0)))
    }
}
