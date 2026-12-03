package com.expensetracker.app.ui.categories

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.FieldShape
import com.expensetracker.app.ui.components.glass.GlassAlertDialog
import com.expensetracker.app.ui.components.glass.GlassBottomSheet
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassIconButton
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassSnackbarHost
import com.expensetracker.app.ui.components.glass.GlassTopBar
import com.expensetracker.app.ui.components.glass.LiquidButton
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.glassFieldColors
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import kotlinx.coroutines.launch
import java.text.BreakIterator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerScreen(
    onNavigateBack: () -> Unit,
    viewModel: CategoryManagerViewModel = hiltViewModel()
) {
    val g = LocalGlass.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddSheet by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<ExpenseCategory?>(null) }
    var categoryToDelete by remember { mutableStateOf<ExpenseCategory?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val reveal = rememberRevealWindow()

    val openAdd = {
        categoryToEdit = null
        showAddSheet = true
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { GlassSnackbarHost(snackbarHostState) },
        topBar = {
            GlassTopBar(
                title = "Manage categories",
                onBack = onNavigateBack,
                actions = {
                    // Design: the add action lives in the header (glass-surface 44dp circle).
                    GlassIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Add category",
                        onClick = openAdd,
                        level = GlassLevel.Regular
                    )
                }
            )
        }
    ) { padding ->
        AdaptiveContent(modifier = Modifier.padding(padding)) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = g.primary, strokeWidth = 3.dp)
                    }
                }

                uiState.categories.isEmpty() -> {
                    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = GlassDims.Gutter)
                            .padding(bottom = navBottom + 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CategoriesEmptyState(
                            onAdd = openAdd,
                            modifier = Modifier.staggerIn(0, reveal)
                        )
                    }
                }

                else -> {
                    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = GlassDims.Gutter,
                            end = GlassDims.Gutter,
                            top = 8.dp,
                            bottom = navBottom + GlassDims.SectionGap
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "caption") {
                            val count = uiState.categories.size
                            Text(
                                text = "$count ${if (count == 1) "category" else "categories"} · Tap a category to edit",
                                color = g.textSecondary,
                                style = AppType.caption,
                                modifier = Modifier
                                    .animateItem()
                                    .staggerIn(0, reveal)
                                    .padding(horizontal = 4.dp)
                            )
                        }
                        item(key = "list") {
                            CategoryListCard(
                                categories = uiState.categories,
                                reveal = reveal,
                                onEdit = { category ->
                                    categoryToEdit = category
                                    showAddSheet = true
                                },
                                onDelete = { categoryToDelete = it },
                                modifier = Modifier
                                    .animateItem()
                                    .staggerIn(1, reveal)
                            )
                        }
                    }
                }
            }
        }
    }

    categoryToDelete?.let { category ->
        GlassAlertDialog(
            title = "Delete ${category.displayName}?",
            // The backend refuses to delete a category that expenses still use (snackbar
            // explains), so the design's "will move to Uncategorized" copy would be untrue.
            message = "${category.displayName} will be removed from your categories. You can’t undo this.",
            confirmText = "Delete",
            destructive = true,
            onConfirm = {
                viewModel.deleteCategory(category.id)
                categoryToDelete = null
            },
            onDismiss = { categoryToDelete = null }
        )
    }

    if (showAddSheet) {
        AddCategorySheet(
            sheetState = sheetState,
            categoryToEdit = categoryToEdit,
            onDismiss = {
                scope.launch { sheetState.hide() }
                showAddSheet = false
                categoryToEdit = null
            },
            onSave = { id, name, emoji, color ->
                if (id != null) {
                    viewModel.updateCategory(id, name, emoji, color)
                } else {
                    viewModel.addCategory(name, emoji, color)
                }
                scope.launch { sheetState.hide() }
                showAddSheet = false
                categoryToEdit = null
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// List
// ─────────────────────────────────────────────────────────────────────────────

/** Design: one glass card (radius 20) holding every category row, hairline dividers between. */
@Composable
private fun CategoryListCard(
    categories: List<ExpenseCategory>,
    reveal: Boolean,
    onEdit: (ExpenseCategory) -> Unit,
    onDelete: (ExpenseCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(240)),
        contentPadding = PaddingValues(0.dp)
    ) {
        categories.forEachIndexed { index, category ->
            key(category.id) {
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = g.divider)
                CategoryRow(
                    category = category,
                    onEdit = { onEdit(category) },
                    onDelete = { onDelete(category) },
                    modifier = Modifier.staggerIn(index + 2, reveal)
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(
    category: ExpenseCategory,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val color = remember(category.colorHex) { parseCategoryColor(category.colorHex) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = g.textPrimary),
                onClickLabel = "Edit ${category.displayName}",
                role = Role.Button,
                onClick = onEdit
            )
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EmojiTile(emoji = category.emoji, color = color, size = 40.dp, emojiSize = 20)
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = category.displayName,
                color = g.textPrimary,
                style = AppType.bodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            ColorDot(color)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            RowAction(
                icon = Icons.Rounded.Edit,
                contentDescription = "Edit ${category.displayName} category",
                onClick = onEdit
            )
            RowAction(
                icon = Icons.Outlined.Delete,
                contentDescription = "Delete ${category.displayName} category",
                onClick = onDelete
            )
        }
    }
}

/** Borderless round row action (design: muted 20dp icon; 44dp touch target). */
@Composable
private fun RowAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(GlassDims.IconButton)
            .clip(CircleShape)
            .bounceClick(onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = g.textSecondary, modifier = Modifier.size(20.dp))
    }
}

/** Emoji tile tinted with the category colour (design: rounded-badge, cat tint fill). */
@Composable
private fun EmojiTile(
    emoji: String,
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    emojiSize: Int,
) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(GlassDims.BadgeRadius))
            .background(g.categoryTint(color)),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = emojiSize.sp)
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

