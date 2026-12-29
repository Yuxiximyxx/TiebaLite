package com.huanchengfly.tieba.post.ui.page.settings.theme

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.github.panpf.sketch.compose.AsyncImage
import com.github.panpf.sketch.fetch.newFileUri
import com.github.panpf.sketch.fetch.newResourceUri
import com.godaddy.android.colorpicker.HsvColor
import com.godaddy.android.colorpicker.harmony.ColorHarmonyMode
import com.godaddy.android.colorpicker.harmony.HarmonyColorPicker
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.TranslucentThemeActivity
import com.huanchengfly.tieba.post.components.dialogs.CustomThemeDialog
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.ui.common.theme.compose.dynamicTonalPalette
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassDialog
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.page.settings.SettingsChevron
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.SettingsSingleChoiceRow
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.extension.toHexString
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 主题选择页（批次 C MIUIX 化）：
 * 注意：按《软件标准布局规范》§4.1，应用外观未来应统一跟随系统不做应用内主题选择；
 * 按本轮施工红线（不删功能、仅换样式），保留全部既有主题选择/动态取色/自定义颜色/透明主题功能，
 * 迁移为 SubpageScaffold + 实色分组 MiuixGroupCard + §4.3 竖排勾选单选行 + 液态玻璃弹窗。
 */
