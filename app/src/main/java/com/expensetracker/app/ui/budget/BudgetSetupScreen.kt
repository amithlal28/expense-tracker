package com.expensetracker.app.ui.budget

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.DashedAddButton
import com.expensetracker.app.ui.components.glass.GlassAlertDialog
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassChip
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassIconButton
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassSnackbarHost
import com.expensetracker.app.ui.components.glass.GlassTopBar
import com.expensetracker.app.ui.components.glass.LiquidButton
import com.expensetracker.app.ui.components.glass.LiquidProgressBar
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetSetupScreen(
    onNavigateBack: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val g = LocalGlass.current
    val reveal = rememberRevealWindow()

    // The screen leaves on success, so a "saved" snackbar would never be seen: go back at once.
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            viewModel.clearSaveSuccess()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    var showDiscardDialog by remember { mutableStateOf(false) }

    val handleBack: () -> Unit = {
        if (viewModel.hasUnsavedChanges()) {
            showDiscardDialog = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler {
        handleBack()
    }

    if (showDiscardDialog) {
        GlassAlertDialog(
            title = "Discard changes?",
            message = "Your unsaved budget edits will be lost.",
            confirmText = "Discard",
            onConfirm = {
                showDiscardDialog = false
                onNavigateBack()
            },
            onDismiss = { showDiscardDialog = false },
            dismissText = "Keep editing",
            destructive = true
        )
    }

    val totalBudget = uiState.draftTotalBudget.toDoubleOrNull() ?: 0.0
    val unallocated = viewModel.getUnallocatedAmount()
    val allocated = totalBudget - unallocated
    val isOverAllocated = unallocated < -0.01
    val totalInvalid = uiState.allocationError == "Enter a valid total budget"

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { GlassSnackbarHost(snackbarHostState) },
        topBar = {
            GlassTopBar(title = "Set up budget", onBack = handleBack)
        },
        bottomBar = {
            SetupFooter(
                totalBudget = totalBudget,
                allocated = allocated,
                unallocated = unallocated,
                isOverAllocated = isOverAllocated,
                allocationError = uiState.allocationError,
                isSaving = uiState.isSaving,
                symbol = uiState.currencySymbol,
                onSave = { viewModel.saveBudget() }
            )
        }
    ) { padding ->
        AdaptiveContent(modifier = Modifier.padding(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = GlassDims.Gutter,
                    end = GlassDims.Gutter,
                    top = 8.dp,
                    bottom = GlassDims.SectionGap
                ),
                verticalArrangement = Arrangement.spacedBy(GlassDims.CardGap)
            ) {
                // ── Total monthly budget ─────────────────────────
                item(key = "total") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggerIn(0, reveal)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Total monthly budget",
                                color = g.textSecondary,
                                style = AppType.sectionLabel
                            )
                            AmountWell(
                                value = uiState.draftTotalBudget,
                                onValueChange = { viewModel.updateDraftTotalBudget(it) },
                                symbol = uiState.currencySymbol,
                                symbolStyle = AppType.titleLg,
                                textStyle = AppType.display,
                                contentDescription = "Total monthly budget",
                                isError = totalInvalid,
                                horizontalPadding = 16.dp,
                                verticalPadding = 12.dp,
                                minHeight = 0.dp
                            )
                        }
                    }
                }

                // ── Splits header ────────────────────────────────
                item(key = "splits_header") {
                    Text(
                        "Splits",
                        color = g.textPrimary,
                        style = AppType.titleMd,
                        modifier = Modifier
                            .staggerIn(1, reveal)
                            .padding(top = GlassDims.SectionGap - GlassDims.CardGap)
                    )
                }

                // ── Split cards ──────────────────────────────────
                itemsIndexed(
                    items = uiState.draftSplits,
                    key = { _, split -> split.id }
                ) { index, draftSplit ->
                    SplitEditorCard(
                        index = index,
                        split = draftSplit,
                        categories = uiState.categories,
                        assignedElsewhere = viewModel.getAssignedCategoryIds(draftSplit.id),
                        totalBudget = totalBudget,
                        symbol = uiState.currencySymbol,
                        canRemove = uiState.draftSplits.size > 1,
                        onAmountChange = { viewModel.updateSplitAmount(draftSplit.id, it) },
                        onRemove = { viewModel.removeSplit(draftSplit.id) },
                        onToggleCategory = { viewModel.toggleCategoryInSplit(draftSplit.id, it) },
                        modifier = Modifier
                            .animateItem()
                            .staggerIn(index + 2, reveal)
                    )
                }

                // ── Add split ────────────────────────────────────
                item(key = "add_split") {
                    DashedAddButton(
                        text = "Add split",
                        onClick = { viewModel.addSplit() },
                        modifier = Modifier
                            .animateItem()
                            .staggerIn(uiState.draftSplits.size + 2, reveal),
                        height = 48.dp,
                        fillWidth = true
                    )
                }
            }
        }
    }
}

/**
 * Recessed amount input (design: black/25 well, white/15 border, radius 14; border turns primary
 * while focused, danger on a validation error).
 */
