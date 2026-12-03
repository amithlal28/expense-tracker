package com.expensetracker.app.ui.budget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.AnimatedAmountText
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassTopBar
import com.expensetracker.app.ui.components.glass.GradientRing
import com.expensetracker.app.ui.components.glass.LiquidProgressBar
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.GlassColors
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun BudgetDetailsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val g = LocalGlass.current
    val hasBudget = !uiState.isLoading && uiState.budget != null

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GlassTopBar(
                title = "Budget",
                onBack = onNavigateBack,
                actions = { if (hasBudget) EditAction(onClick = onNavigateToEdit) }
            )
        }
    ) { padding ->
        AdaptiveContent {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = g.primary, strokeWidth = 3.dp)
                    }
                }

                uiState.budget == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .navigationBarsPadding()
                            .padding(horizontal = GlassDims.Gutter),
                        contentAlignment = Alignment.Center
                    ) {
                        BudgetEmptyCard(
                            onSetUp = onNavigateToEdit,
                            modifier = Modifier.staggerIn(0)
                        )
                    }
                }

                else -> BudgetDetailsContent(
                    uiState = uiState,
                    topPadding = padding.calculateTopPadding()
                )
            }
        }
    }
}

/** Header action (design: h40, radius 14, primary-container fill, label-lg). 44dp touch target. */
@Composable
private fun EditAction(onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    Box(
        modifier = Modifier
            .heightIn(min = GlassDims.IconButton)
            .clip(shape)
            .bounceClick(pressedScale = 0.96f, onClickLabel = "Edit budget", onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(shape)
                .background(g.primaryContainer)
                .border(1.dp, g.softBorder, shape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Edit", color = g.textPrimary, style = AppType.labelLg)
        }
    }
}

/** Empty state (design budget-empty): icon circle, title, body, solid primary action. */
@Composable
private fun BudgetEmptyCard(onSetUp: () -> Unit, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = GlassDims.CardPadding, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .glass(g, CircleShape, GlassLevel.Soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = g.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.widthIn(max = 260.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("No budget yet", color = g.textPrimary, style = AppType.titleMd, textAlign = TextAlign.Center)
                Text(
                    "Set a monthly budget to see what's left to spend",
                    color = g.textSecondary,
                    style = AppType.body,
                    textAlign = TextAlign.Center
                )
            }
            val shape = RoundedCornerShape(GlassDims.FieldRadius)
            Box(
                modifier = Modifier
                    .height(GlassDims.ButtonHeight)
                    .clip(shape)
                    .background(g.primary)
                    .bounceClick(pressedScale = 0.96f, onClick = onSetUp)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Set up budget", color = g.onPrimary, style = AppType.labelLg)
            }
        }
    }
}

/** Two-stop gradient from a category colour to a lighter shade of it (design: from-cat to -300). */
private fun categoryBarColors(color: Color): List<Color> = listOf(color, lerp(color, Color.White, 0.35f))

private fun splitAccent(g: GlassColors, categories: List<ExpenseCategory>): Color =
    categories.firstOrNull()?.let { parseCategoryColor(it.colorHex, g.textSecondary) } ?: g.textSecondary

@Composable
private fun BudgetDetailsContent(
    uiState: BudgetUiState,
    topPadding: androidx.compose.ui.unit.Dp
) {
    val reveal = rememberRevealWindow()
    val symbol = uiState.currencySymbol
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topPadding),
        contentPadding = PaddingValues(
            start = GlassDims.Gutter,
            end = GlassDims.Gutter,
            top = 8.dp,
            bottom = navBottom + 32.dp
        ),
        verticalArrangement = Arrangement.spacedBy(GlassDims.CardGap)
    ) {
        item(key = "hero") {
            HeroCard(
                uiState = uiState,
                modifier = Modifier
                    .fillMaxWidth()
                    .staggerIn(0, reveal)
            )
        }

        if (uiState.splitBreakdown.isNotEmpty()) {
            item(key = "splits_label") {
                Text(
                    "Splits",
                    color = LocalGlass.current.textPrimary,
                    style = AppType.titleMd,
                    modifier = Modifier
                        .staggerIn(1, reveal)
                        .padding(top = GlassDims.SectionGap - GlassDims.CardGap)
                )
            }
        }

        itemsIndexed(
            items = uiState.splitBreakdown,
            key = { index, info -> "split_${index}_${info.split.id}" }
        ) { index, info ->
            SplitCard(
                info = info,
                index = index,
                symbol = symbol,
                modifier = Modifier
                    .animateItem()
                    .staggerIn(index + 2, reveal)
            )
        }
    }
}

