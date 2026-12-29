package com.huanchengfly.tieba.post.ui.page.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassDialog
import com.huanchengfly.tieba.post.ui.miuix.HelpRow
import com.huanchengfly.tieba.post.ui.miuix.HelpSwitchRow
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ItemStyles
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.NumberPickerDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.TimePicker
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Shared MIUIX settings building blocks (§2 / §4.1 / §4.3 / §5 / §6.1 / §7.3).
 * All settings pages use solid Miuix cards (16dp radius, 16dp edge margin, 12dp card gap,
 * 56dp row min height), vertical checkmark single-choice rows, and real liquid-glass dialogs.
 */

@Composable
internal fun rememberPreferencesState(): Preferences? {
    val dataStore = LocalContext.current.dataStore
    val prefs by remember(dataStore) { dataStore.data }.collectAsState(initial = null)
    return prefs
}

@Composable
internal fun SettingsScrollColumn(
    topPadding: Dp,
    modifier: Modifier = Modifier,
    bottomExtraPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                top = topPadding,
                bottom = navBottom + DesignTokens.NoDockBottomPadding + bottomExtraPadding,
            )
            .padding(horizontal = DesignTokens.ContentPadding),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
        content = content,
    )
}

@Composable
internal fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(
            text = title,
            insideMargin = PaddingValues(
                top = DesignTokens.SettingsSectionTopPadding,
                bottom = DesignTokens.GroupTitleBottomPadding,
            ),
            trailing = trailing,
        )
        MiuixGroupCard(content = content)
    }
}

@Composable
internal fun SettingsDivider(
    horizontalPadding: Dp = DesignTokens.CardInnerPadding,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .height(DesignTokens.SettingsDividerHeight)
            .background(
                if (isDarkSurface()) Color.White.copy(alpha = 0.08f)
                else Color.Black.copy(alpha = 0.06f),
            ),
    )
}

@Composable
internal fun SettingsChevron(enabled: Boolean = true) {
    Text(
        text = "›",
        fontSize = 18.sp,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(
            alpha = if (enabled) 1f else DesignTokens.SettingsDisabledAlpha,
        ),
    )
}

@Composable
internal fun SettingsNavRow(
    title: String,
    summary: String? = null,
    help: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    endContent: @Composable () -> Unit = { SettingsChevron(enabled = enabled) },
) {
    HelpRow(
        title = title,
        summary = summary,
        help = help,
        enabled = enabled,
        onClick = onClick,
        endContent = endContent,
    )
}

@Composable
internal fun SettingsTipCard(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
) {
    MiuixGroupCard(
        modifier = modifier,
        innerPadding = PaddingValues(DesignTokens.CardInnerPadding),
    ) {
        androidx.compose.material.Text(
            text = text,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

@Composable
internal fun SettingsDangerButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MiuixGroupCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DesignTokens.PrimaryButtonHeight)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = DesignTokens.SettingsDangerRed.copy(
                    alpha = if (enabled) 1f else DesignTokens.SettingsDisabledAlpha,
                ),
            )
        }
    }
}

/**
 * Boolean switch row bound directly to DataStore without overwriting persisted values on first frame.
 */
@Composable
internal fun DataStoreSwitchRow(
    prefs: Preferences?,
    key: String,
    title: String,
    defaultChecked: Boolean = false,
    summary: String? = null,
    summaryOn: String? = null,
    summaryOff: String? = null,
    summaryProvider: (@Composable (Boolean) -> String?)? = null,
    help: String? = null,
    enabled: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    val dataStore = LocalContext.current.dataStore
    val scope = rememberCoroutineScope()
    val prefKey = remember(key) { booleanPreferencesKey(key) }
    val checked = prefs?.get(prefKey) ?: defaultChecked
    val resolvedSummary = summaryProvider?.invoke(checked)
        ?: (if (checked) summaryOn else summaryOff)
        ?: summary

    HelpSwitchRow(
        title = title,
        summary = resolvedSummary,
        help = help,
        checked = checked,
        enabled = enabled,
        onCheckedChange = { newState ->
            onCheckedChange?.invoke(newState)
            scope.launch {
                runCatching {
                    dataStore.edit { it[prefKey] = newState }
                }.onFailure {
                    Log.e("DataStoreSwitchRow", "Failed to write boolean pref $key", it)
                }
            }
        },
    )
}

