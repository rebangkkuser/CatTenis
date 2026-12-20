package org.bangkkuser.cattennis.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.bangkkuser.cattennis.R
import org.bangkkuser.cattennis.audio.SoundEvent
import org.bangkkuser.cattennis.data.AppPreferences
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.ui.LocalSound
import org.bangkkuser.cattennis.ui.components.ScreenHeader
import org.bangkkuser.cattennis.ui.components.rememberClick

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
) {
    val sound = LocalSound.current
    val click = rememberClick()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var showResetDialog by remember { mutableStateOf(false) }
    var showResetStatsDialog by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val content = prefs.exportJson()
            scope.launch {
                val ok = writeBackupText(context, uri, content)
                showToast(
                    context,
                    if (ok) R.string.data_export_success else R.string.data_export_failed,
                )
            }
        }
    }

    val exportXmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/xml"),
    ) { uri ->
        if (uri != null) {
            val content = prefs.exportXml()
            scope.launch {
                val ok = writeBackupText(context, uri, content)
                showToast(
                    context,
                    if (ok) R.string.data_export_success else R.string.data_export_failed,
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val read = readBackupText(context, uri)
                val previousLanguage = prefs.language
                val ok = read.isSuccess && runCatching {
                    prefs.importBackup(read.getOrThrow())
                }.isSuccess
                showToast(
                    context,
                    if (ok) R.string.data_import_success else R.string.data_import_failed,
                )
                if (ok && prefs.language != previousLanguage) {
                    activity?.recreate()
                }
            }
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                onBack = onBack,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                ToggleSettingCard(
                    icon = Icons.Rounded.VolumeUp,
                    title = stringResource(R.string.settings_sound),
                    description = stringResource(R.string.settings_sound_desc),
                    checked = prefs.soundEnabled,
                    onCheckedChange = { value ->
                        prefs.updateSoundEnabled(value)
                        if (value) sound.play(SoundEvent.CLICK, enabled = true)
                    },
                )
                Spacer(Modifier.height(12.dp))
                ToggleSettingCard(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.settings_haptics),
                    description = stringResource(R.string.settings_haptics_desc),
                    checked = prefs.hapticsEnabled,
                    onCheckedChange = { value ->
                        prefs.updateHapticsEnabled(value)
                        if (value) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )

                Spacer(Modifier.height(12.dp))
                SettingCard {
                    SettingHeader(
                        icon = Icons.Rounded.Language,
                        title = stringResource(R.string.settings_language),
                        description = stringResource(R.string.settings_language_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        ChoiceButton(
                            label = stringResource(R.string.language_auto_label),
                            selected = prefs.language == AppPreferences.LANGUAGE_AUTO,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                click()
                                if (prefs.language != AppPreferences.LANGUAGE_AUTO) {
                                    prefs.updateLanguage(AppPreferences.LANGUAGE_AUTO)
                                    activity?.recreate()
                                }
                            },
                        )
                        ChoiceButton(
                            label = stringResource(R.string.language_en_label),
                            selected = prefs.language == AppPreferences.LANGUAGE_EN,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                click()
                                if (prefs.language != AppPreferences.LANGUAGE_EN) {
                                    prefs.updateLanguage(AppPreferences.LANGUAGE_EN)
                                    activity?.recreate()
                                }
                            },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        ChoiceButton(
                            label = stringResource(R.string.language_pt_br_label),
                            selected = prefs.language == AppPreferences.LANGUAGE_PT_BR,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                click()
                                if (prefs.language != AppPreferences.LANGUAGE_PT_BR) {
                                    prefs.updateLanguage(AppPreferences.LANGUAGE_PT_BR)
                                    activity?.recreate()
                                }
                            },
                        )
                        ChoiceButton(
                            label = stringResource(R.string.language_pt_pt_label),
                            selected = prefs.language == AppPreferences.LANGUAGE_PT_PT,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                click()
                                if (prefs.language != AppPreferences.LANGUAGE_PT_PT) {
                                    prefs.updateLanguage(AppPreferences.LANGUAGE_PT_PT)
                                    activity?.recreate()
                                }
                            },
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                SettingCard {
                    SettingHeader(
                        icon = Icons.Rounded.SportsTennis,
                        title = stringResource(R.string.settings_friendly_points),
                        description = stringResource(R.string.settings_friendly_points_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        for (option in listOf(3, 5, 7)) {
                            ChoiceButton(
                                label = stringResource(R.string.friendly_points_option, option),
                                selected = prefs.friendlyPoints == option,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    click()
                                    prefs.updateFriendlyPoints(option)
                                },
                            )
                        }
                    }
                    if (prefs.friendlyPoints !in listOf(3, 5, 7)) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_friendly_points_current, prefs.friendlyPoints),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                SettingCard {
                    SettingHeader(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.settings_stats_title),
                        description = stringResource(R.string.settings_stats_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    val winRate = if (prefs.matchesPlayed > 0) {
                        prefs.matchesWon * 100 / prefs.matchesPlayed
                    } else {
                        0
                    }
                    StatRow(stringResource(R.string.stats_matches), prefs.matchesPlayed.toString())
                    StatRow(stringResource(R.string.stats_wins), prefs.matchesWon.toString())
                    StatRow(stringResource(R.string.stats_losses), prefs.matchesLost.toString())
                    StatRow(stringResource(R.string.stats_win_rate), "$winRate%")
                    StatRow(stringResource(R.string.stats_points_for), prefs.pointsFor.toString())
                    StatRow(stringResource(R.string.stats_points_against), prefs.pointsAgainst.toString())
                    StatRow(
                        stringResource(R.string.stats_levels),
                        "${prefs.wonLevels.size}/${Levels.all.size}",
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            click()
                            showResetStatsDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text(stringResource(R.string.settings_reset_stats))
                    }
                }

                Spacer(Modifier.height(12.dp))
                SettingCard {
                    SettingHeader(
                        icon = Icons.Rounded.Refresh,
                        title = stringResource(R.string.settings_reset),
                        description = stringResource(R.string.settings_reset_desc),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            click()
                            showResetDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text(stringResource(R.string.settings_reset))
                    }
                }

                Spacer(Modifier.height(12.dp))
                SettingCard {
                    SettingHeader(
                        icon = Icons.Rounded.ImportExport,
                        title = stringResource(R.string.settings_data_title),
                        description = stringResource(R.string.settings_data_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            click()
                            exportJsonLauncher.launch("cattennis-backup.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.data_export_json))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            click()
                            exportXmlLauncher.launch("cattennis-backup.xml")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.data_export_xml))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            click()
                            importLauncher.launch(
                                arrayOf(
                                    "application/json",
                                    "application/xml",
                                    "text/xml",
                                    "text/plain",
                                    "application/octet-stream",
                                ),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.data_import))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.settings_reset_confirm)) },
            text = { Text(stringResource(R.string.settings_reset_confirm_desc)) },
            confirmButton = {
                TextButton(onClick = {
                    click()
                    prefs.resetProgress()
                    showResetDialog = false
                }) {
                    Text(
                        text = stringResource(R.string.reset),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    click()
                    showResetDialog = false
                }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showResetStatsDialog) {
        AlertDialog(
            onDismissRequest = { showResetStatsDialog = false },
            title = { Text(stringResource(R.string.settings_reset_stats_confirm)) },
            text = { Text(stringResource(R.string.settings_reset_stats_confirm_desc)) },
            confirmButton = {
                TextButton(onClick = {
                    click()
                    prefs.resetStats()
                    showResetStatsDialog = false
                }) {
                    Text(
                        text = stringResource(R.string.reset),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    click()
                    showResetStatsDialog = false
                }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun SettingCard(content: @Composable () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun SettingHeader(
    icon: ImageVector,
    title: String,
    description: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChoiceButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    if (selected) {
        FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
        ) {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ToggleSettingCard(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}

private suspend fun writeBackupText(context: Context, uri: Uri, content: String): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("No output stream")
            stream.use { it.write(content.toByteArray(Charsets.UTF_8)) }
        }.isSuccess
    }

private suspend fun readBackupText(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(uri)
                ?: error("No input stream")
            stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

private fun showToast(context: Context, resId: Int) {
    Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show()
}