@Composable
private fun HeroCard(uiState: BudgetUiState, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    val symbol = uiState.currencySymbol
    val total = uiState.budget?.totalBudget ?: 0.0
    val ratio = uiState.spentRatio
    val isOver = uiState.totalRemaining < 0
    // The ring shows what is left of the month's budget (design: "78% remaining").
    val ringProgress = when {
        isOver -> 1f
        total <= 0.0 -> 0f
        else -> (1f - ratio).coerceIn(0f, 1f)
    }
    val ringColors = when {
        isOver -> listOf(g.danger, g.dangerSoft)
        ratio > 0.8f -> listOf(g.warning, g.warning)
        else -> listOf(g.primary, g.success)
    }
    val amountColor = when {
        isOver -> g.danger
        ratio > 0.8f -> g.warning
        else -> g.textPrimary
    }
    val remainingAbs = abs(uiState.totalRemaining)
    val finalText = DashboardViewModel.formatAmountShort(remainingAbs, symbol)
    // Keep long amounts inside the 108dp centre disc.
    val amountStyle = if (finalText.length > 6) AppType.display.copy(fontSize = 24.sp, lineHeight = 30.sp) else AppType.display

    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val percentLeft = (ringProgress * 100).roundToInt()
                GradientRing(
                    progress = ringProgress,
                    colors = ringColors,
                    modifier = Modifier
                        .size(172.dp)
                        .semantics {
                            contentDescription = if (isOver) "Over monthly budget"
                            else "$percentLeft% of monthly budget remaining"
                        },
                    strokeWidth = 12.dp
                ) {
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .glass(g, CircleShape, GlassLevel.Soft),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            AnimatedAmountText(
                                amount = remainingAbs,
                                format = { DashboardViewModel.formatAmountShort(it, symbol) },
                                style = amountStyle,
                                color = amountColor
                            )
                            Text(
                                if (isOver) "Over by" else "Left to spend",
                                color = g.textSecondary,
                                style = AppType.caption,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                val days = uiState.daysUntilReset
                Text(
                    "$days day${if (days == 1) "" else "s"} left",
                    color = g.textSecondary,
                    style = AppType.caption,
                    modifier = Modifier
                        .glass(g, CircleShape, GlassLevel.Soft)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Spent",
                    value = DashboardViewModel.formatAmountShort(uiState.totalSpent, symbol),
                    dot = if (isOver) g.danger else g.primary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Budget",
                    value = DashboardViewModel.formatAmountShort(total, symbol),
                    dot = g.success,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, dot: Color, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    Column(
        modifier = modifier
            .glass(g, RoundedCornerShape(GlassDims.RowRadius), GlassLevel.Soft)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Text(label, color = g.textSecondary, style = AppType.caption)
        }
        Text(
            value,
            color = g.textPrimary,
            style = AppType.titleLg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SplitCard(
    info: SplitBudgetInfo,
    index: Int,
    symbol: String,
    modifier: Modifier = Modifier
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.CardRadius)
    var expanded by rememberSaveable(info.split.id) { mutableStateOf(false) }
    val chevron = animateFloatAsState(if (expanded) 180f else 0f, tween(240), label = "chevron")

    val splitRatio = if (info.split.amount > 0) (info.spent / info.split.amount).toFloat() else 0f
    val nearLimit = !info.isOverBudget && splitRatio > 0.8f
    val accent = splitAccent(g, info.categories)
    val statusColor = when {
        info.isOverBudget -> g.danger
        nearLimit -> g.warning
        else -> g.success
    }
    val barColors = when {
        info.isOverBudget -> listOf(g.dangerSoft, g.danger)
        nearLimit -> listOf(g.warning, g.warning)
        else -> categoryBarColors(accent)
    }
    val title = info.categories.mapIndexed { i, cat ->
        if (i == 0) cat.displayName else "${cat.emoji} ${cat.displayName}"
    }.joinToString(" · ").ifEmpty { "Split ${index + 1}" }
    val leadEmoji = info.categories.firstOrNull()?.emoji ?: "💰"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(g, shape)
            .then(if (info.isOverBudget) Modifier.border(1.dp, g.danger.copy(alpha = 0.7f), shape) else Modifier)
            .bounceClick(
                pressedScale = 0.99f,
                onClickLabel = if (expanded) "Collapse split" else "Expand split",
                onClick = { expanded = !expanded }
            )
            .padding(GlassDims.CardPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: emoji tile, names + status, chevron
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmojiCircle(emoji = leadEmoji, color = accent, size = 40.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title,
                        color = g.textPrimary,
                        style = AppType.bodyStrong,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (info.remaining < 0) {
                            "Over by ${DashboardViewModel.formatAmount(abs(info.remaining), symbol)}"
                        } else {
                            "Left to spend ${DashboardViewModel.formatAmountShort(info.remaining, symbol)}"
                        },
                        color = statusColor,
                        style = AppType.labelMd,
                        maxLines = 1
                    )
                }
            }
            Icon(
                Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = g.textSecondary,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = chevron.value }
            )
        }

        // Progress
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LiquidProgressBar(fraction = splitRatio, colors = barColors, height = 8.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${DashboardViewModel.formatAmount(info.spent, symbol)} of ${DashboardViewModel.formatAmount(info.split.amount, symbol)}",
                    color = g.textSecondary,
                    style = AppType.caption,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val pct = (splitRatio * 100).roundToInt()
                Text(
                    "$pct%",
                    color = if (info.isOverBudget) g.danger else g.textSecondary,
                    style = if (info.isOverBudget) AppType.labelMd else AppType.caption
                )
            }
        }

        // Expanded expense list
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(240)) + fadeIn(tween(240)),
            exit = shrinkVertically(tween(240)) + fadeOut(tween(120))
        ) {
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(g.divider)
                )
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (info.expenses.isEmpty()) {
                        Text(
                            "No expenses recorded yet.",
                            color = g.textSecondary,
                            style = AppType.caption,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        info.expenses.sortedByDescending { it.date }.forEach { expense ->
                            val cat = info.categories.firstOrNull { it.id == expense.categoryId }
                            ExpenseLine(
                                name = expense.expenseName,
                                date = DashboardViewModel.formatDate(expense.date),
                                amount = DashboardViewModel.formatAmount(expense.amount, symbol),
                                emoji = cat?.emoji ?: leadEmoji,
                                color = cat?.let { parseCategoryColor(it.colorHex, accent) } ?: accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmojiCircle(emoji: String, color: Color, size: androidx.compose.ui.unit.Dp) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(g.categoryTint(color))
            .border(1.dp, color.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.45f).sp)
    }
}

@Composable
private fun ExpenseLine(name: String, date: String, amount: String, emoji: String, color: Color) {
    val g = LocalGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(g, CircleShape, GlassLevel.Soft)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EmojiCircle(emoji = emoji, color = color, size = 32.dp)
            Column {
                Text(
                    name,
                    color = g.textPrimary,
                    style = AppType.labelMd,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(date, color = g.textSecondary, style = AppType.caption, maxLines = 1)
            }
        }
        Text(
            amount,
            color = g.textPrimary,
            style = AppType.labelMd,
            modifier = Modifier.padding(end = 4.dp)
        )
    }
}
