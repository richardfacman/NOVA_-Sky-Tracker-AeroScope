package com.example.skytracker.astronomy.model

data class DataEnvelope<T>(
    val value: T,
    val source: DataSource,
    val fetchedAtMillis: Long,
    val validUntilMillis: Long,
    val note: String
) {
    fun isExpired(currentTimeMillis: Long): Boolean = currentTimeMillis > validUntilMillis
}
