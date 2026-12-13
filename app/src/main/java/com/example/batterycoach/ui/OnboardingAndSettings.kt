package com.example.batterycoach.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterycoach.ui.components.KilnCard
import com.example.batterycoach.ui.components.OutlineButton
import com.example.batterycoach.ui.components.PrimaryButton
import com.example.batterycoach.ui.components.SectionTitle
import com.example.batterycoach.ui.theme.Kiln
import com.example.batterycoach.ui.theme.KilnType

/**
 * First-run screen (design 7.1). One step for MVP: Usage access, which is required
 * for F2/F3. The app still works without it (limited mode).
 */
@Composable
fun OnboardingScreen(
    hasUsageAccess: Boolean,
    onOpenUsageAccess: () -> Unit,
    onFinish: () -> Unit,
) {
    val k = Kiln.colors
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(k.ember))
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(8.dp).clip(CircleShape).background(k.line))
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "See where the\nbattery goes.",
            style = KilnType.Title.copy(fontSize = 34.sp, lineHeight = 38.sp),
            color = k.ink,
        )
        Text(
            "Battery Coach needs Usage access to show which apps you open and for how long. " +
                "Nothing leaves this phone.",
            style = KilnType.Body, color = k.inkMuted,
        )

        KilnCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Usage access", style = KilnType.Section, color = k.ink, modifier = Modifier.weight(1f))
                Text(
                    if (hasUsageAccess) "Granted" else "Not granted",
                    style = KilnType.Caption,
                    color = if (hasUsageAccess) k.moss else k.ochre,
                )
            }
            Text("Lets the app read app usage time. Needed for the top apps list and flags.",
                style = KilnType.Caption, color = k.inkMuted)
            OutlineButton("Open settings", onOpenUsageAccess)
        }

        Spacer(Modifier.weight(1f))
        PrimaryButton("Continue", onFinish)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            OutlineButton("Continue without it", onFinish)
        }
    }
}

/** Settings (design 7.6): sampling, permissions, clear log, about. */
@Composable
fun SettingsScreen(
    samplingEnabled: Boolean,
    onSampling: (Boolean) -> Unit,
    onClearLog: () -> Unit,
    onOpenUsageAccess: () -> Unit,
) {
    val k = Kiln.colors
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Settings", style = KilnType.Title, color = k.ink)

        KilnCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Battery sampling", style = KilnType.Body, color = k.ink)
                    Text("Record battery level every 15 minutes", style = KilnType.Caption, color = k.inkMuted)
                }
                Switch(
                    checked = samplingEnabled,
                    onCheckedChange = onSampling,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = k.paper,
                        checkedTrackColor = k.ink,
                        uncheckedThumbColor = k.inkMuted,
                        uncheckedTrackColor = k.surfaceHigh,
                        uncheckedBorderColor = k.line,
                    ),
                )
            }
        }

        KilnCard(onClick = onOpenUsageAccess) {
            Text("Usage access", style = KilnType.Body, color = k.ink)
            Text("Open Android's Usage access page", style = KilnType.Caption, color = k.inkMuted)
        }

        KilnCard(onClick = onClearLog) {
            Text("Clear battery log", style = KilnType.Body, color = k.ink)
            Text("Deletes all saved samples. Asks first.", style = KilnType.Caption, color = k.inkMuted)
        }

        SectionTitle("About")
        Text(
            "Battery Coach 0.1 (MVP)\nAll data stays on this phone. The app has no internet permission.\n" +
                "Screen time is a proxy for battery use; Android does not expose exact per-app percentages.",
            style = KilnType.Caption, color = k.inkMuted,
        )
    }
}
