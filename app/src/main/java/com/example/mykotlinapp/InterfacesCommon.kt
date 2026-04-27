package com.example.mykotlinapp

data class SerialNumberChildN(
    val id: Int =0,
    val sn: String="",
    val materialNumber: String?=null
)

data class Batch(
    val batchId: Int =0,
    val batchName: String ="",
    val batchCount: Int =0,
    val materialNumber: String ="",
  )



open  class MaterialComponentInfo(
    val materialId: Int=0,
    val materialNumber: String = "",
    val materialDetails: String = "",
    val countItems: Int = 0,
    val isBatch: Boolean = false
)
class OrderComponentInfo(
    val position: Int =0,
    materialId: Int,
    materialNumber: String,
    materialDetails: String,
    countItems: Int,
    isBatch: Boolean
): MaterialComponentInfo(materialId, materialNumber, materialDetails, countItems, isBatch)



data class SerialNumberN(
    val id: Int =0,
    val sn: String="",
    val scanId: Int =0,
    val orderId:Int =0,
    val parentId: Int? =null,
    val parentSn: String? =null,
    val status: String? = null,
    val materialId: Int =0,
    val materialNumber: String="",
    val materialDetails: String="",
    val customerSN:  String? = null,
    val supplierSN: String ? = null
)

data class SerialNumberViewData(
    val sn: String="",
    val materialNumber: String="",
    val testResultCount: Int=0,
    val testResultNeeded: Int=0,
    val installedSnCount: Int=0,
    val installedSnNeeded: Int=0,
)

data class OrderData(
    val id: Int =0,
    val orderNumber: String = "",
    val status: String="",
    val scanId: Int =0,
    val isProduction: Boolean=false,

)

data class Test(
    val id: Int=0,
    val name: String= "",
    val units: String?= null,
    val isOrder: Boolean= false,
    val minValue: Float? = null,
    val maxValue: Float?= null,
    val isOkOnly: Boolean = false,

    val sample:  String? = null,
    val value:Int? = null,
    val isOk:  Boolean? = null,
    val comments: String= "",
)

data class TestGroup(
    val id: Int=0,
    val name: String= "",
    val isMain: Boolean = false,
    val tests: List<Test> = emptyList(),
    val materialNumber: String= "",
)

sealed class Result {
    data class OrderResultN(
        val orderData: OrderData = OrderData(),
        val orderComponentInfoList: List<OrderComponentInfo> = emptyList(),
        val assignedSerialNumbers: List<SerialNumberN> =emptyList(),
        var selectedPosition: Int? = null,
        val serialNumberViewDataList: List<SerialNumberViewData> = emptyList(),
    ): Result()

    data class IdentResultN(
        val serialNumber: SerialNumberN= SerialNumberN(),
        val orderResult: OrderResultN = OrderResultN(),
        val children: List<SerialNumberChildN> = emptyList(),
        val batches: List<Batch> = emptyList(),
        val materialComponentInfoList: List<MaterialComponentInfo> = emptyList(),
        val testGroups :List<TestGroup> = emptyList(),
    ): Result()

    data class NewIdentResult(
        val newIdentNumber: String = "",
        val identScanData: String = "",
    ): Result()
}

sealed class ScanBody {
    data class ScanOrderBody (
        val data: String = "",
        val newIdentNumber: String = "",
        val identScanData: String = "",
     ): ScanBody()

    data class ScanHomeBody (
        val data: String = "",
    ): ScanBody()



    data class ScanIdentBody(
        val data: String = "",
        val currentOrderNumber: String = "",
        val selectedPosition: Int = 0,
    ): ScanBody()

    data class IdentAssignBodyN (
        val newIdentNumber: String ="",
        val identScanData: String = "",
        val currentOrderNumber: String = "",
        val selectedPosition: Int = 0
    ): ScanBody()

    data class ScanInstallBodyN(
        val data: String = "",
        val sn: String = "",
        val materialNumber: String? = null,
    ): ScanBody()

    data class BatchBody (
        val name: String = "",
        val count: Int = 0,
        val materialNumber: String = "",
        val serialNumber: String = ""
    ): ScanBody()

    data class SNBody (
        val value: String = "",
        val isClient: Boolean = true,
        val serialNumber: String = ""
    ): ScanBody()

    data class TestBody (
        val value: Float? = null,
        val isOk: Boolean? =null,
        val isOkOnly: Boolean = false,
        val comments: String = "",
        val testId: Int = 0,
        val serialNumber: String = "",
        val isOrder: Boolean = false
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
    var order: String? = null,
    var endDate: String? = null,
    var materialPlanner: String? = null,
)




