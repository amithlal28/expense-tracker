package com.expensetracker.app.ui.components.glass

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.theme.AppBackground
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.BackgroundStore
import com.expensetracker.app.ui.theme.LocalGlass
import kotlinx.coroutines.launch

/**
 * Settings → Appearance → Background. A 3-column grid of live previews (each tile is the real
 * backdrop, drawn small) plus "Choose photo" from the gallery (system photo picker: no storage
 * permission needed). Selection applies instantly behind the sheet.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BackgroundPickerSheet(onDismiss: () -> Unit) {
    val g = LocalGlass.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var importing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                val ok = BackgroundStore.importPhoto(context, uri)
                importing = false
                if (!ok) Toast.makeText(context, "Couldn't use that photo", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val hasCustom = BackgroundStore.hasCustomPhoto(context) || BackgroundStore.customVersion > 0
    val tiles: List<AppBackground?> = AppBackground.presets + (if (hasCustom) listOf(AppBackground.Custom) else emptyList()) + listOf(null)

    GlassBottomSheet(onDismiss = onDismiss, title = "Background") {
        Text(
            "Shown behind every screen. Cards stay readable on all of them.",
            style = AppType.body,
            color = g.textSecondary
        )
        tiles.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { bg ->
                    Box(Modifier.weight(1f)) {
                        if (bg == null) {
                            ChoosePhotoTile(importing) {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        } else {
                            BackgroundTile(bg, BackgroundStore.selected == bg) { BackgroundStore.select(context, bg) }
                        }
                    }
                }
                repeat(3 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
        if (hasCustom && BackgroundStore.selected == AppBackground.Custom) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(g, RoundedCornerShape(GlassDims.RowRadius))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .glass(g, RoundedCornerShape(GlassDims.BadgeRadius), GlassLevel.Soft),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Image, null, tint = g.textPrimary, modifier = Modifier.size(20.dp)) }
                Column(Modifier.weight(1f)) {
                    Text("Soften photo", style = AppType.bodyStrong, color = g.textPrimary)
                    Text("Blur keeps text easy to read", style = AppType.caption, color = g.textSecondary)
                }
                Switch(
                    checked = BackgroundStore.blurCustom,
                    onCheckedChange = { BackgroundStore.setBlur(context, it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = g.onPrimary,
                        checkedTrackColor = g.primary,
                        uncheckedThumbColor = g.textSecondary,
                        uncheckedTrackColor = g.softFill,
                        uncheckedBorderColor = g.softBorder,
                    )
                )
            }
        }
    }
}

@Composable
private fun BackgroundTile(bg: AppBackground, selected: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.RowRadius)
    val ring by animateFloatAsState(if (selected) 1f else 0f, tween(160), label = "bgTileRing")
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.62f)
                .clip(shape)
                .border(if (selected) 2.dp else 1.dp, if (selected) g.primary else g.softBorder, shape)
                .bounceClick(pressedScale = 0.95f, onClickLabel = "Use ${bg.label} background", onClick = onClick)
                .semantics { role = Role.RadioButton; this.selected = selected }
        ) {
            BackdropLayer(bg, Modifier.fillMaxSize(), animate = false)
            // Mini glass card so the preview shows how content will read on it.
            Box(
                Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 10.dp)
                    .fillMaxWidth()
                    .aspectRatio(1.9f)
                    .glass(g, RoundedCornerShape(10.dp))
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .graphicsLayer { alpha = ring; scaleX = 0.6f + 0.4f * ring; scaleY = 0.6f + 0.4f * ring }
                    .clip(CircleShape)
                    .background(g.primary),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, null, tint = g.onPrimary, modifier = Modifier.size(14.dp)) }
        }
        Text(bg.label, style = if (selected) AppType.labelMd else AppType.caption, color = if (selected) g.textPrimary else g.textSecondary)
    }
}

@Composable
private fun ChoosePhotoTile(busy: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.RowRadius)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.62f)
                .glass(g, shape, GlassLevel.Soft)
                .bounceClick(pressedScale = 0.95f, onClickLabel = "Choose a photo", onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(24.dp), color = g.textPrimary, strokeWidth = 2.dp)
            else Icon(Icons.Rounded.AddPhotoAlternate, null, tint = g.textPrimary, modifier = Modifier.size(28.dp))
        }
        Text("Choose photo", style = AppType.caption, color = g.textSecondary)
    }
}
