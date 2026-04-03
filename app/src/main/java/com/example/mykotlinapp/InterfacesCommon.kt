package com.example.mykotlinapp

data class SerialNumberDB(
    val id: Int =0,
    val sn: String="",
    val scanId: Int =0,
    val orderId: Int? = null,
    val position: Int =0,
    val parentId: Int? = null,
)

data class SerialNumberChild(
    val id: Int =0,
    val sn: String="",
    val materials: String?=null
)

data class ComponentDB(
    val materials: String ="",
    val details: String= "",
    val countItems: Int =0,
    val isBatch: Boolean =false,
    val id: Int=0,
)
data class OrderDB(
    val id: Int =0,
    val order: String = "",
    val details: String? = null,
    val materials: String="",
    val countItems: Int = 0,
    val scanId: Int =0,
    val status: String="",
    val isProduction: Boolean=false
)



sealed class Result {
  data class OrderResult(
        val orderDB: OrderDB = OrderDB(),
        val components:List<ComponentDB> = emptyList(),
        val serialNumbers: List<SerialNumberDB> = emptyList(),
     ): Result()

    data class ErrorResult(
        val errorMessage: String = ""
    ): Result()


    data class IdentResult(
        val serialNumberDB: SerialNumberDB= SerialNumberDB(),
        val orderResult: OrderResult = OrderResult(),
        val children: List<SerialNumberChild> = emptyList()
   ): Result()

    data class NewIdentResult(
        val newIdentNumber: String = "",
        val identScanData: String = "",
    ): Result()
}

sealed class ScanBody {
    data class ScanOrderBody (
        val data: String = "",
        val details: String? = null,
    ): ScanBody()

    data class ScanHomeBody (
        val data: String = "",
        val details: String? = null,
    ): ScanBody()

    data class IdentAssignBody (
        val newIdentNumber: String ="",
        val identScanData: String = "",
        val currentOrderNumber: String = "",
        val position: Int = 0,
    ): ScanBody()

    data class ScanIdentBody(
        val data: String = "",
        val details: String? = null,
        val currentOrderNumber: String? = null
    ): ScanBody()

    data class ScanInstallBody(
        val data: String = "",
        val parentSN: String = "",
        val materials: String = "",
    ): ScanBody()
}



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




