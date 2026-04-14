import android.content.Context
import com.example.mykotlinapp.COMPLETED_STATUS
import com.example.mykotlinapp.INCORRECT_DATA
import com.example.mykotlinapp.INSTALLED_STATUS
import com.example.mykotlinapp.InfoMessage
import com.example.mykotlinapp.KTR_ASSIGNED
import com.example.mykotlinapp.KTR_INSTALLED
import com.example.mykotlinapp.ORDER_FULL
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.ScanBody
import com.example.mykotlinapp.actions.actionSendScan
import com.example.mykotlinapp.isOrderResultFull

suspend fun actionNewScan(
    scanText: String,
    setScanText: (String) -> Unit,
    firstScanResult: Result?,
    setFirstScanResult: (Result) -> Unit,
    setLastOrderResult: (Result.OrderResultN) -> Unit,
    selectedMaterialNumber: String?,
    isHome: Boolean,
    goHome: () -> Unit,
    setErrorMessage: (String)-> Unit,
    setInfoMessage: (InfoMessage) -> Unit,
    context: Context,
) {
    val trinmScanText = scanText.trim()
    setScanText("");
    if(trinmScanText.isNotEmpty()) {
             if (isHome) {
                val responseScanData: Result? = actionSendScan(
                    scanBody = ScanBody.ScanHomeBody(data = trinmScanText),
                    setErrorMessage = setErrorMessage,
                    context,
                )

                if (responseScanData != null) {
                    setFirstScanResult(responseScanData)
                }

            } else if (firstScanResult != null) {
                 if (firstScanResult is Result.NewIdentResult) {
                     val firstNewIdentResult = firstScanResult as Result.NewIdentResult

                     val responseScanData: Result? = actionSendScan(
                         scanBody = ScanBody.ScanOrderBody(
                             data = trinmScanText,
                             newIdentNumber = firstNewIdentResult.newIdentNumber,
                             identScanData = firstNewIdentResult.identScanData
                         ),
                         setErrorMessage = setErrorMessage,
                         context = context
                     )

                     if (responseScanData != null) {
                         if (responseScanData is Result.IdentResultN) {
                             setFirstScanResult (responseScanData.orderResult)
                             setInfoMessage (InfoMessage(
                                 header = KTR_ASSIGNED,
                                 message = responseScanData.serialNumber.sn
                             ))
                         } else if (responseScanData is Result.OrderResultN) {
                             setLastOrderResult(responseScanData)
                         } else {
                             setErrorMessage(INCORRECT_DATA)
                         }
                     }
                 }

                 if (firstScanResult is Result.OrderResultN) {
                     val firstOrderResult =firstScanResult as Result.OrderResultN

                     firstOrderResult.selectedPosition?.let { position ->
                         var isError = false

                         if (isOrderResultFull(firstOrderResult)) {
                             setErrorMessage(ORDER_FULL)
                             isError = true
                         }

                         if (!isError) {
                             val responseScanData: Result? = actionSendScan(
                                 scanBody = ScanBody.ScanIdentBody(
                                     data = trinmScanText,
                                     currentOrderNumber = firstOrderResult.orderData.orderNumber,
                                     selectedPosition = position,
                                 ),
                                 setErrorMessage = setErrorMessage,
                                 context = context
                             )

                             if (responseScanData != null) {
                                 if (responseScanData is Result.IdentResultN) {
                                     setFirstScanResult(responseScanData.orderResult)
                                     setInfoMessage(InfoMessage(
                                         header = KTR_ASSIGNED,
                                         message = responseScanData.serialNumber.sn
                                     ))
                                 } else {
                                     setErrorMessage(INCORRECT_DATA)
                                 }
                             }
                         }
                     }
                 }

                 if (firstScanResult is Result.IdentResultN) {
                     val firstIdentResult = firstScanResult as Result.IdentResultN
                     val isInProgress =
                         firstIdentResult.serialNumber.status != INSTALLED_STATUS && firstIdentResult.serialNumber.status != COMPLETED_STATUS
                     val isCompleted = firstIdentResult.serialNumber.status == COMPLETED_STATUS

                     if ((isInProgress && selectedMaterialNumber != null) || isCompleted) {
                         val responseScanData: Result? = actionSendScan(
                             scanBody = ScanBody.ScanInstallBodyN(
                                 data = trinmScanText,
                                 sn = firstIdentResult.serialNumber.sn,
                                 materialNumber = if (isCompleted) null else selectedMaterialNumber
                             ),
                             setErrorMessage = setErrorMessage,
                             context,
                         )

                         if (responseScanData != null) {
                             if (responseScanData is Result.IdentResultN) {
                                 val isStartParent =
                                     responseScanData.serialNumber.sn == firstIdentResult.serialNumber.sn
                                 setInfoMessage (InfoMessage(
                                     header = KTR_INSTALLED,
                                     message = if (!isStartParent) firstIdentResult.serialNumber.sn else trinmScanText
                                 ))

                                 if (isStartParent) {
                                     setFirstScanResult(responseScanData)
                                 } else {
                                     goHome()
                                 }
                             } else {
                                 setErrorMessage(INCORRECT_DATA)
                             }
                         }
                     }
                 }
            }
    }
}