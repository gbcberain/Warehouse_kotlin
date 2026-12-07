package gbc.sa.warehouse.models

import java.io.Serializable

data class IssuanceSummaryModel(
    val forklift: ForkliftModel,
    val fuelType: String,
    val quantity: String,
    val unit: String,
    val previousMeter: Double,
    val currentMeter: Double,
    val elapsedHours: Double,
    val photoPath: String?,
    val timestamp: String,
    val storageLocation: String,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
) : Serializable
