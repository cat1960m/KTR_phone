package com.example.mykotlinapp

data class Order(
    var id: Int =0,
    var number: String = "",
    var details: String? = null,
    var materials: String="",
    var countItems: Int = 0,
    var scanId: Int =0
)

data class SerialNumber(
    var id: Int =0,
    var sn: String="",
    var scanId: Int =0,
    var orderId: Int? = null,
    var position: Int =0
)

sealed class Result {

    open class OrderResult(
        val resultOrder: Order = Order(),
        val assignedSerialNumberPositions: List<Int> = emptyList(),
        val isIdentAddedToOrder: Boolean = false,
     ): Result()

    class IdentResult(
        val resultSerialNumber: SerialNumber = SerialNumber(),
        resultOrder: Order = Order(),
        assignedSerialNumberPositions: List<Int> = emptyList(),
        isIdentAddedToOrder: Boolean = false,
     ) : OrderResult(
        resultOrder,
        assignedSerialNumberPositions,
        isIdentAddedToOrder,
     )

    class NewIdentResult(
        val newIdentNumber: String = "",
        val identScanData: String = "",
    ): Result()
}

data class ScanResult (
    val resultOrder: Order? = null,
    val assignedSerialNumberPositions: List<Int>? = null,
    val isIdentAddedToOrder: Boolean? = null,
    val errorMessage: String? = null,
    val resultSerialNumber: SerialNumber? = null,
    val newIdentNumber: String? = null,
    val identScanData: String? = null
)

data class ScanBody(
    val data: String ="",
    val details: String? = null,
    val currentOrderNumber: String? = null,
    val newIdentResult: Result.NewIdentResult? = null,
    val position: Int = 0,

)

data class Credentials(
    val email: String ="",
    val password: String =""
)

data class Token (val token: String ="")

data class ErrorResult (val error: String ="")

data class ItemsToShow (
    var numberItem : String ="",
    var countAssignedSerialNumbers: Int = 0,
    var materials: String? = null,
    var status: String? = null,
    var assigned: String? = null,
    var description : String? = null,
    var info: String?  = null,
    var order: String? = null
)

data class InfoMessage (val header: String? = null, val message: String = "")

data class ErrorResponse(
    val errorMessage: String?
)

