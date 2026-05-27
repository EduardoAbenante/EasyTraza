package cat.copernic.easytraza.core.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Camp de selecció de data estilitzat segons el design system d’EasyTraza.
 *
 * Aquest component mostra un camp clicable que obre un diàleg amb un
 * `DatePicker` de Material3. Quan l’usuari confirma, la data seleccionada
 * es converteix a [LocalDate] i es retorna mitjançant [onDateSelected].
 *
 * Si no hi ha cap data seleccionada, es mostra el text del paràmetre [label].
 *
 * @param label Text a mostrar quan encara no s’ha seleccionat cap data.
 * @param date Data actual seleccionada, o `null` si no n’hi ha.
 * @param onDateSelected Callback que rep la nova data seleccionada.
 * @param modifier Modificador opcional per personalitzar el layout.
 * @param enabled Indica si el camp és interactiu o està deshabilitat.
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EasyDateField(
    label: String,
    date: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val datePickerState = rememberDatePickerState()
    var showPicker by remember { mutableStateOf(false) }

    EasyFieldBase(
        modifier = modifier,
        enabled = enabled
    ) {
        Text(
            text = date?.toString() ?: label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (date == null) BrownDark.copy(alpha = 0.5f) else BrownDark,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { showPicker = true }
        )
    }

    if (showPicker) {
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(localDate)
                    }
                    showPicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
