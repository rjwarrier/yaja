package com.mj.yaja.ui.screens

import android.util.Log
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.mj.yaja.ui.components.ScreenTitle
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.expressivePressMotion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mj.yaja.BuildConfig
import com.mj.yaja.BuildInfo
import com.mj.yaja.R
import com.mj.yaja.ui.theme.BodoniModaFamily
import com.mj.yaja.ui.widget.HeatmapWidgetProvider
import com.mj.yaja.ui.widget.QuickCaptureWidgetProvider
import com.mj.yaja.ui.widget.QuickTodoWidgetProvider
import com.mj.yaja.ui.widget.TodoListWidgetProvider

@Composable
fun AboutSection(
    onNavigateToHelp: () -> Unit,
    onNavigateToAppLog: () -> Unit,
    onNavigateToShare: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    SettingsGroupHeading(stringResource(R.string.nav_help))
    SettingsConnectedGroup {
        SettingsActionRow(stringResource(R.string.settings_help_card_title),
            stringResource(R.string.settings_help_subtitle), onNavigateToHelp)
        SettingsActionRow(stringResource(R.string.settings_app_log_title),
            stringResource(R.string.settings_app_log_subtitle), onNavigateToAppLog)
        SettingsActionRow(stringResource(R.string.settings_website_title),
            stringResource(R.string.settings_website_subtitle),
            onClick = { uriHandler.openUri("https://ranjithj.in/yaja/") })
    }
    Spacer(Modifier.height(24.dp))

    HelpAboutBrandFooter(uriHandler = uriHandler, onShare = onNavigateToShare)
    Spacer(modifier = Modifier.height(12.dp))

    OtherAppsCard(uriHandler = uriHandler)
    Spacer(modifier = Modifier.height(12.dp))

    GitHubAndShareRow(uriHandler = uriHandler, onShare = onNavigateToShare)
    Spacer(modifier = Modifier.height(32.dp))
}

@Composable
private fun HelpAboutBrandFooter(
    uriHandler: androidx.compose.ui.platform.UriHandler,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.rj_logo),
                    contentDescription = stringResource(R.string.help_cd_rj_logo),
                    modifier = Modifier
                        .size(80.dp)
                        .padding(14.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "yaja",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = BodoniModaFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.help_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(
                R.string.help_version_prefix,
                BuildConfig.VERSION_NAME,
                "${BuildConfig.VERSION_CODE}.${BuildInfo.BUILD_DATE}"
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(top = 8.dp)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    CircleShape
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.help_from_labs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.help_made_in),
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Shop,
                label = stringResource(R.string.help_footer_play_store),
                onClick = {
                    uriHandler.openUri("https://play.google.com/store/apps/details?id=com.mj.yaja")
                }
            )
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Language,
                label = stringResource(R.string.help_footer_website),
                onClick = {
                    uriHandler.openUri("https://ranjithj.in/yaja/")
                }
            )
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.help_footer_share),
                onClick = onShare
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Code,
                label = stringResource(R.string.help_footer_github),
                onClick = {
                    uriHandler.openUri("https://github.com/rjwarrier/yaja/tree/feature/ui-improvements-and-fixes")
                }
            )
            val clipboardManager = LocalClipboardManager.current
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Rounded.Chat,
                label = stringResource(R.string.help_footer_discord),
                onClick = {
                    clipboardManager.setText(AnnotatedString("medvl_jedi"))
                    Toast.makeText(context, context.getString(R.string.help_discord_copied), Toast.LENGTH_SHORT).show()
                }
            )
            HelpFooterActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Forum,
                label = stringResource(R.string.help_footer_reddit),
                onClick = {
                    uriHandler.openUri("https://www.reddit.com/r/yaja_journal/")
                }
            )
        }
    }
}

private data class OtherApp(val name: String, val tagline: String, val url: String)