@Destination
@Composable
fun AppThemePage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val dark = isDarkSurface()
    val prefs = rememberPreferencesState()
    val themeValues = stringArrayResource(id = R.array.theme_values)
    val themeNames = stringArrayResource(id = R.array.themeNames)
    val currentTheme by remember { ThemeUtil.themeState }

    val dynamicThemeKey = remember { booleanPreferencesKey("useDynamicColorTheme") }
    val toolbarPrimaryColorKey = remember { booleanPreferencesKey(ThemeUtil.KEY_CUSTOM_TOOLBAR_PRIMARY_COLOR) }
    val statusBarFontDarkKey = remember { booleanPreferencesKey(ThemeUtil.KEY_CUSTOM_STATUS_BAR_FONT_DARK) }

    val isDynamicTheme = prefs?.get(dynamicThemeKey) ?: false
    val persistedToolbarPrimaryColor = prefs?.get(toolbarPrimaryColorKey) ?: false
    val persistedStatusBarFontDark = prefs?.get(statusBarFontDarkKey) ?: false

    var showCustomColorDialog by remember { mutableStateOf(false) }
    var customPrimaryColor by remember {
        mutableStateOf(
            Color(
                App.ThemeDelegate.getColorByAttr(
                    context,
                    R.attr.colorPrimary,
                    ThemeUtil.THEME_CUSTOM,
                ),
            ),
        )
    }
    var customToolbarPrimaryColor by remember { mutableStateOf(persistedToolbarPrimaryColor) }
    var customStatusBarFontDark by remember { mutableStateOf(persistedStatusBarFontDark) }

    LaunchedEffect(showCustomColorDialog) {
        if (showCustomColorDialog) {
            customPrimaryColor = Color(
                App.ThemeDelegate.getColorByAttr(
                    context,
                    R.attr.colorPrimary,
                    ThemeUtil.THEME_CUSTOM,
                ),
            )
            customToolbarPrimaryColor = persistedToolbarPrimaryColor
            customStatusBarFontDark = persistedStatusBarFontDark
        }
    }

    val allThemes = remember(themeValues, themeNames) {
        themeValues.indices.map { index -> themeValues[index] to themeNames[index] }
    }
    val lightThemes = remember(allThemes) {
        allThemes.filterNot { (value, _) -> ThemeUtil.isNightMode(value) }
    }
    val darkThemes = remember(allThemes) {
        allThemes.filter { (value, _) -> ThemeUtil.isNightMode(value) }
    }
    val swatchBorderColor = DesignTokens.cardBorder(dark)

    SubpageScaffold(
        title = stringResource(id = R.string.title_theme),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 个性化主题 ──────────────────────────────────────────────────────
            SettingsGroup(title = "个性化主题") {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val tonalPalette = remember { dynamicTonalPalette(context) }
                    SettingsSingleChoiceRow(
                        title = stringResource(id = R.string.title_dynamic_theme),
                        selected = isDynamicTheme,
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(DesignTokens.ThemeSwatchSize)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.sweepGradient(
                                            colors = listOf(
                                                tonalPalette.primary50,
                                                tonalPalette.secondary50,
                                                tonalPalette.tertiary50,
                                                tonalPalette.primary50,
                                            ),
                                        ),
                                    )
                                    .border(0.5.dp, swatchBorderColor, CircleShape),
                            )
                        },
                        onClick = { ThemeUtil.setUseDynamicTheme(true) },
                    )
                    SettingsDivider()
                }

                SettingsSingleChoiceRow(
                    title = stringResource(id = R.string.title_custom_color),
                    subtitle = customPrimaryColor.toHexString(),
                    selected = !isDynamicTheme && currentTheme == ThemeUtil.THEME_CUSTOM,
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(DesignTokens.ThemeSwatchSize)
                                .clip(CircleShape)
                                .background(customPrimaryColor)
                                .border(0.5.dp, swatchBorderColor, CircleShape),
                        )
                    },
                    trailingExtra = { SettingsChevron() },
                    onClick = { showCustomColorDialog = true },
                )
                SettingsDivider()

                val previewImageUri = if (context.appPreferences.translucentThemeBackgroundPath != null) {
                    newFileUri(context.appPreferences.translucentThemeBackgroundPath!!)
                } else {
                    newResourceUri(R.drawable.user_header)
                }
                SettingsSingleChoiceRow(
                    title = stringResource(id = R.string.title_theme_translucent),
                    selected = ThemeUtil.isTranslucentTheme(currentTheme),
                    leadingContent = {
                        AsyncImage(
                            imageUri = previewImageUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(DesignTokens.ThemeSwatchSize)
                                .clip(CircleShape)
                                .border(0.5.dp, swatchBorderColor, CircleShape),
                        )
                    },
                    trailingExtra = { SettingsChevron() },
                    onClick = { context.goToActivity<TranslucentThemeActivity>() },
                )
            }

            // ── 浅色主题（§4.3 竖排勾选单选） ───────────────────────────────────
            if (lightThemes.isNotEmpty()) {
                SettingsGroup(title = "浅色主题") {
                    lightThemes.forEachIndexed { index, (item, name) ->
                        val primaryColor = remember(item) {
                            Color(
                                App.ThemeDelegate.getColorByAttr(
                                    context,
                                    R.attr.colorNewPrimary,
                                    item,
                                ),
                            )
                        }
                        val accentColor = remember(item) {
                            Color(
                                App.ThemeDelegate.getColorByAttr(
                                    context,
                                    R.attr.colorAccent,
                                    item,
                                ),
                            )
                        }
                        ThemeChoiceRow(
                            themeName = name,
                            isNight = false,
                            primaryColor = primaryColor,
                            accentColor = accentColor,
                            contentColor = Color.White,
                            borderColor = swatchBorderColor,
                            selected = !isDynamicTheme && currentTheme == item,
                            onClick = {
                                ThemeUtil.switchTheme(item)
                                ThemeUtil.setUseDynamicTheme(false)
                            },
                        )
                        if (index < lightThemes.lastIndex) {
                            SettingsDivider()
                        }
                    }
                }
            }

            // ── 深色主题（§4.3 竖排勾选单选） ───────────────────────────────────
            if (darkThemes.isNotEmpty()) {
                SettingsGroup(title = "深色主题") {
                    darkThemes.forEachIndexed { index, (item, name) ->
                        val backgroundColor = remember(item) {
                            Color(
                                App.ThemeDelegate.getColorByAttr(
                                    context,
                                    R.attr.colorBackground,
                                    item,
                                ),
                            )
                        }
                        val onBackgroundColor = remember(item) {
                            Color(
                                App.ThemeDelegate.getColorByAttr(
                                    context,
                                    R.attr.colorText,
                                    item,
                                ),
                            )
                        }
                        ThemeChoiceRow(
                            themeName = name,
                            isNight = true,
                            primaryColor = backgroundColor,
                            accentColor = backgroundColor,
                            contentColor = onBackgroundColor,
                            borderColor = swatchBorderColor,
                            selected = !isDynamicTheme && currentTheme == item,
                            onClick = {
                                ThemeUtil.switchTheme(item)
                                ThemeUtil.setUseDynamicTheme(false)
                            },
                        )
                        if (index < darkThemes.lastIndex) {
                            SettingsDivider()
                        }
                    }
                }
            }
        }
    }

    val resetCustomColor: () -> Unit = {
        customPrimaryColor = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorPrimary,
                ThemeUtil.THEME_CUSTOM,
            ),
        )
        showCustomColorDialog = false
    }

    GlassDialog(
        show = showCustomColorDialog,
        title = stringResource(id = R.string.title_custom_theme),
        onDismiss = resetCustomColor,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                TextButton(
                    text = stringResource(id = R.string.button_cancel),
                    onClick = resetCustomColor,
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(id = R.string.button_finish),
                    onClick = {
                        val resolvedStatusBarFontDark = customStatusBarFontDark || !customToolbarPrimaryColor
                        customStatusBarFontDark = resolvedStatusBarFontDark
                        context.appPreferences.customPrimaryColor =
                            CustomThemeDialog.toString(customPrimaryColor.toArgb())
                        context.appPreferences.toolbarPrimaryColor = customToolbarPrimaryColor
                        context.appPreferences.customStatusBarFontDark = resolvedStatusBarFontDark
                        ThemeUtil.setUseDynamicTheme(false)
                        ThemeUtil.switchTheme(ThemeUtil.THEME_CUSTOM)
                        showCustomColorDialog = false
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    cornerRadius = DesignTokens.DialogButtonCornerRadius,
                    minHeight = DesignTokens.PrimaryButtonHeight,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        var useInput by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
        ) {
            AnimatedContent(
                targetState = useInput,
                label = "CustomThemeColorInputMode",
                modifier = Modifier
                    .wrapContentHeight()
                    .animateContentSize(),
            ) { input ->
                if (input) {
                    var inputHexColor by remember { mutableStateOf(customPrimaryColor.toHexString()) }
                    val hexRegex = remember { "^#([0-9a-fA-F]{6})$".toRegex() }
                    val partialHexRegex = remember { "^#([0-9a-fA-F]{0,6})$".toRegex() }
                    val lastValidColor by produceState(
                        initialValue = customPrimaryColor,
                        inputHexColor,
                    ) {
                        if (hexRegex.matches(inputHexColor)) {
                            value = Color(inputHexColor.toColorInt())
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Spacer(
                            modifier = Modifier
                                .size(DesignTokens.CompactFloatSize)
                                .clip(CircleShape)
                                .background(lastValidColor)
                                .border(0.5.dp, swatchBorderColor, CircleShape),
                        )
                        OutlinedTextField(
                            value = inputHexColor,
                            onValueChange = {
                                if (partialHexRegex.matches(it)) {
                                    inputHexColor = it
                                }
                            },
                            maxLines = 1,
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = MiuixTheme.colorScheme.onSurface,
                            ),
                            shape = RoundedCornerShape(
                                DesignTokens.concentricRadius(DesignTokens.CardCornerRadius, 4.dp),
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                textColor = MiuixTheme.colorScheme.onSurface,
                                cursorColor = MiuixTheme.colorScheme.primary,
                                focusedBorderColor = MiuixTheme.colorScheme.primary,
                                unfocusedBorderColor = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.35f),
                            ),
                        )
                        IconButton(
                            onClick = {
                                customPrimaryColor = lastValidColor
                                useInput = false
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(id = R.string.button_sure_default),
                                tint = MiuixTheme.colorScheme.primary,
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        HarmonyColorPicker(
                            harmonyMode = ColorHarmonyMode.ANALOGOUS,
                            color = HsvColor.from(customPrimaryColor),
                            onColorChanged = { customPrimaryColor = it.toColor() },
                            modifier = Modifier.sizeIn(maxWidth = 300.dp, maxHeight = 300.dp),
                        )

                        IconButton(
                            onClick = { useInput = true },
                            modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BorderColor,
                                contentDescription = stringResource(id = R.string.desc_input_color),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = DesignTokens.InlineTouchTargetMin)
                    .clickable { customToolbarPrimaryColor = !customToolbarPrimaryColor },
            ) {
                Checkbox(
                    checked = customToolbarPrimaryColor,
                    onCheckedChange = { customToolbarPrimaryColor = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MiuixTheme.colorScheme.primary,
                        uncheckedColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        checkmarkColor = Color.White,
                    ),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(id = R.string.tip_toolbar_primary_color),
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurface,
                )
            }

            if (customToolbarPrimaryColor) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = DesignTokens.InlineTouchTargetMin)
                        .clickable { customStatusBarFontDark = !customStatusBarFontDark },
                ) {
                    Checkbox(
                        checked = customStatusBarFontDark,
                        onCheckedChange = { customStatusBarFontDark = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MiuixTheme.colorScheme.primary,
                            uncheckedColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            checkmarkColor = Color.White,
                        ),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.tip_status_bar_font),
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeChoiceRow(
    themeName: String,
    isNight: Boolean,
    primaryColor: Color,
    accentColor: Color,
    contentColor: Color,
    borderColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    SettingsSingleChoiceRow(
        title = themeName,
        selected = selected,
        onClick = onClick,
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(DesignTokens.ThemeSwatchSize)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            listOf(primaryColor, accentColor),
                        ),
                    )
                    .border(0.5.dp, borderColor, CircleShape)
                    .padding(9.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isNight) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = stringResource(id = R.string.desc_night_theme),
                        tint = contentColor,
                    )
                }
            }
        },
    )
}
