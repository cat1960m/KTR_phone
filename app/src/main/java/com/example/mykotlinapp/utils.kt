package com.example.mykotlinapp

import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray


val getNewIdentResult: (Result?) -> Result.NewIdentResult? = { result ->
  result as? Result.NewIdentResult
}

val getOrderResult: (Result?) -> Result.OrderResultN? = { result ->
  result as? Result.OrderResultN
}

val getSerialNumberResult: (Result?) -> Result.IdentResultN? = { result ->
  result as? Result.IdentResultN
}

fun getSelInfo(orderResult: Result.OrderResultN): OrderComponentInfo? {
  return orderResult.orderComponentInfoList.find{item -> item.position == orderResult.selectedPosition}
}

fun getCountAssignedSN(orderResult: Result.OrderResultN, selInfo:OrderComponentInfo?): Int {
  return    orderResult.assignedSerialNumbers
    .filter{item -> item.materialNumber == selInfo?.materialNumber}.count()
}

fun isOrderResultFull(orderResult: Result.OrderResultN):Boolean{
  val selInfo = getSelInfo(orderResult)
  val countAssigned = getCountAssignedSN(orderResult,selInfo)
  val neededCount = selInfo?.countItems ?: 0

  return neededCount <= countAssigned
}

fun getPositionOrNull(result: Result): Int? {
  var orderResult: Result.OrderResultN? = null;

  if (result is Result.OrderResultN) {
    orderResult = result as Result.OrderResultN
  }

  if (result is Result.IdentResultN){
    orderResult = result.orderResult
  }

  if (orderResult != null) {
    val countInfo = orderResult.orderComponentInfoList.count();

    if (countInfo == 1) {
      return orderResult.orderComponentInfoList[0].position
    }
  }

  return null;
}

fun getFirstPosition(orderResult: Result.OrderResultN): Int {
  val countInfo = orderResult.orderComponentInfoList.count();

  if(countInfo > 0 ) {
    return orderResult.orderComponentInfoList[0].position
  }

  return DEFAULT_POSITION;
}



fun convertScanResultToResult (response: ScanResult?, setErrorMessage: (String) -> Unit): Result? {
  if (response?.errorMessage != null && response.errorMessage.isNotEmpty()) {
    setErrorMessage(response.errorMessage)
    return null
  } else {
    setErrorMessage("")

    if (response != null && response.orderData != null ) {
         return Result.OrderResultN(
          orderData = response.orderData.copy(),
           response.orderComponentInfoList ?: emptyList(),
           response.assignedSerialNumbers ?: emptyList(),
           selectedPosition = response.selectedPosition,
           serialNumberViewDataList = response.serialNumberViewDataList ?: emptyList()
         )
    }

    if (response != null && response.orderResult != null && response.serialNumber != null ) {
        return Result.IdentResultN(
          orderResult = response.orderResult.copy(),
          serialNumber = response.serialNumber.copy(),
          children = response.children ?: emptyList(),
          batches = response.batches ?: emptyList(),
          materialComponentInfoList = response.materialComponentInfoList ?: emptyList(),
          testGroups = response.testGroups ?: emptyList()
        )
    }

    if (response != null && response.newIdentNumber != null) {
      return Result.NewIdentResult(
        newIdentNumber = response.newIdentNumber,
        identScanData = response.identScanData ?: ""
      )
    }
  }
  return null;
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