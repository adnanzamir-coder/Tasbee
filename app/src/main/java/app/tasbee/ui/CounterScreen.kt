package app.tasbee.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tasbee.TasbeeViewModel
import app.tasbee.data.Countable
import app.tasbee.data.Library
import app.tasbee.data.Passage
import app.tasbee.data.Routine
import app.tasbee.ui.theme.Gold

@Composable
fun CounterScreen(vm: TasbeeViewModel, modifier: Modifier = Modifier) {
    var showTarget by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val item = vm.item
    val routine = vm.routine
    val completed = vm.completedRoutine

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Tasbee",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = { showSettings = true }) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings")
            }
        }

        if (routine != null) {
            RoutineBanner(routine, vm.routineStep, onEnd = vm::endRoutine)
        }
        if (completed != null) {
            CompletedBanner(completed, onAgain = { vm.startRoutine(completed) }, onDismiss = vm::dismissCompleted)
        }

        ArabicText(
            item.arabic,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            size = if (item.arabic.length > 40) 24.sp else 34.sp,
        )
        Text(item.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            item.meaning,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (item is Passage) {
            TextButton(onClick = { vm.openPassage(item.id) }) { Text("Read ${item.name}") }
        }

        Spacer(Modifier.height(16.dp))
        CounterDial(count = vm.count, target = vm.target, rounds = vm.rounds, onTap = vm::increment)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = vm::undo, enabled = vm.count > 0) { Text("−1") }
            OutlinedButton(onClick = { showTarget = true }) {
                Text(if (vm.target > 0) "Target ${vm.target}" else "No limit")
            }
            OutlinedButton(onClick = { showReset = true }, enabled = vm.count > 0 || vm.rounds > 0) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset")
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Today ${formatNumber(vm.todayTotal)}  ·  All time ${formatNumber(vm.allTimeTotal)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))

        val tip = vm.tip
        TipCard(
            tip = tip,
            onCount = { vm.select(tip) },
            onNext = vm::nextTip,
            onRead = if (tip is Passage) ({ vm.openPassage(tip.id) }) else null,
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showTarget) {
        TargetDialog(
            current = vm.target,
            onPick = { vm.changeTarget(it); showTarget = false },
            onDismiss = { showTarget = false },
        )
    }
    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("Reset count?") },
            text = { Text("The current count and rounds go back to 0. Your daily and all-time totals are kept.") },
            confirmButton = { TextButton(onClick = { vm.reset(); showReset = false }) { Text("Reset") } },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancel") } },
        )
    }
    if (showSettings) {
        SettingsDialog(vm, onDismiss = { showSettings = false })
    }
}

@Composable
private fun CounterDial(count: Int, target: Int, rounds: Int, onTap: () -> Unit) {
    val complete = target > 0 && count >= target
    val progress = if (target > 0) (count.toFloat() / target).coerceIn(0f, 1f) else 0f
    val animated by animateFloatAsState(progress, label = "progress")
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arc = if (complete) Gold else MaterialTheme.colorScheme.primary
    val description = if (target > 0) "Count $count of $target. Tap to count." else "Count $count. Tap to count."

    Box(
        Modifier
            .fillMaxWidth(0.8f)
            .widthIn(max = 320.dp)
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClickLabel = "Count", role = Role.Button, onClick = onTap)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            val stroke = 14.dp.toPx()
            drawArc(track, 0f, 360f, useCenter = false, style = Stroke(stroke))
            if (animated > 0f) {
                drawArc(arc, -90f, 360f * animated, useCenter = false, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                formatNumber(count),
                fontSize = 76.sp,
                fontWeight = FontWeight.Medium,
                color = if (complete) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                if (target > 0) "of ${formatNumber(target)}" else "no limit",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (rounds > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    if (rounds == 1) "✓ 1 round" else "✓ $rounds rounds",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "tap to count",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun RoutineBanner(routine: Routine, step: Int, onEnd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(routine.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                val next = routine.steps.getOrNull(step + 1)?.let { Library.find(it.key)?.title }
                Text(
                    "Step ${step + 1} of ${routine.steps.size}" + (next?.let { " · next: $it" } ?: " · last step"),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(onClick = onEnd) { Text("End") }
        }
    }
}

@Composable
private fun CompletedBanner(routine: Routine, onAgain: () -> Unit, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${routine.title} complete", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("May Allah accept it from you.", style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onAgain) { Text("Again") }
                TextButton(onClick = onDismiss) { Text("Done") }
            }
        }
    }
}

@Composable
private fun TipCard(tip: Countable, onCount: () -> Unit, onNext: () -> Unit, onRead: (() -> Unit)?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (tip is Passage) "TIP · RECITE THIS SURAH" else "TIP · TRY SAYING THIS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
            )
            ArabicText(tip.arabic, modifier = Modifier.fillMaxWidth(), size = if (tip.arabic.length > 40) 20.sp else 26.sp)
            Text(tip.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(tip.meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                tip.howMany,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            TipText(tip.tip, tip.source)
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = onCount) { Text("Count this") }
                if (onRead != null) OutlinedButton(onClick = onRead) { Text("Read") }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onNext) { Text("Next tip") }
            }
        }
    }
}

@Composable
private fun TargetDialog(current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var custom by remember { mutableStateOf("") }
    val customValue = custom.toIntOrNull()?.takeIf { it > 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target") },
        text = {
            Column {
                listOf(33, 34, 99, 100, 1000, 0).forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = option == current, role = Role.RadioButton, onClick = { onPick(option) })
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == current, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(if (option == 0) "No limit" else formatNumber(option))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = custom,
                    onValueChange = { custom = it.filter(Char::isDigit).take(5) },
                    label = { Text("Custom number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { customValue?.let(onPick) }, enabled = customValue != null) { Text("Use custom") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SettingsDialog(vm: TasbeeViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingRow("Vibrate on each count", vm.vibrate, vm::updateVibrate)
                SettingRow("Keep screen on", vm.keepScreenOn, vm::updateKeepScreenOn)
                SettingRow("Count with volume buttons", vm.volumeKeys, vm::updateVolumeKeys)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    "Quran text: King Fahd Complex (Uthmani), via QuranEnc. English: Saheeh International. " +
                        "Arabic font: Amiri Quran (SIL Open Font License). Hadith numbers follow sunnah.com.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = null)
    }
}