/**
 * Vertical single-choice checkmark row (§4.3):
 * Min height 56dp, full row clickable, trailing primary checkmark when selected,
 * NEVER fills whole row with primary background tint.
 */
@Composable
internal fun SettingsSingleChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    horizontalPadding: Dp = DesignTokens.CardInnerPadding,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingExtra: (@Composable () -> Unit)? = null,
) {
    val contentAlpha = if (enabled) 1f else DesignTokens.SettingsDisabledAlpha
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DesignTokens.SettingsRowMinHeight)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
    ) {
        if (leadingContent != null) {
            leadingContent()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = contentAlpha),
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = stringResource(id = R.string.desc_checked),
                tint = MiuixTheme.colorScheme.primary.copy(alpha = contentAlpha),
                modifier = Modifier.size(22.dp),
            )
        }
        if (trailingExtra != null) {
            trailingExtra()
        }
    }
}

/**
 * Single-choice setting row displaying current selected label in summary and opening a real
 * liquid-glass [GlassDialog] with vertical checkmark rows (§4.3).
 */
@Composable
internal fun <T> SettingsSingleChoiceDialogRow(
    title: String,
    selectedValue: T?,
    entries: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    summaryOverride: String? = null,
    help: String? = null,
    enabled: Boolean = true,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedLabel = entries.firstOrNull { it.first == selectedValue }?.second
    val resolvedSummary = summaryOverride ?: selectedLabel

    SettingsNavRow(
        title = title,
        summary = resolvedSummary,
        help = help,
        enabled = enabled,
        onClick = { showDialog = true },
    )

    GlassDialog(
        show = showDialog,
        title = title,
        onDismiss = { showDialog = false },
        buttons = {
            TextButton(
                text = stringResource(id = R.string.button_cancel),
                onClick = { showDialog = false },
                cornerRadius = DesignTokens.DialogButtonCornerRadius,
                minHeight = DesignTokens.PrimaryButtonHeight,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            entries.forEachIndexed { index, (value, label) ->
                SettingsSingleChoiceRow(
                    title = label,
                    selected = value == selectedValue,
                    horizontalPadding = 4.dp,
                    onClick = {
                        onSelect(value)
                        showDialog = false
                    },
                )
                if (index < entries.lastIndex) {
                    SettingsDivider(horizontalPadding = 4.dp)
                }
            }
        }
    }
}

@Composable
internal fun DataStoreStringChoiceRow(
    prefs: Preferences?,
    key: String,
    title: String,
    defaultValue: String,
    entries: List<Pair<String, String>>,
    summaryOverride: String? = null,
    help: String? = null,
    enabled: Boolean = true,
    onValueChange: ((String) -> Unit)? = null,
) {
    val dataStore = LocalContext.current.dataStore
    val scope = rememberCoroutineScope()
    val prefKey = remember(key) { stringPreferencesKey(key) }
    val selected = prefs?.get(prefKey) ?: defaultValue

    SettingsSingleChoiceDialogRow(
        title = title,
        selectedValue = selected,
        entries = entries,
        summaryOverride = summaryOverride,
        help = help,
        enabled = enabled,
        onSelect = { newValue ->
            onValueChange?.invoke(newValue)
            scope.launch {
                runCatching {
                    dataStore.edit { it[prefKey] = newValue }
                }.onFailure {
                    Log.e("DataStoreStringChoiceRow", "Failed to write string pref $key", it)
                }
            }
        },
    )
}

@Composable
internal fun DataStoreIntChoiceRow(
    prefs: Preferences?,
    key: String,
    title: String,
    defaultValue: Int,
    entries: List<Pair<Int, String>>,
    summaryOverride: String? = null,
    help: String? = null,
    enabled: Boolean = true,
    onValueChange: ((Int) -> Unit)? = null,
) {
    val dataStore = LocalContext.current.dataStore
    val scope = rememberCoroutineScope()
    val prefKey = remember(key) { intPreferencesKey(key) }
    val selected = prefs?.get(prefKey) ?: defaultValue

    SettingsSingleChoiceDialogRow(
        title = title,
        selectedValue = selected,
        entries = entries,
        summaryOverride = summaryOverride,
        help = help,
        enabled = enabled,
        onSelect = { newValue ->
            onValueChange?.invoke(newValue)
            scope.launch {
                runCatching {
                    dataStore.edit { it[prefKey] = newValue }
                }.onFailure {
                    Log.e("DataStoreIntChoiceRow", "Failed to write int pref $key", it)
                }
            }
        },
    )
}

/**
 * Liquid-glass text input dialog (§5 / §7.3): fixed title, scrollable body, fixed equal-width
 * 48dp capsule Cancel / Confirm buttons.
 */
@Composable
internal fun SettingsInputDialog(
    show: Boolean,
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    message: String? = null,
    confirmText: String = stringResource(id = R.string.button_sure_default),
    cancelText: String = stringResource(id = R.string.button_cancel),
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    var textVal by remember { mutableStateOf(initialValue) }
    LaunchedEffect(show, initialValue) {
        if (show) {
            textVal = initialValue
        }
    }

    GlassDialog(
        show = show,
        title = title,
        onDismiss = onDismiss,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                TextButton(
                    text = cancelText,
                    onClick = onDismiss,
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = confirmText,
                    onClick = {
                        onConfirm(textVal)
                        onDismiss()
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        val keyboardController = LocalSoftwareKeyboardController.current
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
        ) {
            if (message != null) {
                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            OutlinedTextField(
                value = textVal,
                onValueChange = { textVal = it },
                maxLines = 1,
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    color = MiuixTheme.colorScheme.onSurface,
                ),
                shape = RoundedCornerShape(DesignTokens.concentricRadius(DesignTokens.CardCornerRadius, 4.dp)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() },
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = MiuixTheme.colorScheme.onSurface,
                    cursorColor = MiuixTheme.colorScheme.primary,
                    focusedBorderColor = MiuixTheme.colorScheme.primary,
                    unfocusedBorderColor = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.35f),
                ),
            )
            if (extraContent != null) {
                extraContent()
            }
        }
    }
}

/**
 * Liquid-glass 24h time picker dialog (§5 / §7.3) hosting the existing wheel [TimePicker].
 */
@Composable
internal fun SettingsTimePickerDialog(
    show: Boolean,
    title: String,
    currentTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var sessionId by remember { mutableIntStateOf(0) }
    var timeVal by remember { mutableStateOf(currentTime) }
    LaunchedEffect(show) {
        if (show) {
            timeVal = currentTime
            sessionId++
        }
    }

    GlassDialog(
        show = show,
        title = title,
        onDismiss = onDismiss,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                TextButton(
                    text = stringResource(id = R.string.button_cancel),
                    onClick = onDismiss,
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(id = R.string.button_sure_default),
                    onClick = {
                        onConfirm(timeVal)
                        onDismiss()
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        key(sessionId) {
            TimePicker(
                currentTime = timeVal,
                onTimeChanged = { timeVal = it },
                is24TimeFormat = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                divider = NumberPickerDivider(
                    showed = true,
                    color = MiuixTheme.colorScheme.primary.copy(alpha = 0.25f),
                ),
                itemStyles = ItemStyles(
                    defaultTextStyle = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    ),
                    selectedTextStyle = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface,
                    ),
                ),
            )
        }
    }
}