private val otherApps = listOf(
    OtherApp(
        name = "Assetrack",
        tagline = "Track your assets",
        url = "https://play.google.com/store/apps/details?id=com.mj.assetrack"
    ),
    OtherApp(
        name = "Ultra",
        tagline = "Smart reminders",
        url = "https://play.google.com/store/apps/details?id=com.ultra.reminders"
    ),
    OtherApp(
        name = "Yata",
        tagline = "Local to-do app",
        url = "https://github.com/rjwarrier/yata/releases"
    )
)

@Composable
private fun OtherAppsCard(uriHandler: androidx.compose.ui.platform.UriHandler) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_other_apps_title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                otherApps.forEach { app ->
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { uriHandler.openUri(app.url) },
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        interactionSource = interaction,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .expressivePressMotion(interaction, pressedScale = 0.96f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = app.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val YAJA_GITHUB_URL = "https://github.com/rjwarrier/yaja"

@Composable
private fun GitHubAndShareRow(
    uriHandler: androidx.compose.ui.platform.UriHandler,
    onShare: () -> Unit
) {
    val shareTitle = stringResource(R.string.nav_share_yaja)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val interactionGitHub = remember { MutableInteractionSource() }
        OutlinedButton(
            onClick = { uriHandler.openUri(YAJA_GITHUB_URL) },
            interactionSource = interactionGitHub,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .expressivePressMotion(interactionGitHub, pressedScale = 0.96f)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.settings_github_title),
                style = MaterialTheme.typography.labelLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        val interactionShare = remember { MutableInteractionSource() }
        OutlinedButton(
            onClick = onShare,
            interactionSource = interactionShare,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .expressivePressMotion(interactionShare, pressedScale = 0.96f)
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = shareTitle,
                style = MaterialTheme.typography.labelLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun TaskerIntegrationSection(
    onNavigateToTaskerIntegration: () -> Unit,
    onNavigateToShortcodes: () -> Unit,
    showHeader: Boolean = true
) {
    if (showHeader) {
        SettingsSectionHeader(icon = Icons.Rounded.Settings, title = stringResource(R.string.settings_advanced_integrations_title))
    } else {
        Spacer(modifier = Modifier.height(24.dp))
    }
    SettingsConnectedGroup {
        SettingsActionRow(stringResource(R.string.settings_tasker_integration_title),
            stringResource(R.string.settings_tasker_integration_subtitle), onNavigateToTaskerIntegration)
        SettingsActionRow(stringResource(R.string.nav_shortcodes),
            stringResource(R.string.settings_shortcodes_subtitle), onNavigateToShortcodes)
    }
    Spacer(Modifier.height(32.dp))
}

@Composable
fun SecuritySection(
    isPinEnabled: Boolean,
    onEnablePin: () -> Unit,
    onDisablePin: () -> Unit,
    onChangePin: () -> Unit,
    isBiometricEnabled: Boolean,
    onEnableBiometric: () -> Unit,
    onDisableBiometric: () -> Unit,
    autoLockTimeoutMinutes: Int,
    onAutoLockTimeoutChange: (Int) -> Unit,
    hideTextModeEnabled: Boolean,
    onHideTextModeEnabledChange: (Boolean) -> Unit,
    onNavigateToPrivacyDashboard: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    SettingsGroupHeading(stringResource(R.string.settings_group_lock))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_pin_lock_title),
            subtitle = stringResource(if (isPinEnabled) R.string.settings_app_locked else R.string.settings_app_unlocked),
            checked = isPinEnabled,
            onCheckedChange = { if (it) onEnablePin() else onDisablePin() }
        )
        if (isPinEnabled) {
            SettingsActionRow(stringResource(R.string.settings_change_pin), onClick = onChangePin)
            PreferencesSwitchRow(
                title = stringResource(R.string.settings_biometric_unlock_title),
                subtitle = stringResource(if (isBiometricEnabled) R.string.settings_biometric_enabled_desc else R.string.settings_biometric_disabled_desc),
                checked = isBiometricEnabled,
                onCheckedChange = { enabled ->
                    try { if (enabled) onEnableBiometric() else onDisableBiometric() }
                    catch (e: Exception) { Log.e("SettingsScreen", "Failed to toggle biometric", e) }
                }
            )
            SettingsSliderRow(
                title = stringResource(R.string.settings_autolock_timeout_title),
                summary = stringResource(R.string.settings_autolock_timeout_title),
                value = autoLockTimeoutMinutes.toFloat(), range = 1f..30f, steps = 28,
                onSave = { onAutoLockTimeoutChange(it.toInt()) },
                format = { context.resources.getQuantityString(R.plurals.settings_autolock_minutes, it.toInt(), it.toInt()) }
            )
        }
    }
    SettingsGroupHeading(stringResource(R.string.settings_group_text_privacy))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_hide_text_mode_title),
            subtitle = stringResource(R.string.settings_hide_text_mode_subtitle),
            checked = hideTextModeEnabled, onCheckedChange = onHideTextModeEnabledChange
        )
        SettingsActionRow(stringResource(R.string.settings_privacy_dashboard_title), onClick = onNavigateToPrivacyDashboard)
    }
    Text(stringResource(R.string.settings_pin_lock_disclaimer),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp))
    Spacer(Modifier.height(16.dp))
}

