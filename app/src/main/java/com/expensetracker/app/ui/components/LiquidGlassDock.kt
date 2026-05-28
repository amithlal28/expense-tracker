package com.expensetracker.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun LiquidGlassDock(
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    isDarkTheme: Boolean = false
) {
    val glassColor = if (isDarkTheme) Color(0xFF1E293B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.05f)
    val iconColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .padding(bottom = 24.dp)
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(36.dp),
                spotColor = Color.Black.copy(alpha = 0.25f),
                ambientColor = Color.Black.copy(alpha = 0.15f)
            )
            .height(68.dp)
            .wrapContentWidth()
            .clip(RoundedCornerShape(36.dp))
            .background(glassColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(36.dp))
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockButton(
                icon = Icons.Rounded.Search,
                label = "Search",
                tint = iconColor,
                onClick = onSearchClick
            )
            DockButton(
                icon = Icons.Rounded.Add,
                label = "Add",
                tint = iconColor,
                isGradientBackground = true,
                isDarkTheme = isDarkTheme,
                onClick = onAddClick
            )
            DockButton(
                icon = Icons.AutoMirrored.Rounded.List,
                label = "List",
                tint = iconColor,
                onClick = onTransactionsClick
            )
        }
    }
}

@Composable
private fun DockButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    isGradientBackground: Boolean = false,
    isDarkTheme: Boolean = false,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.82f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dock_btn_scale"
    )
    
    Column(
        modifier = Modifier
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                        onClick()
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(
                    if (isGradientBackground) {
                        val plusBgColor = if (isDarkTheme) Color(0xFF020617) else Color(0xFFCBD5E1)
                        Modifier
                            .clip(CircleShape)
                            .background(plusBgColor)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint
            )
        }
    }
}