/** Design empty state: glass card p32, recessed 56dp icon, title-md, body, full-width primary CTA. */
@Composable
private fun CategoriesEmptyState(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .glass(g, CircleShape, GlassLevel.Soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Category, contentDescription = null, tint = g.textSecondary, modifier = Modifier.size(28.dp))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("No categories yet", color = g.textPrimary, style = AppType.titleMd, textAlign = TextAlign.Center)
                Text(
                    "Create categories to organize your daily spending and monthly budgets.",
                    color = g.textSecondary,
                    style = AppType.body,
                    textAlign = TextAlign.Center
                )
            }
            LiquidButton(text = "Add category", onClick = onAdd, height = 48.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Add / edit sheet
// ─────────────────────────────────────────────────────────────────────────────

/** Splits [text] into user-perceived characters (so multi-codepoint emoji count as one). */
private fun graphemes(text: String): List<String> {
    if (text.isEmpty()) return emptyList()
    val iter = BreakIterator.getCharacterInstance()
    iter.setText(text)
    val out = ArrayList<String>()
    var start = iter.first()
    var end = iter.next()
    while (end != BreakIterator.DONE) {
        out.add(text.substring(start, end))
        start = end
        end = iter.next()
    }
    return out
}

private val ScrollBleed = 6.dp

/** Design icon grid (5 × 2). */
private val PresetEmojis = listOf("✈️", "☕", "🎬", "🏥", "📚", "🐾", "🎁", "🏋️", "🛒", "💡")

/** Design colour row (8 swatches): name to hex. */
private val PresetColors = listOf(
    "Indigo" to "#818CF8",
    "Amber" to "#FBBF24",
    "Teal" to "#2DD4BF",
    "Violet" to "#C084FC",
    "Blue" to "#60A5FA",
    "Sky" to "#38BDF8",
    "Emerald" to "#34D399",
    "Ochre" to "#FB923C",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategorySheet(
    sheetState: SheetState,
    categoryToEdit: ExpenseCategory?,
    onDismiss: () -> Unit,
    onSave: (id: String?, name: String, emoji: String, colorHex: String) -> Unit
) {
    val g = LocalGlass.current
    val isEdit = categoryToEdit != null
    var name by remember(categoryToEdit) { mutableStateOf(categoryToEdit?.displayName ?: "") }
    var emoji by remember(categoryToEdit) { mutableStateOf(categoryToEdit?.emoji ?: PresetEmojis.first()) }
    var selectedColor by remember(categoryToEdit) {
        mutableStateOf(categoryToEdit?.colorHex ?: PresetColors[5].second)
    }

    // An edited category keeps its own emoji / colour selectable as the first option.
    val emojiOptions = remember(categoryToEdit) {
        val current = categoryToEdit?.emoji
        if (current.isNullOrBlank() || current in PresetEmojis) PresetEmojis
        else listOf(current) + PresetEmojis.take(PresetEmojis.size - 1)
    }
    val colorOptions = remember(categoryToEdit) {
        val current = categoryToEdit?.colorHex
        if (current.isNullOrBlank() || PresetColors.any { it.second.equals(current, ignoreCase = true) }) PresetColors
        else listOf("Current" to current) + PresetColors.take(PresetColors.size - 1)
    }

    val previewColor by animateColorAsState(
        targetValue = parseCategoryColor(selectedColor),
        animationSpec = tween(120),
        label = "previewColor"
    )
    val canSave = name.isNotBlank() && emoji.isNotBlank()

    GlassBottomSheet(
        onDismiss = onDismiss,
        title = if (isEdit) "Edit category" else "New category",
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Widen the scroll viewport a little past the sheet gutter so the selected colour
                // ring (drawn outside its swatch) is not clipped at the edges.
                .layout { measurable, constraints ->
                    val extra = (ScrollBleed * 2).roundToPx()
                    val placeable = measurable.measure(
                        constraints.copy(
                            minWidth = constraints.minWidth + extra,
                            maxWidth = constraints.maxWidth + extra
                        )
                    )
                    layout(placeable.width - extra, placeable.height) {
                        placeable.place(-extra / 2, 0)
                    }
                }
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScrollBleed),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(g, RoundedCornerShape(GlassDims.RowRadius), GlassLevel.Soft)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmojiTile(emoji = emoji.ifBlank { "?" }, color = previewColor, size = 48.dp, emojiSize = 24)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Preview", color = g.textSecondary, style = AppType.caption)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = name.trim().ifBlank { "New category" },
                            color = g.textPrimary,
                            style = AppType.titleMd,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ColorDot(previewColor)
                    }
                }
            }

            // Name
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FieldLabel("Category name")
                DesignTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = if (isEdit) "e.g., Food" else "e.g., Subscriptions",
                    contentDescription = "Category name",
                    capitalization = KeyboardCapitalization.Sentences
                )
            }

            // Icon
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Icon")
                emojiOptions.chunked(5).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { option ->
                            EmojiOption(
                                emoji = option,
                                selected = emoji == option,
                                onClick = { emoji = option },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(5 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                // Any emoji still works: typing one here replaces the grid choice.
                DesignTextField(
                    value = if (emoji in emojiOptions) "" else emoji,
                    onValueChange = { input ->
                        // One emoji only (counted by grapheme, so 👨‍👩‍👧 or 🇮🇳 work). Typing
                        // another replaces the current one.
                        val parts = graphemes(input)
                        emoji = when {
                            parts.isEmpty() -> emojiOptions.first()
                            parts.size == 1 -> input
                            else -> parts.last()
                        }
                    },
                    placeholder = "Or type any emoji",
                    contentDescription = "Custom emoji"
                )
            }

            // Color
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Color")
                colorOptions.chunked(8).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (label, hex) ->
                            ColorSwatch(
                                hex = hex,
                                label = label,
                                isSelected = selectedColor.equals(hex, ignoreCase = true),
                                onClick = { selectedColor = hex },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(8 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            LiquidButton(
                text = if (isEdit) "Save changes" else "Create category",
                onClick = { if (canSave) onSave(categoryToEdit?.id, name, emoji, selectedColor) },
                enabled = canSave,
                height = 48.dp
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = LocalGlass.current.textSecondary, style = AppType.sectionLabel)
}

/** Design input: h48, radius 14, body text, muted placeholder, primary border on focus. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesignTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    contentDescription: String,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    val g = LocalGlass.current
    val colors = glassFieldColors()
    val interaction = remember { MutableInteractionSource() }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = AppType.body.copy(color = g.textPrimary),
        cursorBrush = SolidColor(g.primary),
        keyboardOptions = KeyboardOptions(capitalization = capitalization),
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics { this.contentDescription = contentDescription }
    ) { inner ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = value,
            innerTextField = inner,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interaction,
            placeholder = { Text(placeholder, style = AppType.body, color = g.textSecondary) },
            colors = colors,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interaction,
                    colors = colors,
                    shape = FieldShape,
                    focusedBorderThickness = 1.dp,
                    unfocusedBorderThickness = 1.dp
                )
            }
        )
    }
}

/** Design icon option: h48 radius 12; selected = 2dp primary border on primary container. */
@Composable
private fun EmojiOption(
    emoji: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.BadgeRadius)
    val bg by animateColorAsState(if (selected) g.primaryContainer else Color.Transparent, tween(120), label = "emojiBg")
    Box(
        modifier = modifier
            .height(48.dp)
            .then(
                if (selected) Modifier.clip(shape).background(bg).border(2.dp, g.primary, shape)
                else Modifier.glass(g, shape).background(bg)
            )
            .bounceClick(pressedScale = 0.94f, role = Role.RadioButton, onClickLabel = "Select $emoji", onClick = onClick)
            .semantics {
                contentDescription = "Icon $emoji"
                this.selected = selected
            },
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 22.sp)
    }
}

/**
 * Design colour swatch: 36dp circle; selected = check + 2dp primary ring offset by 2dp. The cell
 * is the touch target (≥ 44dp tall); the ring is drawn outside the swatch bounds.
 */
@Composable
private fun ColorSwatch(
    hex: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val color = remember(hex) { parseCategoryColor(hex) }
    // Light swatches (amber, sky) need a dark check mark to stay visible.
    val checkColor = remember(color) { if (color.luminance() > 0.5f) Color.Black else Color.White }
    val selection = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(120),
        label = "colorSelection"
    )
    val ringColor = g.primary
    Box(
        modifier = modifier
            .height(GlassDims.IconButton)
            .bounceClick(pressedScale = 0.9f, role = Role.RadioButton, onClickLabel = "Select $label", onClick = onClick)
            .semantics {
                contentDescription = "Color $label"
                selected = isSelected
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .drawBehind {
                    val p = selection.value
                    if (p > 0f) {
                        val stroke = 2.dp.toPx()
                        drawCircle(
                            color = ringColor.copy(alpha = ringColor.alpha * p),
                            radius = size.minDimension / 2f + 2.dp.toPx() + stroke / 2f,
                            style = Stroke(width = stroke)
                        )
                    }
                }
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
