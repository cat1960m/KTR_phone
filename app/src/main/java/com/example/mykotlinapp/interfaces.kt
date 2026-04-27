package com.example.mykotlinapp

import com.example.mykotlinapp.Result.OrderResultN


data class Credentials(
    val email: String ="",
    val password: String =""
)

data class Token (val token: String ="")

data class InfoMessage (val header: String? = null, val message: String = "")

data class ScanResult (
    val orderData: OrderData? = null,
    val orderComponentInfoList: List<OrderComponentInfo>? = null,
    val assignedSerialNumbers: List<SerialNumberN>? = null,
    val selectedPosition: Int? = null,

    val serialNumber: SerialNumberN? = null,
    val orderResult: OrderResultN? = null,
    val children: List<SerialNumberChildN>? = null,
    val materialComponentInfoList: List<MaterialComponentInfo>? = null,
    val testGroups: List<TestGroup>? = null,
    val serialNumberViewDataList: List<SerialNumberViewData>? = null,

    val errorMessage: String? = null,

    val newIdentNumber: String? = null,
    val identScanData: String? = null,
    val batches: List<Batch>? = null,

)


