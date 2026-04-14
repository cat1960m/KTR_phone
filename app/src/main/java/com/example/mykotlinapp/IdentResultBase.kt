
import android.content.Context
import com.example.mykotlinapp.COMPLETED_STATUS
import com.example.mykotlinapp.DeleteConfirmModals
import com.example.mykotlinapp.INSTALLED_STATUS
import com.example.mykotlinapp.MenuIIcons
import com.example.mykotlinapp.MenuItem
import com.example.mykotlinapp.OldIdentMode
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.mykotlinapp.BodyHeader
import com.example.mykotlinapp.InfoMessage
import com.example.mykotlinapp.Result
import com.example.mykotlinapp.actions.actionDeleteSN
import kotlinx.coroutines.launch


@Composable
fun IdentResultBase(
    changeState: (OldIdentMode) -> Unit,
    identResult: Result.IdentResultN,
    setErrorMessage: (String) -> Unit,
    setInfoMessage : (InfoMessage?) -> Unit,
    goHome: () -> Unit,
    context: Context,
) {
    val status = identResult.serialNumber.status ?: identResult.orderResult.orderData.status;

    val isStatusCompleted = status == COMPLETED_STATUS
    val isStatusInstalled = status == INSTALLED_STATUS

    val scope = rememberCoroutineScope()

    val handleDelete : ( Boolean, String) -> Unit = {isAssigned, text ->
        scope.launch {
            actionDeleteSN(
                firstScanResult = identResult,
                context = context,
                onDelete = {
                    setInfoMessage(InfoMessage(message=text))
                    goHome()
                },
                setErrorMessage = setErrorMessage,
                isAssigned = isAssigned
            )

        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        BodyHeader()
        if(isStatusCompleted) {
                MenuItem(
                    text = "Installation in assembly",
                    header = null,
                    onPress = { },
                    icon = MenuIIcons.REDO,
                    isBorder = true
                )
         }else if(isStatusInstalled) {
                DeleteConfirmModals(
                    textMenu= "Deinstall",
                    textModal="DEINSTALL",
                    onDelete = {handleDelete(false, "Deinstalled")},
                    icon= MenuIIcons.UNDO
                )
         } else {
            Column {
                 MenuItem(
                    header = "Prod.-accomp. insp.",
                    text = "Dyn. WUch. >",
                    onPress = { OldIdentMode.TEST },
                    icon = MenuIIcons.LIST
                )

                MenuItem(
                    header = "Register build-in",
                    text = "components / batch",
                    onPress = { changeState(OldIdentMode.REGISTER )},
                    icon = MenuIIcons.TREE
                )

                MenuItem(
                    text = "Add Client-/Supplier- SN",
                    onPress = { changeState(OldIdentMode.ADD_SN )},
                    header = null,
                    icon = MenuIIcons.RECORD
                )

                DeleteConfirmModals(
                    textMenu= "Delete assignment",
                    textModal="DELETE ASSIGNMENT",
                    onDelete = {handleDelete(true, "Assignment deleted")},
                    icon= MenuIIcons.DELETE
                )
            }
        }
    }
}
