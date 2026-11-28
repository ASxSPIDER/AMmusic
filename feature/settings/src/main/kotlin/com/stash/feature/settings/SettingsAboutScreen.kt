package com.stash.feature.settings

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import androidx.work.WorkManager
import com.stash.core.data.sync.workers.UpdateCheckWorker
import com.stash.feature.settings.components.SettingsScaffold
import com.stash.feature.settings.components.SettingsSectionLabel
import com.stash.feature.settings.components.SettingsInfoRow
import com.stash.feature.settings.components.SettingsNavRow
import com.stash.feature.settings.components.SettingsGroupCard

/**
 * Clean AMmusic About screen with the AMmusic 0.1 identity and update checker.
 * Help/diagnostics, source acknowledgements, and license/credit rows are kept
 * out of the product-facing About UI.
 */
@Composable
fun SettingsAboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.settings_about_title), onBack = onBack, modifier = modifier) {
        val context = LocalContext.current
        val installedVersion = remember(context) {
            runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull() ?: "0.1"
        }

        // The check runs in a worker, so the tap alone can't report anything.
        // Every no-update path used to return a bare success and the user was
        // left with "Checking for updates…" and silence (#377) — so watch the
        // work and say what it concluded.
        var checking by remember { mutableStateOf(false) }
        // A check that finds an update opens the update sheet (over the app, held by the scaffold).
        val updates: com.stash.feature.settings.update.UpdateAskViewModel = androidx.hilt.navigation.compose.hiltViewModel()
        LaunchedEffect(context) {
            WorkManager.getInstance(context)
                .getWorkInfosForUniqueWorkFlow(UpdateCheckWorker.UNIQUE_ONE_SHOT_NAME)
                .collect { infos ->
                    val info = infos.lastOrNull() ?: return@collect
                    if (!info.state.isFinished) return@collect
                    // Only speak for a check this screen started. A cold-start
                    // check finishing in the background must stay quiet.
                    if (!checking) return@collect
                    checking = false
                    val outcome = info.outputData.getString(UpdateCheckWorker.KEY_OUTCOME)
                    val tag = info.outputData.getString(UpdateCheckWorker.KEY_LATEST_TAG)
                    if (outcome == UpdateCheckWorker.OUTCOME_UPDATE_AVAILABLE && updates.ask()) return@collect
                    val message = when (outcome) {
                        UpdateCheckWorker.OUTCOME_UP_TO_DATE ->
                            context.getString(R.string.settings_update_on_latest, installedVersion)
                        UpdateCheckWorker.OUTCOME_UPDATE_AVAILABLE ->
                            context.getString(R.string.settings_update_available, tag ?: context.getString(R.string.settings_update_see_releases))
                        else -> context.getString(R.string.settings_update_check_failed)
                    }
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
        }

        SettingsSectionLabel(stringResource(R.string.settings_about_section))
        androidx.compose.material3.Text(
            text = stringResource(R.string.settings_about_description),
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        SettingsGroupCard(
            rows = listOf(
                { SettingsInfoRow(label = stringResource(R.string.settings_version_label), value = installedVersion) },
                {
                    SettingsNavRow(
                        title = if (checking) {
                            stringResource(R.string.settings_checking_updates)
                        } else {
                            stringResource(R.string.settings_check_updates)
                        },
                        onClick = {
                            if (!checking) {
                                checking = true
                                UpdateCheckWorker.enqueueOneTimeCheck(context, manual = true)
                                Toast.makeText(context, context.getString(R.string.settings_checking_updates_toast), Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                },
            ),
        )

    }
}

