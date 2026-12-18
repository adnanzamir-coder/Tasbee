package app.tasbee.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tasbee.TasbeeViewModel
import app.tasbee.data.Library
import app.tasbee.data.Passage
import app.tasbee.data.Verse
import app.tasbee.data.toArabicDigits

@Composable
fun SurahsScreen(vm: TasbeeViewModel, modifier: Modifier = Modifier) {
    val open = Library.passage(vm.openPassageId)
    if (open != null) {
        PassageDetail(
            passage = open,
            modifier = modifier,
            onBack = { vm.openPassageId = null },
            onCount = { vm.select(open) },
        )
        return
    }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("Surahs", "Short surahs and verses to recite, each with a tip on when and why.") }
        items(Library.passages, key = { it.id }) { passage ->
            PassageRow(passage, onClick = { vm.openPassageId = passage.id })
        }
    }
}

@Composable
private fun PassageRow(passage: Passage, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(CardDefaults.shape).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(passage.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${passage.englishName} · ${passage.reference}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    passage.howMany,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            ArabicText(passage.arabicName, size = 22.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PassageDetail(passage: Passage, modifier: Modifier, onBack: () -> Unit, onCount: () -> Unit) {
    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(passage.name) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ArabicText(passage.arabicName, size = 32.sp)
                    Text(
                        "${passage.englishName} · ${passage.reference}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "TIP · WHEN AND WHY",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(passage.howMany, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        TipText(passage.tip, passage.source, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Button(onClick = onCount) { Text("Count recitations") }
                    }
                }
            }
            if (passage.showBismillah) {
                item {
                    ArabicText(Library.bismillah, modifier = Modifier.fillMaxWidth().padding(top = 4.dp), size = 26.sp)
                }
            }
            items(passage.verses, key = { "${it.surah}:${it.number}" }) { verse ->
                VerseBlock(verse)
            }
            item {
                Text(
                    "Arabic: King Fahd Complex Uthmani text. English: Saheeh International. " +
                        "Transliteration is a reading aid; learn pronunciation from a teacher or reciter.",
                    style = MaterialTheme.typography.labelSmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun VerseBlock(verse: Verse) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ArabicText(
            "${verse.arabic} \uFD3F${verse.number.toArabicDigits()}\uFD3E",
            modifier = Modifier.fillMaxWidth(),
            size = 28.sp,
            align = TextAlign.Right,
        )
        Text(
            verse.transliteration,
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.primary,
        )
        Text("${verse.number}. ${verse.english}", style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}
