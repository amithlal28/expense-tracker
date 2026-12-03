package com.expensetracker.app.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.AppButton
import com.expensetracker.app.ui.components.glass.ButtonStyle
import com.expensetracker.app.ui.components.glass.DashedAddButton
import com.expensetracker.app.ui.components.glass.GlassBottomSheet
import com.expensetracker.app.ui.components.glass.GlassChip
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassIconButton
import com.expensetracker.app.ui.components.glass.LiquidButton
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glassFieldColors
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * The design's "New expense" / "Edit expense" sheet: large centred amount pill, Name, Category
 * chips (+ New category), Date row (opens the design's date dialog), optional Note, and a pinned
 * primary Save button. Validation errors show inline in the danger colour.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseSheet(
    sheetState: SheetState,
    isSaving: Boolean,
    categories: List<ExpenseCategory>,
    draftName: String,
    draftAmount: String,
    draftCategoryId: String? = null,
    draftDateMillis: Long? = null,
    draftComment: String = "",
    currencySymbol: String = "₹",
    onDismiss: () -> Unit,
    onSave: (name: String, amount: Double, category: ExpenseCategory, date: Date, comment: String) -> Unit,
    onCreateCategory: (name: String, amount: String, category: ExpenseCategory?, date: Date, comment: String) -> Unit,
    onDraftChange: (name: String, amount: String, categoryId: String?, dateMillis: Long, comment: String) -> Unit,
    isEditing: Boolean = false
) {
    val g = LocalGlass.current
    var name by remember { mutableStateOf(draftName) }
    // "340.0" (Double.toString of a whole amount) reads better as "340" in the input.
    var amount by remember { mutableStateOf(draftAmount.removeSuffix(".0")) }
    var selectedCategory by remember { mutableStateOf(categories.find { it.id == draftCategoryId }) }
    var selectedDate by remember { mutableStateOf(draftDateMillis?.let { Date(it) } ?: Date()) }
    var comment by remember { mutableStateOf(draftComment) }
    var showDatePicker by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }

    LaunchedEffect(name, amount, selectedCategory, selectedDate, comment) {
        onDraftChange(name, amount, selectedCategory?.id, selectedDate.time, comment)
    }

    val sdf = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    GlassBottomSheet(
        onDismiss = onDismiss,
        title = if (isEditing) "Edit expense" else "New expense",
        sheetState = sheetState,
    ) {
        val reveal = rememberRevealWindow()

        // Scrolling form; the Save button below stays pinned.
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Amount ──────────────────────────────────────────────────────
            AmountInput(
                amount = amount,
                onAmountChange = {
                    // Only allow numbers and a decimal point
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                        amount = it
                        amountError = false
                    }
                },
                currencySymbol = currencySymbol,
                isError = amountError,
                modifier = Modifier.staggerIn(0, reveal)
            )

            // ── Name ────────────────────────────────────────────────────────
            FormField(label = "Name", error = if (nameError) "Name is required" else null, modifier = Modifier.staggerIn(1, reveal)) {
                SheetTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    placeholder = "e.g. Lunch at a café",
                    isError = nameError,
                    label = "Name",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    )
                )
            }

            // ── Category ────────────────────────────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth().staggerIn(2, reveal)
            ) {
                FieldLabel("Category")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val catColor = remember(category.colorHex) { parseCategoryColor(category.colorHex) }
                        val isSelected = selectedCategory?.id == category.id
                        GlassChip(
                            text = "${category.emoji} ${category.displayName}",
                            selected = isSelected,
                            onClick = {
                                selectedCategory = category
                                categoryError = false
                            },
                            tint = catColor,
                            modifier = Modifier.semantics { selected = isSelected }
                        )
                    }
                    DashedAddButton(
                        text = "New category",
                        onClick = { onCreateCategory(name, amount, selectedCategory, selectedDate, comment) }
                    )
                }
                ErrorText(visible = categoryError, text = "Pick a category", top = 8.dp)
            }

            // ── Date ────────────────────────────────────────────────────────
            FormField(label = "Date", modifier = Modifier.staggerIn(3, reveal)) {
                DateRowButton(text = sdf.format(selectedDate), onClick = { showDatePicker = true })
            }

            // ── Note (Expense.comment) ──────────────────────────────────────
            FormField(label = "Note (optional)", modifier = Modifier.staggerIn(4, reveal)) {
                SheetTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = "Add a note, merchant or payment app",
                    label = "Note",
                    singleLine = false,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }
        }

        // ── Save (pinned) ───────────────────────────────────────────────────
        LiquidButton(
            text = if (isEditing) "Save changes" else "Save expense",
            loading = isSaving,
            modifier = Modifier.imePadding(),
            onClick = {
                val parsed = amount.toDoubleOrNull()
                nameError = name.isBlank()
                amountError = parsed == null || parsed <= 0
                categoryError = selectedCategory == null

                if (!nameError && !amountError && !categoryError && parsed != null) {
                    onSave(
                        name.trim(),
                        parsed,
                        selectedCategory!!,
                        selectedDate,
                        comment.trim()
                    )
                }
            }
        )
    }

    if (showDatePicker) {
        ExpenseDatePickerDialog(
            initial = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                selectedDate = it
                showDatePicker = false
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Form pieces
// ─────────────────────────────────────────────────────────────────────────────

/** Outline colour + well fill of the design's inputs, taken from the shared field colours. */
private class FieldTokens(val fill: Color, val outline: Color)

@Composable
private fun rememberFieldTokens(): FieldTokens {
    val colors = glassFieldColors()
    return remember(colors) { FieldTokens(colors.unfocusedContainerColor, colors.unfocusedIndicatorColor) }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = AppType.sectionLabel, color = LocalGlass.current.textSecondary)
}

@Composable
private fun ErrorText(visible: Boolean, text: String, modifier: Modifier = Modifier, top: Dp = 4.dp) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(120)) + expandVertically(tween(120)),
        exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
    ) {
        Text(text, style = AppType.caption, color = LocalGlass.current.danger, modifier = Modifier.padding(top = top))
    }
}

