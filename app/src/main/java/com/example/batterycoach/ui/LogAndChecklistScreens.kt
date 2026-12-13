package com.example.batterycoach.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterycoach.data.ChecklistItem
import com.example.batterycoach.domain.Range
import com.example.batterycoach.ui.components.DrainChart
import com.example.batterycoach.ui.components.KilnCard
import com.example.batterycoach.ui.components.OutlineButton
import com.example.batterycoach.ui.components.SectionTitle
import com.example.batterycoach.ui.components.Segmented
import com.example.batterycoach.ui.components.StatusDot
import com.example.batterycoach.ui.theme.Kiln
import com.example.batterycoach.ui.theme.KilnType

/** Battery log: drain stats and the level chart (design 7.4). */
@Composable
fun BatteryLogScreen(
    state: CoachUiState,
    onRange: (Range) -> Unit,
    onClear: () -> Unit,
) {
    val k = Kiln.colors
    val now = System.currentTimeMillis()
    val from = now - state.logRange.millis
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Battery log", style = KilnType.Title, color = k.ink, modifier = Modifier.weight(1f))
            Segmented(
                options = listOf(Range.TODAY to "Today", Range.WEEK to "7 days"),
                selected = state.logRange,
                onSelect = onRange,
            )
        }
        Text("Average drain while unplugged", style = KilnType.Caption, color = k.inkMuted)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KilnCard(modifier = Modifier.weight(1f)) {
                Text(state.logRange.label, style = KilnType.Caption, color = k.inkMuted)
                Text(
                    state.drain.percentPerHour?.let { "%.1f %%/h".format(it) } ?: "—",
                    style = KilnType.Figure.copy(fontSize = 22.sp),
                    color = k.ember,
                )
            }
            KilnCard(modifier = Modifier.weight(1f)) {
                Text("Samples", style = KilnType.Caption, color = k.inkMuted)
                Text("${state.logSamples.size}", style = KilnType.Figure.copy(fontSize = 22.sp), color = k.ink)
            }
        }

        KilnCard {
            Text("Battery %", style = KilnType.Caption, color = k.inkMuted)
            Spacer(Modifier.height(8.dp))
            if (state.logSamples.size < 2) {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Keep the phone with you for an hour to see a trend.",
                        style = KilnType.Caption, color = k.inkMuted,
                    )
                }
            } else {
                DrainChart(samples = state.logSamples, from = from, to = now)
            }
        }

        Text(
            "Samples every 15 minutes. Gaps mean the phone was off or Android paused sampling.",
            style = KilnType.Caption, color = k.inkMuted,
        )

        OutlineButton("Clear battery log") { confirmClear = true }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear the battery log?") },
            text = { Text("All saved battery samples will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClear() }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            },
        )
    }
}

/** Checklist of battery-saving settings with a Fix button per row (design 7.5). */
@Composable
fun ChecklistScreen(state: CoachUiState) {
    val k = Kiln.colors
    val context = LocalContext.current
    val okCount = state.checklist.count { it.isOk }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 16.dp, bottom = 96.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Checklist", style = KilnType.Title, color = k.ink, modifier = Modifier.weight(1f))
                Text("$okCount of ${state.checklist.size}", style = KilnType.Figure, color = k.inkMuted)
            }
            Spacer(Modifier.height(4.dp))
            SectionTitle("Tune these to make the battery last longer.")
        }
        items(state.checklist, key = { it.id }) { item ->
            ChecklistRow(item) {
                item.fixIntent()?.let { intent ->
                    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(item: ChecklistItem, onFix: () -> Unit) {
    val k = Kiln.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(k.surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusDot(item.isOk)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = KilnType.Body, color = k.ink)
            Text(item.currentValue, style = KilnType.Caption, color = k.inkMuted)
        }
        if (item.isOk) {
            Text("Done", style = KilnType.Caption, color = k.moss)
        } else {
            OutlineButton("Fix", onFix)
        }
    }
}
