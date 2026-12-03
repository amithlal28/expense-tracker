package com.expensetracker.app.ui.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.expensetracker.app.ui.theme.LocalGlass

/**
 * The one set of layout numbers every screen uses. Do not hard-code these values in screens.
 */
object GlassDims {
    /** Horizontal screen gutter for cards, lists, top bars and filter rows. */
    val Gutter = 20.dp
    /** Vertical gap between sibling cards / list rows. */
    val CardGap = 12.dp
    /** Extra space before a new section (SectionLabel). */
    val SectionGap = 24.dp
    /** Content column width cap on tablets / landscape (phones are unaffected). */
    val MaxContentWidth = 640.dp
    /** Width cap for small centred forms (sign-in card, dialogs). */
    val MaxFormWidth = 480.dp

    /** Sheet top corners. */
    val SheetRadius = 28.dp
    /** Small tiles: category badges, icon tiles in settings rows. */
    val BadgeRadius = 12.dp
    /** Container cards (GlassCard default). */
    val CardRadius = 20.dp
    /** List rows (expense rows, settings rows, category rows, split cards). */
    val RowRadius = 16.dp
    /** Text fields, inline tiles, buttons inside cards. */
    val FieldRadius = 14.dp
    /** Container card inner padding. */
    val CardPadding = 20.dp

    val ChipHeight = 36.dp
    val SegmentHeight = 36.dp
    val ButtonHeight = 52.dp
    val IconButton = 44.dp

    /** Bottom padding for screens with the floating dock / FAB. */
    val DockClearance = 112.dp
}

/**
 * Centres screen content in a column of at most [maxWidth] (tablets, landscape). The animated
 * background stays full-bleed because it lives behind every screen.
 */
@Composable
fun AdaptiveContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = GlassDims.MaxContentWidth,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxSize(),
            content = content
        )
    }
}

/** The app's only snackbar style. Sits above the nav bar plus [bottomOffset]. */
@Composable
fun GlassSnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomOffset: Dp = 0.dp,
) {
    val g = LocalGlass.current
    SnackbarHost(
        hostState = state,
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = bottomOffset)
            .widthIn(max = GlassDims.MaxFormWidth)
    ) { data ->
        // Flat snackbar (Material's has a built-in drop shadow): opaque fill + hairline border.
        val shape = RoundedCornerShape(GlassDims.FieldRadius)
        Row(
            modifier = Modifier
                .padding(horizontal = GlassDims.Gutter)
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(g.dialog)
                .border(1.dp, g.softBorder, shape)
                .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                data.visuals.message,
                color = g.textPrimary,
                style = com.expensetracker.app.ui.theme.AppType.body,
                modifier = Modifier.weight(1f).padding(vertical = 6.dp)
            )
            data.visuals.actionLabel?.let { label ->
                TextButton(onClick = { data.performAction() }) {
                    Text(label, color = g.textPrimary, style = com.expensetracker.app.ui.theme.AppType.labelLg)
                }
            }
        }
    }
}

/** Date picker colours for every date / date-range picker in the app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun glassDatePickerColors(): DatePickerColors {
    val g = LocalGlass.current
    return DatePickerDefaults.colors(
        containerColor = g.dialog,
        titleContentColor = g.textSecondary,
        headlineContentColor = g.textPrimary,
        weekdayContentColor = g.textSecondary,
        subheadContentColor = g.textSecondary,
        navigationContentColor = g.textPrimary,
        yearContentColor = g.textPrimary,
        currentYearContentColor = g.accentText,
        selectedYearContentColor = g.onPrimary,
        selectedYearContainerColor = g.primary,
        dayContentColor = g.textPrimary,
        selectedDayContentColor = g.onPrimary,
        selectedDayContainerColor = g.primary,
        todayContentColor = g.accentText,
        todayDateBorderColor = g.accentText,
        dayInSelectionRangeContainerColor = g.primaryContainer,
        dayInSelectionRangeContentColor = g.textPrimary,
        dividerColor = g.softBorder,
    )
}

/**
 * Full-screen glass date-range picker shared by Home and Transactions.
 * [onConfirm] receives (startMillis, endMillis) only when both are picked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassDateRangeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit,
    title: String = "Select period",
) {
    val g = LocalGlass.current
    val state = rememberDateRangePickerState()
    val canSave = state.selectedStartDateMillis != null && state.selectedEndDateMillis != null

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(g.dialog),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = GlassDims.MaxContentWidth)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GlassDims.Gutter, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconButton(icon = Icons.Rounded.Close, contentDescription = "Close", onClick = onDismiss, plain = true)
                    Text(
                        title,
                        color = g.textPrimary,
                        style = com.expensetracker.app.ui.theme.AppType.titleLg,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = canSave,
                        onClick = {
                            val s = state.selectedStartDateMillis
                            val e = state.selectedEndDateMillis
                            if (s != null && e != null) onConfirm(s, e)
                        }
                    ) {
                        Text("Save", color = if (canSave) g.accentText else g.textTertiary, fontWeight = FontWeight.Bold)
                    }
                }
                DateRangePicker(
                    state = state,
                    modifier = Modifier.weight(1f),
                    title = null,
                    headline = null,
                    showModeToggle = false,
                    colors = glassDatePickerColors()
                )
            }
        }
    }
}

/** Drag handle used at the top of every bottom sheet. */
@Composable
fun GlassSheetHandle(modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    Box(
        modifier = modifier
            .padding(top = 12.dp, bottom = 4.dp)
            .width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(g.textTertiary.copy(alpha = 0.7f))
    )
}

/** Dashed "add" pill (New category, Add split...). */
@Composable
fun DashedAddButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = GlassDims.ChipHeight,
    fillWidth: Boolean = false,
) {
    val g = LocalGlass.current
    val color = g.textTertiary
    Row(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = height)
            .clip(RoundedCornerShape(50))
            .bounceClick(pressedScale = 0.94f, onClickLabel = text, onClick = onClick)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawRoundRect(
                    color = color.copy(alpha = 0.8f),
                    topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                    style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())))
                )
            }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Add, contentDescription = null, tint = g.textPrimary, modifier = Modifier.size(18.dp))
        Text(text, color = g.textPrimary, style = com.expensetracker.app.ui.theme.AppType.labelMd, modifier = Modifier.padding(start = 4.dp))
    }
}
