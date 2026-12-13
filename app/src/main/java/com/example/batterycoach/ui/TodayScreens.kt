package com.example.batterycoach.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterycoach.domain.AppUsage
import com.example.batterycoach.domain.Flag
import com.example.batterycoach.domain.FlagEngine
import com.example.batterycoach.domain.Range
import com.example.batterycoach.domain.Severity
import com.example.batterycoach.ui.components.AppIcon
import com.example.batterycoach.ui.components.BatteryTicks
import com.example.batterycoach.ui.components.FlagChip
import com.example.batterycoach.ui.components.KilnCard
import com.example.batterycoach.ui.components.OutlineButton
import com.example.batterycoach.ui.components.PrimaryButton
import com.example.batterycoach.ui.components.SectionTitle
import com.example.batterycoach.ui.components.Segmented
import com.example.batterycoach.ui.theme.Kiln
import com.example.batterycoach.ui.theme.KilnType

/** Dashboard: battery now, drain, and top apps with flags (design 7.2). */
@Composable
fun TodayScreen(
    state: CoachUiState,
    onRange: (Range) -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
) {
    val k = Kiln.colors
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Today", style = KilnType.Title, color = k.ink)
                Segmented(
                    options = listOf(Range.TODAY to "Today", Range.WEEK to "7 days"),
                    selected = state.range,
                    onSelect = onRange,
                )
            }
        }

        item { BatteryHero(state) }

        if (!state.hasUsageAccess) {
            item {
                KilnCard {
                    Text("Usage access is off", style = KilnType.Section, color = k.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Turn it on to see which apps drain your battery. The battery log still works.",
                        style = KilnType.Caption, color = k.inkMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton("Open usage access", onOpenUsageAccess)
                }
            }
        } else {
            item {
                SectionTitle("Top apps", "Screen time is a proxy for battery use. Android does not expose exact per-app %.")
            }
            if (state.apps.isEmpty()) {
                item {
                    Text("No app usage yet for this range.", style = KilnType.Caption, color = k.inkMuted)
                }
            }
            items(state.apps, key = { it.packageName }) { app ->
                AppRow(
                    app = app,
                    icon = remember(app.packageName) { runCatching {
                        context.packageManager.getApplicationIcon(app.packageName) }.getOrNull() },
                    onOpen = { onOpenApp(app.packageName) },
                    onFix = {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${app.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun BatteryHero(state: CoachUiState) {
    val k = Kiln.colors
    val latest = state.latest
    val level = latest?.level ?: -1

    KilnCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                if (level >= 0) "$level%" else "--",
                style = KilnType.Display, color = k.ink,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                when {
                    latest == null -> "Waiting for first sample"
                    latest.charging -> "Charging"
                    else -> "On battery"
                },
                style = KilnType.Caption,
                color = if (latest?.charging == true) k.moss else k.inkMuted,
            )
        }
        Spacer(Modifier.height(14.dp))
        if (level >= 0) BatteryTicks(level)
        Spacer(Modifier.height(10.dp))

        val rate = state.drain.percentPerHour
        val text = when {
            latest?.charging == true -> "Charging"
            rate == null -> "Drain rate needs about an hour of data"
            else -> {
                val hoursLeft = if (rate > 0) level / rate else null
                val left = hoursLeft?.let { h ->
                    val mins = (h * 60).toInt()
                    " · ${mins / 60} h ${mins % 60} m left"
                } ?: ""
                "Drains about ${"%.1f".format(rate)}%/h$left"
            }
        }
        Text(text, style = KilnType.Caption, color = k.inkMuted)
    }
}

@Composable
private fun AppRow(
    app: AppUsage,
    icon: android.graphics.drawable.Drawable?,
    onOpen: () -> Unit,
    onFix: () -> Unit,
) {
    val k = Kiln.colors
    val flags = FlagEngine.flagsFor(app)
    val top = flags.firstOrNull()
    val accent = when (top?.severity) {
        Severity.HIGH -> k.ember
        Severity.WARNING -> k.ochre
        null -> null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(k.surface)
            .clickable(onClick = onOpen),
    ) {
        // Left stripe: ochre = rarely opened, ember = heavy use. Flagged rows only.
        if (accent != null) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(accent))
        }
        Row(
            modifier = Modifier.weight(1f).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(icon)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.label, style = KilnType.Body, color = k.ink, maxLines = 1)
                if (top != null) {
                    Spacer(Modifier.height(4.dp))
                    FlagChip(FlagEngine.reason(top), accent ?: k.inkMuted)
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(FlagEngine.formatDuration(app.foregroundMillis), style = KilnType.Figure, color = k.ink)
            Spacer(Modifier.width(10.dp))
            OutlineButton("Fix", onFix)
        }
    }
}

/** App detail: usage, opens, standby bucket, flags and the fix steps (design 7.3). */
@Composable
fun AppDetailScreen(
    app: AppUsage?,
    onBack: () -> Unit,
) {
    val k = Kiln.colors
    val context = LocalContext.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding()
            .verticalScroll(scroll).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlineButton("← Back", onBack)
            Spacer(Modifier.width(12.dp))
            Text(app?.label ?: "App", style = KilnType.Title, color = k.ink)
        }

        if (app == null) {
            Text("This app is no longer in the list.", style = KilnType.Body, color = k.inkMuted)
            return@Column
        }

        KilnCard {
            Text("Foreground time", style = KilnType.Caption, color = k.inkMuted)
            Text(FlagEngine.formatDuration(app.foregroundMillis), style = KilnType.Display.copy(fontSize = 40.sp), color = k.ink)
            Spacer(Modifier.height(8.dp))
            Text("Opened ${app.opens} times · Standby bucket: ${app.bucket?.name?.lowercase()?.replace('_', ' ') ?: "unknown"}",
                style = KilnType.Caption, color = k.inkMuted)
        }

        SectionTitle("Why it is listed")
        val flags: List<Flag> = FlagEngine.flagsFor(app)
        if (flags.isEmpty()) {
            Text("Used normally. No flag needed.", style = KilnType.Body, color = k.inkMuted)
        } else {
            flags.forEach { f ->
                FlagChip(FlagEngine.reason(f), if (f.severity == Severity.HIGH) k.ember else k.ochre)
            }
        }

        KilnCard {
            SectionTitle("Fix this app")
            Spacer(Modifier.height(8.dp))
            StepLine(1, "Open Battery for this app")
            StepLine(2, "Choose Optimized, or Restricted if you rarely need it")
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Open app settings", onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${app.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            })
        }
    }
}

@Composable
private fun StepLine(n: Int, text: String) {
    val k = Kiln.colors
    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(24.dp).clip(CircleShape).background(k.ink),
        ) { Text("$n", style = KilnType.Caption, color = k.paper) }
        Spacer(Modifier.width(10.dp))
        Text(text, style = KilnType.Body, color = k.ink)
    }
}
