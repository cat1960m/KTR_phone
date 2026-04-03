package com.example.mykotlinapp

import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray


val getNewIdentResult: (Result?) -> Result.NewIdentResult? = { result ->
  result as? Result.NewIdentResult
}

val getOrderResult: (Result?) -> Result.OrderResult? = { result ->
  when (result) {
    is Result.IdentResult -> null
    is Result.OrderResult -> result
    else -> null
  }
}


val getSerialNumberResult: (Result?) -> Result.IdentResult? = { result ->
  result as? Result.IdentResult
}

val isOrderResultFull: (Result.OrderResult) -> Boolean = { orderResult ->
  orderResult.orderDB.countItems <= orderResult.serialNumbers.count()
}

fun convertScanResultToResult (response: ScanResult?, setErrorMessage: (String) -> Unit): Result? {
  if (response?.errorMessage != null && response.errorMessage.isNotEmpty()) {
    setErrorMessage(response.errorMessage)
    return null
  } else {
    setErrorMessage("")

    if (response != null && response.orderDB != null ) {
         return Result.OrderResult(
          orderDB = response.orderDB.copy(),
          components = response.components ?: emptyList(),
          serialNumbers = response.serialNumbers ?: emptyList()
        )
    }

    if (response != null && response.orderResult != null && response.serialNumberDB != null ) {
        return Result.IdentResult(
          orderResult = response.orderResult.copy(),
          serialNumberDB = response.serialNumberDB.copy(),
          children = response.children ?: emptyList()
        )
    }

    if (response != null && response.newIdentNumber != null) {
      return Result.NewIdentResult(
        newIdentNumber = response.newIdentNumber,
        identScanData = response.identScanData ?: "",
      )
    }
  }
  return null;
}

fun getNotAssignedPositions (orderResult: Result.OrderResult): MutableList<Int> {
  val lastItem = orderResult.orderDB.countItems - 1
  val assignedSerialNumberPositions =
    orderResult.serialNumbers.map {serialNumber -> serialNumber.position }
  val notAssignedPositions: MutableList<Int> = mutableListOf()

  for ( i in 0..lastItem) {
    val num = (i + 1) * 10

    if (num !in assignedSerialNumberPositions) {
      notAssignedPositions.add(num)
    }
  }

  return notAssignedPositions
}

fun saveScanToLocal(data: String, prefs: SharedPreferences) {
  val saved = prefs.getString("scans", "[]")
  val items = try {
    JSONArray(saved)
  } catch (_: Exception) {
    JSONArray()
  }

  items.put(data)
  prefs.edit { putString("scans", items.toString()) }
}