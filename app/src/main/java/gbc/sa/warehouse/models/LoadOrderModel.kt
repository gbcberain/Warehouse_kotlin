package gbc.sa.warehouse.models

data class LoadOrderModel(
    val itemCode: String,
    val description: String,
    val vanStock: Int,
    val newOrder: Int
)