package com.example.mykotlinapp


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
  orderResult.resultOrder.countItems <=
          orderResult.assignedSerialNumberPositions.count()
}

fun convertScanResultToResult (response: ScanResult?, setErrorMessage: (String) -> Unit): Result? {
  if (response?.errorMessage != null && response.errorMessage.isNotEmpty()) {
    setErrorMessage(response.errorMessage)
    return null
  } else {
    setErrorMessage("")

    if (response != null && response.resultOrder != null) {
      if (response.resultSerialNumber == null) {
        return Result.OrderResult(
          resultOrder = response.resultOrder.copy(),
          assignedSerialNumberPositions = response.assignedSerialNumberPositions
            ?: emptyList(),
          isIdentAddedToOrder = response.isIdentAddedToOrder ?: false,
        )
      } else {
        return Result.IdentResult(
          resultOrder = response.resultOrder.copy(),
          assignedSerialNumberPositions = response.assignedSerialNumberPositions
            ?: emptyList(),
          isIdentAddedToOrder = response.isIdentAddedToOrder ?: false,
          resultSerialNumber = response.resultSerialNumber.copy()
        )
      }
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
  val lastItem = orderResult.resultOrder.countItems - 1
  val assignedSerialNumberPositions =
    orderResult.assignedSerialNumberPositions
  val notAssignedPositions: MutableList<Int> = mutableListOf()
  for ( i in 0..lastItem) {
    val num = (i + 1) * 10

    if (num !in assignedSerialNumberPositions) {
      notAssignedPositions.add(num)
    }
  }

  return notAssignedPositions
}