@Composable
private fun AmountWell(
    value: String,
    onValueChange: (String) -> Unit,
    symbol: String,
    symbolStyle: TextStyle,
    textStyle: TextStyle,
    contentDescription: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    horizontalPadding: Dp = 12.dp,
    verticalPadding: Dp = 0.dp,
    minHeight: Dp = 48.dp,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        when {
            isError -> g.danger
            focused -> g.primary
            else -> Color.Transparent
        },
        tween(120),
        label = "wellBorder"
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle.copy(color = g.textPrimary),
        cursorBrush = SolidColor(g.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .semantics { this.contentDescription = contentDescription },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .glass(g, shape, GlassLevel.Soft)
                    .border(1.dp, borderColor, shape)
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (horizontalPadding > 12.dp) 8.dp else 4.dp)
            ) {
                Text(symbol, color = g.textSecondary, style = symbolStyle)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text("0", color = g.textTertiary, style = textStyle)
                    }
                    inner()
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SplitEditorCard(
    index: Int,
    split: DraftSplit,
    categories: List<ExpenseCategory>,
    assignedElsewhere: Set<String>,
    totalBudget: Double,
    symbol: String,
    canRemove: Boolean,
    onAmountChange: (String) -> Unit,
    onRemove: () -> Unit,
    onToggleCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val splitAmount = split.amount.toDoubleOrNull() ?: 0.0
    val fraction = if (totalBudget > 0) (splitAmount / totalBudget).toFloat() else 0f
    val accent = categories.firstOrNull { it.id in split.selectedCategoryIds }
        ?.let { parseCategoryColor(it.colorHex, g.primary) } ?: g.primary
    val barColors = if (fraction > 1f) listOf(g.dangerSoft, g.danger)
    else listOf(accent, lerp(accent, Color.White, 0.35f))

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AmountWell(
                    value = split.amount,
                    onValueChange = onAmountChange,
                    symbol = symbol,
                    symbolStyle = AppType.bodyStrong,
                    textStyle = AppType.titleMd,
                    contentDescription = "Split ${index + 1} amount",
                    modifier = Modifier.weight(1f)
                )
                if (canRemove) {
                    GlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Remove split ${index + 1}",
                        onClick = onRemove,
                        tint = g.textSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LiquidProgressBar(fraction = fraction, colors = barColors, height = 8.dp)
                Text(
                    "${(fraction * 100).roundToInt()}% of total",
                    color = if (fraction > 1f) g.danger else g.textSecondary,
                    style = AppType.caption
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    if (category.id in assignedElsewhere) {
                        InUseChip(category)
                    } else {
                        GlassChip(
                            text = "${category.emoji} ${category.displayName}",
                            selected = category.id in split.selectedCategoryIds,
                            onClick = { onToggleCategory(category.id) },
                            tint = parseCategoryColor(category.colorHex, g.primary)
                        )
                    }
                }
            }
        }
    }
}

/** Category already used by another split (design: recessed, muted caption, not tappable). */
@Composable
private fun InUseChip(category: ExpenseCategory) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .heightIn(min = GlassDims.ChipHeight)
            .glass(g, CircleShape, GlassLevel.Soft)
            .semantics { contentDescription = "${category.displayName}, in use by another split" }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "${category.emoji} ${category.displayName} · in use",
            color = g.textSecondary,
            style = AppType.caption,
            maxLines = 1
        )
    }
}

/** Pinned footer: allocation status + Save (design: glass bar with a top hairline). */
@Composable
private fun SetupFooter(
    totalBudget: Double,
    allocated: Double,
    unallocated: Double,
    isOverAllocated: Boolean,
    allocationError: String?,
    isSaving: Boolean,
    symbol: String,
    onSave: () -> Unit,
) {
    val g = LocalGlass.current
    val lineColor by animateColorAsState(
        if (isOverAllocated) g.danger else g.divider,
        tween(120),
        label = "footerLine"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(g.sheet)
            .background(g.glassBrush)
            .drawBehind {
                drawLine(lineColor, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
            }
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = GlassDims.Gutter, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = GlassDims.MaxContentWidth - GlassDims.Gutter * 2)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isOverAllocated) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Error,
                        contentDescription = null,
                        tint = g.danger,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Over-allocated by ${DashboardViewModel.formatAmount(abs(unallocated), symbol)}",
                            color = g.danger,
                            style = AppType.labelMd
                        )
                        Text(
                            "Splits add up to more than the total budget",
                            color = g.danger,
                            style = AppType.caption
                        )
                    }
                }
            } else if (totalBudget > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Unallocated ${DashboardViewModel.formatAmount(unallocated.coerceAtLeast(0.0), symbol)}",
                        color = g.success,
                        style = AppType.labelMd,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${DashboardViewModel.formatAmount(allocated, symbol)} of ${DashboardViewModel.formatAmount(totalBudget, symbol)}",
                        color = g.textSecondary,
                        style = AppType.caption
                    )
                }
            }

            AnimatedVisibility(
                visible = allocationError != null && !isOverAllocated,
                enter = expandVertically(tween(240)) + fadeIn(tween(240)),
                exit = shrinkVertically(tween(240)) + fadeOut(tween(120))
            ) {
                Text(
                    text = allocationError.orEmpty(),
                    color = g.danger,
                    style = AppType.caption
                )
            }

            SaveButton(
                enabled = !isOverAllocated,
                loading = isSaving,
                onClick = onSave
            )
        }
    }
}

/** Primary save; disabled (over-allocated) state is a muted recessed well per the design. */
@Composable
private fun SaveButton(enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    if (enabled) {
        LiquidButton(text = "Save budget", onClick = onClick, loading = loading)
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(GlassDims.ButtonHeight)
                .glass(g, RoundedCornerShape(GlassDims.FieldRadius), GlassLevel.Soft)
                .semantics { contentDescription = "Save budget, disabled" },
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = g.textSecondary, strokeWidth = 2.5.dp)
            } else {
                Text("Save budget", color = g.textSecondary, style = AppType.labelLg)
            }
        }
    }
}