/** Label (section-label, muted) + control + optional caption error, 4dp apart. */
@Composable
private fun FormField(
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(label)
        Spacer(Modifier.height(4.dp))
        content()
        ErrorText(visible = error != null, text = error ?: "")
    }
}

/** Design input: h48 (or 2-row textarea), radius 14, background well, 1dp outline; primary when focused. */
@Composable
private fun SheetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val g = LocalGlass.current
    val tokens = rememberFieldTokens()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    val borderColor by animateColorAsState(
        when {
            isError -> g.danger
            focused -> g.primary
            else -> tokens.outline
        }, tween(120), label = "fieldBorder"
    )
    val borderWidth = if (focused) 2.dp else 1.dp
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = label
                if (isError) error("$label is invalid")
            },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        maxLines = if (singleLine) 1 else 4,
        textStyle = AppType.body.copy(color = g.textPrimary),
        cursorBrush = SolidColor(g.primary),
        keyboardOptions = keyboardOptions,
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .background(tokens.fill)
                    .border(borderWidth, borderColor, shape)
                    .padding(horizontal = 16.dp, vertical = if (singleLine) 0.dp else 12.dp),
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, style = AppType.body, color = g.textSecondary, maxLines = if (singleLine) 1 else 2)
                }
                inner()
            }
        }
    )
}

/**
 * Large centred amount in a bordered pill: currency symbol (title-lg) + display-lg amount.
 * Focused: 2dp primary border on a faint primary-container fill. Error: 2dp danger border.
 */
@Composable
private fun AmountInput(
    amount: String,
    onAmountChange: (String) -> Unit,
    currencySymbol: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val tokens = rememberFieldTokens()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(GlassDims.FieldRadius)

    val borderColor by animateColorAsState(
        when {
            isError -> g.danger
            focused -> g.primary
            else -> tokens.outline
        }, tween(120), label = "amountBorder"
    )
    val fill by animateColorAsState(
        if (focused && !isError) g.primaryContainer.copy(alpha = 0.3f) else tokens.fill,
        tween(120), label = "amountFill"
    )
    val symbolColor = when {
        isError -> g.danger
        focused -> g.primary
        else -> g.textSecondary
    }

    // Size the input to its content (min 100dp, like the design) so the pill hugs the number.
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val shown = amount.ifEmpty { "0" }
    val inputWidth: Dp = remember(shown, density) {
        with(density) { measurer.measure(shown, AppType.display).size.width.toDp() } + 8.dp
    }.coerceIn(100.dp, 240.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(fill)
                    .border(if (focused || isError) 2.dp else 1.dp, borderColor, shape)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    currencySymbol,
                    style = AppType.titleLg,
                    color = symbolColor,
                    modifier = Modifier.alignByBaseline()
                )
                BasicTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    modifier = Modifier
                        .alignByBaseline()
                        .width(inputWidth)
                        .onFocusChanged { focused = it.isFocused }
                        .semantics {
                            contentDescription = "Amount in $currencySymbol"
                            if (isError) error("Enter an amount")
                        },
                    singleLine = true,
                    textStyle = AppType.display.copy(color = g.textPrimary, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(g.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.Center) {
                            if (amount.isEmpty()) {
                                Text(
                                    "0",
                                    style = AppType.display,
                                    color = g.textTertiary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            inner()
                        }
                    }
                )
            }
            ErrorText(visible = isError, text = "Enter an amount")
        }
        HorizontalDivider(color = g.divider)
    }
}

