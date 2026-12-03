package com.expensetracker.app.ui.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass

/**
 * The design's bottom sheet: radius-28 top corners, glass fill, 36×4 handle, header row with a
 * title-lg title and a borderless close button, 20dp side padding. Content is a Column.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassBottomSheet(
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    showClose: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val g = LocalGlass.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = g.sheet,
        scrimColor = g.scrim,
        shape = RoundedCornerShape(topStart = GlassDims.SheetRadius, topEnd = GlassDims.SheetRadius),
        dragHandle = { GlassSheetHandle() },
        sheetMaxWidth = GlassDims.MaxContentWidth,
        modifier = modifier,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(g.sheetBrush)
                .navigationBarsPadding()
                .padding(bottom = GlassDims.Gutter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = GlassDims.Gutter, end = GlassDims.Gutter - 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = AppType.titleLg, color = g.textPrimary, modifier = Modifier.weight(1f))
                if (showClose) {
                    GlassIconButton(Icons.Rounded.Close, "Close", onDismiss, plain = true)
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = GlassDims.Gutter),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content
            )
        }
    }
}

