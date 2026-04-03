package com.example.mykotlinapp



data class Credentials(
    val email: String ="",
    val password: String =""
)

data class Token (val token: String ="")




data class InfoMessage (val header: String? = null, val message: String = "")

data class ScanResult (
    val orderDB: OrderDB? = null,
    val components: List<ComponentDB>? = null,
    val serialNumbers: List<SerialNumberDB>? = null,
    val errorMessage: String? = null,
    val serialNumberDB: SerialNumberDB? = null,
    val orderResult: Result.OrderResult? = null,
    val newIdentNumber: String? = null,
    val identScanData: String? = null,
    val children: List<SerialNumberChild>? = null
)