/** Date row button: calendar icon + formatted date, chevron at the end. */
@Composable
private fun DateRowButton(text: String, onClick: () -> Unit) {
    val g = LocalGlass.current
    val tokens = rememberFieldTokens()
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(tokens.fill)
            .border(1.dp, tokens.outline, shape)
            .bounceClick(pressedScale = 0.98f, onClickLabel = "Select date", onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = g.textSecondary, modifier = Modifier.size(20.dp))
        Text(text, style = AppType.body, color = g.textPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = g.textSecondary, modifier = Modifier.size(20.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Date picker (design "expense-date-picker")
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Centred glass dialog: "Select date" + the picked date as a title, month switcher, weekday
 * initials, a 7-column day grid (selected = solid primary circle), Cancel / OK. The time of day
 * of [initial] is kept so the expense keeps its original ordering within the day.
 */
@Composable
private fun ExpenseDatePickerDialog(
    initial: Date,
    onDismiss: () -> Unit,
    onConfirm: (Date) -> Unit,
) {
    val g = LocalGlass.current
    val locale = Locale.getDefault()
    val initialCal = remember(initial) { Calendar.getInstance().apply { time = initial } }

    var selYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selDay by remember { mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH)) }
    var viewYear by remember { mutableIntStateOf(selYear) }
    var viewMonth by remember { mutableIntStateOf(selMonth) }

    val today = remember { Calendar.getInstance() }
    val titleFormat = remember(locale) { SimpleDateFormat("EEE, dd MMM yyyy", locale) }
    val monthFormat = remember(locale) { SimpleDateFormat("MMMM yyyy", locale) }

    fun selectedDate(): Date = (initialCal.clone() as Calendar).apply {
        set(Calendar.YEAR, selYear)
        set(Calendar.MONTH, selMonth)
        set(Calendar.DAY_OF_MONTH, selDay)
    }.time

    fun shiftMonth(by: Int) {
        val c = Calendar.getInstance().apply {
            clear()
            set(viewYear, viewMonth, 1)
            add(Calendar.MONTH, by)
        }
        viewYear = c.get(Calendar.YEAR)
        viewMonth = c.get(Calendar.MONTH)
    }

    val firstDayOfWeek = remember(locale) { Calendar.getInstance(locale).firstDayOfWeek }
    val weekdayInitials = remember(locale, firstDayOfWeek) {
        val names = DateFormatSymbols.getInstance(locale).shortWeekdays // index 1..7 = SUNDAY..SATURDAY
        (0 until 7).map { i -> names[((firstDayOfWeek - 1 + i) % 7) + 1].take(1).uppercase(locale) }
    }
    val monthCal = remember(viewYear, viewMonth) {
        Calendar.getInstance().apply { clear(); set(viewYear, viewMonth, 1) }
    }
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val leading = (monthCal.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + 7) % 7
    val cells = leading + daysInMonth
    val rows = (cells + 6) / 7

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(GlassDims.Gutter),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(GlassDims.CardRadius)
            Column(
                modifier = Modifier
                    .widthIn(max = GlassDims.MaxFormWidth)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(g.dialog)
                    .background(g.glassBrush)
                    .border(1.dp, g.borderBrush, shape)
                    .padding(GlassDims.CardPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Select date", style = AppType.sectionLabel, color = g.textSecondary)
                    Text(titleFormat.format(selectedDate()), style = AppType.titleLg, color = g.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = g.divider)
                }

                // Month switcher
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        monthFormat.format(monthCal.time).replaceFirstChar { it.titlecase(locale) },
                        style = AppType.labelLg,
                        color = g.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlassIconButton(Icons.Rounded.ChevronLeft, "Previous month", { shiftMonth(-1) })
                        GlassIconButton(Icons.Rounded.ChevronRight, "Next month", { shiftMonth(1) })
                    }
                }

                // Weekday initials
                Row(Modifier.fillMaxWidth()) {
                    weekdayInitials.forEach {
                        Text(
                            it,
                            style = AppType.caption,
                            color = g.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                // Day grid
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until rows) {
                        Row(Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val day = r * 7 + c - leading + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day in 1..daysInMonth) {
                                        val isSelected = day == selDay && viewMonth == selMonth && viewYear == selYear
                                        val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                                            viewMonth == today.get(Calendar.MONTH) &&
                                            viewYear == today.get(Calendar.YEAR)
                                        DayCell(
                                            day = day,
                                            selected = isSelected,
                                            today = isToday,
                                            onClick = {
                                                selYear = viewYear
                                                selMonth = viewMonth
                                                selDay = day
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    AppButton("Cancel", onDismiss, style = ButtonStyle.Text, height = 44.dp)
                    AppButton("OK", { onConfirm(selectedDate()) }, style = ButtonStyle.Text, height = 44.dp)
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int, selected: Boolean, today: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val bg by animateColorAsState(if (selected) g.primary else Color.Transparent, tween(120), label = "dayBg")
    Box(
        modifier = Modifier
            .size(40.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bg)
                .then(if (today && !selected) Modifier.border(1.dp, g.textTertiary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Text(
                day.toString(),
                style = if (selected) AppType.labelMd else AppType.body,
                color = if (selected) g.onPrimary else g.textPrimary
            )
        }
    }
}