/** What the separate Nerd Widgets app may read for its home-screen widgets. */
@Composable
fun NerdWidgetsSection(
    shared: Boolean,
    onSharedChange: (Boolean) -> Unit,
    titlesWhileLocked: Boolean,
    onTitlesWhileLockedChange: (Boolean) -> Unit
) {
    // An app's name, so not translated.
    SettingsGroupHeading("Nerd Widgets")
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_nerd_widgets_share_title),
            subtitle = stringResource(R.string.settings_nerd_widgets_share_subtitle),
            checked = shared, onCheckedChange = onSharedChange
        )
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_nerd_widgets_titles_title),
            subtitle = stringResource(R.string.settings_nerd_widgets_titles_subtitle),
            checked = titlesWhileLocked, onCheckedChange = onTitlesWhileLockedChange
        )
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
fun PrivacySecurityEntrySection(onNavigateToPrivacySecurity: () -> Unit) {
    SettingsDestinationEntry(
        icon = Icons.Rounded.Lock,
        title = stringResource(R.string.settings_privacy_security_title),
        subtitle = stringResource(R.string.settings_privacy_security_subtitle),
        onClick = onNavigateToPrivacySecurity
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DataPrivacyDashboardScreen(
    isPinEnabled: Boolean,
    isBiometricEnabled: Boolean,
    autoLockTimeoutMinutes: Int,
    hideTextModeEnabled: Boolean,
    storageLocationText: String,
    formattedBackupDate: String,
    backupReminderDays: Int,
    allowTaskerAccess: Boolean,
    allowTaskerEvents: Boolean,
    includeEntryTextInTaskerEvents: Boolean,
    onEnableHideTextMode: () -> Unit,
    onDisableTaskerTextSharing: () -> Unit,
    onNavigateToTaskerIntegration: () -> Unit,
    onNavigateToPinSetup: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val appWidgetManager = remember(context) { AppWidgetManager.getInstance(context) }
    val quickCaptureCount = remember(appWidgetManager, context) {
        appWidgetManager.getAppWidgetIds(
            ComponentName(context, QuickCaptureWidgetProvider::class.java)
        ).size
    }
    val quickTodoCount = remember(appWidgetManager, context) {
        appWidgetManager.getAppWidgetIds(
            ComponentName(context, QuickTodoWidgetProvider::class.java)
        ).size
    }
    val heatmapCount = remember(appWidgetManager, context) {
        appWidgetManager.getAppWidgetIds(
            ComponentName(context, HeatmapWidgetProvider::class.java)
        ).size
    }
    val todoListCount = remember(appWidgetManager, context) {
        appWidgetManager.getAppWidgetIds(
            ComponentName(context, TodoListWidgetProvider::class.java)
        ).size
    }
    val totalWidgets = quickCaptureCount + quickTodoCount + heatmapCount + todoListCount
    val riskScore =
        (if (isPinEnabled) 0 else 2) +
            (if (hideTextModeEnabled) 0 else 1) +
            (if (includeEntryTextInTaskerEvents) 2 else 0) +
            (if (allowTaskerAccess || allowTaskerEvents) 1 else 0) +
            (if (totalWidgets > 0) 1 else 0)
    val riskLabel =
        when {
            riskScore >= 5 -> stringResource(R.string.settings_privacy_risk_high)
            riskScore >= 3 -> stringResource(R.string.settings_privacy_risk_medium)
            else -> stringResource(R.string.settings_privacy_risk_low)
        }
    val riskSummary =
        when {
            riskScore >= 5 -> stringResource(R.string.settings_privacy_risk_high_summary)
            riskScore >= 3 -> stringResource(R.string.settings_privacy_risk_medium_summary)
            else -> stringResource(R.string.settings_privacy_risk_low_summary)
        }
    val recommendations = buildList {
        if (!isPinEnabled) add(stringResource(R.string.settings_privacy_recommend_pin))
        if (!hideTextModeEnabled) add(stringResource(R.string.settings_privacy_recommend_hide))
        if (includeEntryTextInTaskerEvents) {
            add(stringResource(R.string.settings_privacy_recommend_tasker_text))
        }
        if (totalWidgets > 0) {
            add(stringResource(R.string.settings_privacy_recommend_widgets))
        }
    }

    androidx.compose.material3.Scaffold(
        topBar = {
            androidx.compose.material3.CenterAlignedTopAppBar(
                title = { ScreenTitle(stringResource(R.string.settings_privacy_dashboard_title)) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text(stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsSectionHeader(
                icon = Icons.Rounded.Shield,
                title = stringResource(R.string.settings_privacy_dashboard_overview)
            )

            PrivacyHeroCard(
                riskLabel = riskLabel,
                riskSummary = riskSummary
            )

            DashboardSectionTitle(stringResource(R.string.settings_privacy_surfaces_title))
            PrivacySurfaceRow(
                icon = Icons.Rounded.Lock,
                title = stringResource(R.string.settings_privacy_surface_local_title),
                summary = stringResource(R.string.settings_privacy_surface_local_summary),
                stateLabel = stringResource(R.string.settings_privacy_state_default)
            )
            PrivacySurfaceRow(
                icon = Icons.Rounded.Share,
                title = stringResource(R.string.settings_privacy_share_title),
                summary = stringResource(R.string.settings_privacy_share_summary),
                stateLabel = stringResource(R.string.settings_privacy_state_manual)
            )
            PrivacySurfaceRow(
                icon = Icons.Rounded.Settings,
                title = stringResource(R.string.settings_privacy_tasker_title),
                summary = stringResource(
                    R.string.settings_privacy_tasker_summary,
                    if (allowTaskerAccess) stringResource(R.string.settings_privacy_state_on) else stringResource(R.string.settings_privacy_state_off),
                    if (allowTaskerEvents) stringResource(R.string.settings_privacy_state_on) else stringResource(R.string.settings_privacy_state_off),
                    if (includeEntryTextInTaskerEvents) stringResource(R.string.settings_privacy_state_yes) else stringResource(R.string.settings_privacy_state_no)
                ),
                stateLabel =
                    if (allowTaskerAccess || allowTaskerEvents) {
                        stringResource(R.string.settings_privacy_state_active)
                    } else {
                        stringResource(R.string.settings_privacy_state_off)
                    }
            )
            PrivacySurfaceRow(
                icon = Icons.Rounded.GridView,
                title = stringResource(R.string.settings_privacy_widgets_title),
                summary = stringResource(
                    R.string.settings_privacy_widgets_summary,
                    totalWidgets,
                    quickCaptureCount,
                    quickTodoCount,
                    heatmapCount,
                    todoListCount
                ),
                stateLabel =
                    if (totalWidgets > 0) {
                        stringResource(R.string.settings_privacy_state_visible)
                    } else {
                        stringResource(R.string.settings_privacy_state_none)
                    }
            )

            DashboardSectionTitle(stringResource(R.string.settings_privacy_storage_backup_title))
            PrivacyStatusCard(
                icon = Icons.Rounded.Storage,
                title = stringResource(R.string.settings_privacy_storage_title),
                summary = storageLocationText
            )
            PrivacyStatusCard(
                icon = Icons.Rounded.Archive,
                title = stringResource(R.string.settings_privacy_backup_title),
                summary = stringResource(
                    R.string.settings_privacy_backup_summary,
                    formattedBackupDate,
                    backupReminderDays
                )
            )

            DashboardSectionTitle(stringResource(R.string.settings_privacy_controls_title))
            PrivacyStatusCard(
                icon = Icons.Rounded.Security,
                title = stringResource(R.string.settings_privacy_lock_title),
                summary = stringResource(
                    R.string.settings_privacy_lock_summary,
                    if (isPinEnabled) stringResource(R.string.settings_privacy_state_on) else stringResource(R.string.settings_privacy_state_off),
                    if (isBiometricEnabled) stringResource(R.string.settings_privacy_state_on) else stringResource(R.string.settings_privacy_state_off),
                    autoLockTimeoutMinutes
                )
            )
            PrivacyStatusCard(
                icon = Icons.Rounded.VisibilityOff,
                title = stringResource(R.string.settings_privacy_hide_mode_title),
                summary = if (hideTextModeEnabled) {
                    stringResource(R.string.settings_privacy_hide_mode_on)
                } else {
                    stringResource(R.string.settings_privacy_hide_mode_off)
                }
            )

            if (recommendations.isNotEmpty()) {
                DashboardSectionTitle(stringResource(R.string.settings_privacy_recommendations_title))
                SettingsConnectedGroup {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        recommendations.forEach { recommendation ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = recommendation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            DashboardSectionTitle(stringResource(R.string.settings_privacy_quick_actions_title))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isPinEnabled) {
                    QuickActionChip(
                        icon = Icons.Rounded.Lock,
                        label = stringResource(R.string.settings_privacy_action_set_pin),
                        onClick = onNavigateToPinSetup
                    )
                }
                if (!hideTextModeEnabled) {
                    QuickActionChip(
                        icon = Icons.Rounded.VisibilityOff,
                        label = stringResource(R.string.settings_privacy_action_enable_hide),
                        onClick = onEnableHideTextMode
                    )
                }
                if (includeEntryTextInTaskerEvents) {
                    QuickActionChip(
                        icon = Icons.Rounded.Settings,
                        label = stringResource(R.string.settings_privacy_action_disable_tasker_text),
                        onClick = onDisableTaskerTextSharing
                    )
                }
                QuickActionChip(
                    icon = Icons.Rounded.NorthEast,
                    label = stringResource(R.string.settings_privacy_action_open_tasker),
                    onClick = onNavigateToTaskerIntegration
                )
            }
        }
    }
}

@Composable
private fun PrivacyStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    summary: String
) {
    SettingsConnectedGroup {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyHeroCard(
    riskLabel: String,
    riskSummary: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.28f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_privacy_exposure_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
                Text(
                    text = riskSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            FilterChip(
                selected = true,
                onClick = {},
                label = { Text(riskLabel) }
            )
        }
    }
}

@Composable
private fun DashboardSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 2.dp, top = 8.dp)
    )
}

@Composable
private fun PrivacySurfaceRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    summary: String,
    stateLabel: String
) {
    SettingsConnectedGroup {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AssistChip(
                onClick = {},
                label = { Text(stateLabel) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    )
}
