package app.gymbro.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.gymbro.Placement

/** Quick max-reps test that sets starting levels on every chain. */
@Composable
fun PlacementDialog(onSave: (Placement) -> Unit, onSkip: () -> Unit, onDismiss: () -> Unit) {
    val fields = remember {
        listOf(
            "Max push-ups in a row" to mutableStateOf(""),
            "Max pull-ups (or chin-ups)" to mutableStateOf(""),
            "Max dips (rings or parallettes)" to mutableStateOf(""),
            "Hollow body hold (seconds)" to mutableStateOf(""),
            "Max bodyweight squats" to mutableStateOf(""),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find your level") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Do each one fresh with good form, or give your best guess. Enter 0 if you can't do one yet. You can fine-tune every level in the Workouts tab later.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                fields.forEach { (label, state) ->
                    OutlinedTextField(
                        value = state.value,
                        onValueChange = { v -> state.value = v.filter { it.isDigit() }.take(3) },
                        label = { Text(label) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = fields.map { it.second.value.toIntOrNull() ?: 0 }
                onSave(Placement(v[0], v[1], v[2], v[3], v[4]))
            }) { Text("Set my levels") }
        },
        dismissButton = { TextButton(onClick = onSkip) { Text("Skip") } },
    )
}
