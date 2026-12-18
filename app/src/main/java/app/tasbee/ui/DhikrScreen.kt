package app.tasbee.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tasbee.TasbeeViewModel
import app.tasbee.data.Dhikr
import app.tasbee.data.Library
import app.tasbee.data.Routine

@Composable
fun DhikrScreen(vm: TasbeeViewModel, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("Dhikr", "Words of remembrance, and why each one is worth saying.") }
        item { SectionLabel("Guided routines") }
        items(Library.routines, key = { it.id }) { routine ->
            RoutineCard(routine, onStart = { vm.startRoutine(routine) })
        }
        item { SectionLabel("Dhikr") }
        items(Library.dhikr, key = { it.id }) { dhikr ->
            DhikrCard(dhikr, onCount = { vm.select(dhikr) })
        }
    }
}

@Composable
private fun RoutineCard(routine: Routine, onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(routine.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(routine.description, style = MaterialTheme.typography.bodyMedium)
            Text(
                routine.steps.joinToString("  →  ") { step ->
                    "${Library.find(step.key)?.title ?: step.key} ×${step.target}"
                },
                style = MaterialTheme.typography.labelMedium,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    routine.source,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    fontStyle = FontStyle.Italic,
                )
                Button(onClick = onStart) { Text("Start") }
            }
        }
    }
}

@Composable
private fun DhikrCard(dhikr: Dhikr, onCount: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ArabicText(
                dhikr.arabic,
                modifier = Modifier.fillMaxWidth(),
                size = if (dhikr.arabic.length > 40) 22.sp else 28.sp,
            )
            Text(dhikr.transliteration, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(dhikr.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(dhikr.howMany, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            TipText(dhikr.tip, dhikr.source, Modifier.padding(top = 2.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalButton(onClick = onCount) { Text("Count ×${dhikr.target}") }
            }
        }
    }
}
