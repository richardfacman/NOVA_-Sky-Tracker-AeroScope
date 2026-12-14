package com.example.skytracker.astronomy.evidence

data class EvidenceItem(
    val claim: String,
    val source: String,
    val detail: String,
    val timestamp: Long,
    val quality: String = "HIGH"
)

data class IdentificationResult private constructor(
    val targetName: String,
    val objectType: String,
    val confidenceScore: Float,
    val evidenceList: List<EvidenceItem>,
    val rankedAlternatives: List<Pair<String, Int>>,
    val whatWouldChangeThisAnswer: String
) {
    init {
        require(evidenceList.isNotEmpty()) {
            "IdentificationResult requires a non-empty evidenceList"
        }
    }

    companion object {
        fun create(
            targetName: String,
            objectType: String,
            confidenceScore: Float,
            evidenceList: List<EvidenceItem>,
            rankedAlternatives: List<Pair<String, Int>> = emptyList(),
            whatWouldChangeThisAnswer: String
        ): IdentificationResult {
            require(evidenceList.isNotEmpty()) {
                "IdentificationResult requires a non-empty evidenceList"
            }
            return IdentificationResult(
                targetName = targetName,
                objectType = objectType,
                confidenceScore = confidenceScore,
                evidenceList = evidenceList,
                rankedAlternatives = rankedAlternatives,
                whatWouldChangeThisAnswer = whatWouldChangeThisAnswer
            )
        }
    }
}
