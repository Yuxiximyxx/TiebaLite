package com.huanchengfly.tieba.post.ui.page.settings.block.blocklist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Block
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eygraber.compose.placeholder.material.placeholder
import com.google.gson.reflect.TypeToken
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FilterChip
import com.huanchengfly.tieba.post.ui.miuix.GlassToast
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.page.settings.SettingsInputDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.utils.GsonUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalFoundationApi::class)
@Destination
@Composable
fun BlockListPage(
    viewModel: BlockListViewModel = pageViewModel<BlockListUiIntent, BlockListViewModel>(
        listOf(BlockListUiIntent.Load),
    ),
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val pagerState = rememberPagerState { 2 }
    val coroutineScope = rememberCoroutineScope()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var addBlockCategory by remember { mutableStateOf(Block.CATEGORY_BLACK_LIST) }
    var showAddDialog by remember { mutableStateOf(false) }
    var isRegex by remember { mutableStateOf(false) }

    val blackList by viewModel.uiState.collectPartialAsState(
        prop1 = BlockListUiState::blackList,
        initial = emptyList(),
    )
    val whiteList by viewModel.uiState.collectPartialAsState(
        prop1 = BlockListUiState::whiteList,
        initial = emptyList(),
    )
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = BlockListUiState::isLoading,
        initial = false,
    )

    viewModel.onEvent<BlockListUiEvent.Success> { event ->
        val msg = when (event) {
            is BlockListUiEvent.Success.Add -> context.getString(R.string.toast_add_success)
            is BlockListUiEvent.Success.Delete -> context.getString(R.string.toast_delete_success)
        }
        GlassToast.show(msg, fallback = context)
    }

    val labels = listOf(
        stringResource(id = R.string.title_black_list),
        stringResource(id = R.string.title_white_list),
    )

    SubpageScaffold(
        title = stringResource(id = R.string.title_block_list),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { it },
                verticalAlignment = Alignment.Top,
            ) { position ->
                val items by remember(position, blackList, whiteList) {
                    derivedStateOf {
                        if (position == 0) blackList else whiteList
                    }
                }
                val sectionLabel = if (position == 0) {
                    "${stringResource(id = R.string.title_black_list)} · ${items.size}"
                } else {
                    "${stringResource(id = R.string.title_white_list)} · ${items.size}"
                }

                MyLazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = topPadding,
                        bottom = navBottom + DesignTokens.BlockListBottomBarClearance,
                        start = DesignTokens.ContentPadding,
                        end = DesignTokens.ContentPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
                ) {
                    // Non-sticky filter chip tab row (§4.3 / §6.10, scrolls under top bar blur band)
                    item(key = "TabChips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = DesignTokens.SettingsSectionTopPadding),
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
                        ) {
                            labels.forEachIndexed { index, label ->
                                val selected = pagerState.currentPage == index
                                FilterChip(
                                    backdrop = LocalPageBackdrop.current,
                                    selected = selected,
                                    onClick = {
                                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                                    },
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                        color = if (selected) Color.White else MiuixTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    if (isLoading && items.isEmpty()) {
                        items(4, key = { "placeholder_$it" }) {
                            BlockItemPlaceholder()
                        }
                    } else if (items.isEmpty()) {
                        item(key = "Empty") {
                            MiuixGroupCard(
                                innerPadding = PaddingValues(
                                    horizontal = DesignTokens.CardInnerPadding,
                                    vertical = 32.dp,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.title_empty),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MiuixTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "长按条目可复制或删除，点击下方按钮新增规则",
                                        fontSize = 13.sp,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "SectionTitle") {
                            SectionTitle(
                                text = sectionLabel,
                                insideMargin = PaddingValues(
                                    top = DesignTokens.SettingsSectionTopPadding,
                                    bottom = 0.dp,
                                ),
                            )
                        }
                        items(items, key = { it.id }) { item ->
                            val menuState = rememberMenuState()
                            val cardShape = RoundedCornerShape(DesignTokens.CardCornerRadius)
                            MiuixGroupCard {
                                LongClickMenu(
                                    menuState = menuState,
                                    shape = cardShape,
                                    menuContent = {
                                        DropdownMenuItem(
                                            onClick = {
                                                menuState.dismiss()
                                                val keywordsList: List<String> = runCatching {
                                                    GsonUtil.getGson().fromJson<List<String>>(
                                                        item.keywords ?: "[]",
                                                        object : TypeToken<List<String>>() {}.type,
                                                    )
                                                }.getOrDefault(emptyList())
                                                val merged = if (item.isRegex) {
                                                    keywordsList.joinToString(separator = "")
                                                } else {
                                                    keywordsList.joinToString(separator = " ")
                                                }
                                                clipboardManager.setText(AnnotatedString(merged))
                                                GlassToast.show(
                                                    context.getString(R.string.toast_copy_success),
                                                    fallback = context,
                                                )
                                            },
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.title_copy),
                                                fontSize = 15.sp,
                                                color = MiuixTheme.colorScheme.onSurface,
                                            )
                                        }
                                        DropdownMenuItem(
                                            onClick = {
                                                menuState.dismiss()
                                                viewModel.send(BlockListUiIntent.Delete(item.id))
                                            },
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.title_delete),
                                                fontSize = 15.sp,
                                                color = DesignTokens.SettingsDangerRed,
                                            )
                                        }
                                    },
                                ) {
                                    BlockItem(item = item)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom equal-width 48dp capsule buttons (§7.2 / §7.3)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = DesignTokens.ContentPadding,
                        end = DesignTokens.ContentPadding,
                        bottom = DesignTokens.DockBottomGap,
                    ),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                val addBlackPrimary = pagerState.currentPage == 0
                if (addBlackPrimary) {
                    TextButton(
                        text = stringResource(id = R.string.title_add_black),
                        onClick = {
                            addBlockCategory = Block.CATEGORY_BLACK_LIST
                            isRegex = false
                            showAddDialog = true
                        },
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        cornerRadius = DesignTokens.DialogButtonCornerRadius,
                        minHeight = DesignTokens.PrimaryButtonHeight,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(id = R.string.title_add_white),
                        onClick = {
                            addBlockCategory = Block.CATEGORY_WHITE_LIST
                            isRegex = false
                            showAddDialog = true
                        },
                        cornerRadius = DesignTokens.DialogButtonCornerRadius,
                        minHeight = DesignTokens.PrimaryButtonHeight,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    TextButton(
                        text = stringResource(id = R.string.title_add_black),
                        onClick = {
                            addBlockCategory = Block.CATEGORY_BLACK_LIST
                            isRegex = false
                            showAddDialog = true
                        },
                        cornerRadius = DesignTokens.DialogButtonCornerRadius,
                        minHeight = DesignTokens.PrimaryButtonHeight,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(id = R.string.title_add_white),
                        onClick = {
                            addBlockCategory = Block.CATEGORY_WHITE_LIST
                            isRegex = false
                            showAddDialog = true
                        },
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        cornerRadius = DesignTokens.DialogButtonCornerRadius,
                        minHeight = DesignTokens.PrimaryButtonHeight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    SettingsInputDialog(
        show = showAddDialog,
        title = if (addBlockCategory == Block.CATEGORY_WHITE_LIST) {
            stringResource(id = R.string.title_add_white)
        } else {
            stringResource(id = R.string.title_add_black)
        },
        message = stringResource(id = R.string.tip_add_block),
        initialValue = "",
        onDismiss = {
            showAddDialog = false
            isRegex = false
        },
        onConfirm = { input ->
            viewModel.send(
                BlockListUiIntent.Add(
                    category = addBlockCategory,
                    keywords = if (isRegex) listOf(input) else input.split(" "),
                    isRegex = isRegex,
                ),
            )
            isRegex = false
        },
        extraContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = DesignTokens.InlineTouchTargetMin)
                    .clickable { isRegex = !isRegex },
            ) {
                Checkbox(
                    checked = isRegex,
                    onCheckedChange = { isRegex = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MiuixTheme.colorScheme.primary,
                        uncheckedColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        checkmarkColor = Color.White,
                    ),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "作为正则表达式",
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurface,
                )
            }
        },
    )
}

@Composable
private fun BlockItemPlaceholder() {
    val placeholderColor = if (isDarkSurface()) Color(0xFF3A3A3C) else Color(0xFFE5E5EA)
    MiuixGroupCard(innerPadding = PaddingValues(DesignTokens.CardInnerPadding)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Block,
                contentDescription = null,
                modifier = Modifier
                    .size(22.dp)
                    .placeholder(visible = true, color = placeholderColor),
            )
            Spacer(modifier = Modifier.width(DesignTokens.ContentPadding))
            Text(
                text = stringResource(id = R.string.title_block_settings),
                fontSize = 15.sp,
                modifier = Modifier.placeholder(visible = true, color = placeholderColor),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlockItem(
    item: Block,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = DesignTokens.SettingsRowMinHeight)
            .padding(DesignTokens.CardInnerPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (item.type == Block.TYPE_USER) {
                Icons.Outlined.AccountCircle
            } else {
                ImageVector.vectorResource(id = R.drawable.ic_comment_new)
            },
            contentDescription = if (item.type == Block.TYPE_USER) {
                stringResource(id = R.string.block_type_user)
            } else {
                stringResource(id = R.string.block_type_keywords)
            },
            tint = if (item.isRegex) {
                MiuixTheme.colorScheme.primary
            } else {
                MiuixTheme.colorScheme.onSurfaceVariantSummary
            },
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(DesignTokens.CardGap))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (item.type == Block.TYPE_USER) {
                Text(
                    text = item.username.orEmpty(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                Text(
                    text = "UID: ${item.uid}",
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            } else {
                val keywordsList: List<String> = runCatching {
                    GsonUtil.getGson().fromJson<List<String>>(
                        item.keywords ?: "[]",
                        object : TypeToken<List<String>>() {}.type,
                    )
                }.getOrDefault(emptyList())
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = keywordsList.joinToString(" "),
                        fontSize = 16.sp,
                        color = if (item.isRegex) {
                            MiuixTheme.colorScheme.primary
                        } else {
                            MiuixTheme.colorScheme.onSurface
                        },
                        maxLines = Int.MAX_VALUE,
                        overflow = TextOverflow.Visible,
                    )
                    if (item.isRegex) {
                        val badgeRadius = DesignTokens.concentricRadius(
                            DesignTokens.CardCornerRadius,
                            8.dp,
                        )
                        Text(
                            text = "正则",
                            color = MiuixTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .background(
                                    color = MiuixTheme.colorScheme.primary.copy(alpha = 0.13f),
                                    shape = RoundedCornerShape(badgeRadius),
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
