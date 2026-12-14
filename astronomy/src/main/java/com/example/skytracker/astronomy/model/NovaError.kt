package com.example.skytracker.astronomy.model

data class NovaError(
    val code: String,
    val userMessage: String,
    val technicalMessage: String? = null,
    val actionableSteps: List<String> = emptyList()
)
