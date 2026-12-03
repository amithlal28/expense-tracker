package com.expensetracker.app.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.repository.CountryCurrency
import com.expensetracker.app.data.repository.ThemePreference
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.AppButton
import com.expensetracker.app.ui.components.glass.BackgroundPickerSheet
import com.expensetracker.app.ui.components.glass.ButtonStyle
import com.expensetracker.app.ui.components.glass.GlassAlertDialog
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassTopBar
import com.expensetracker.app.ui.components.glass.GradientAvatar
import com.expensetracker.app.ui.components.glass.LiquidSegmentedControl
import com.expensetracker.app.ui.components.glass.SectionLabel
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.BackgroundStore
import com.expensetracker.app.ui.theme.LocalGlass
import com.google.firebase.auth.FirebaseAuth

private val ThemeOptions = listOf(ThemePreference.LIGHT, ThemePreference.DARK, ThemePreference.SYSTEM)

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategoryManager: () -> Unit,
    onNavigateToBudgetSetup: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val g = LocalGlass.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showBackgroundPicker by remember { mutableStateOf(false) }

    // The signed-in account's email (read-only, for display) and the installed app version.
    val email = remember { FirebaseAuth.getInstance().currentUser?.email }
    val versionName = remember { appVersionName(context) }

    val reveal = rememberRevealWindow()

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { GlassTopBar(title = "Settings", onBack = onNavigateBack) }
    ) { padding ->
        AdaptiveContent(modifier = Modifier.padding(top = padding.calculateTopPadding())) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = GlassDims.Gutter)
            ) {
                Spacer(Modifier.height(8.dp))

                // ── Identity card ──
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggerIn(0, reveal),
                    contentPadding = PaddingValues(GlassDims.CardPadding)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GradientAvatar(
                            name = uiState.userName.ifBlank { "User" },
                            photoUrl = uiState.userPhotoUrl,
                            size = 52.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = uiState.userName.ifBlank { "User" },
                                color = g.textPrimary,
                                style = AppType.titleMd,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = email ?: "Signed in with Google",
                                color = g.textSecondary,
                                style = AppType.caption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(GlassDims.SectionGap))

                // ── Preferences ──
                SettingsSection(
                    title = "Preferences",
                    modifier = Modifier.staggerIn(1, reveal)
                ) {
                    SettingsRow(
                        icon = Icons.Rounded.Payments,
                        title = "Country & currency",
                        subtitle = currencyRowCaption(uiState.currencySymbol),
                        onClick = { showCurrencyDialog = true }
                    )
                    RowDivider()
                    AppearanceRow(
                        selected = uiState.themePreference,
                        onSelect = { viewModel.setThemePreference(it) }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Wallpaper,
                        title = "Background",
                        subtitle = BackgroundStore.selected.label,
                        onClick = { showBackgroundPicker = true }
                    )
                }

                Spacer(Modifier.height(GlassDims.SectionGap))

                // ── Data & categories ──
                SettingsSection(
                    title = "Data & categories",
                    modifier = Modifier.staggerIn(2, reveal)
                ) {
                    val count = uiState.categories.size
                    SettingsRow(
                        icon = Icons.Rounded.Category,
                        title = "Manage categories",
                        subtitle = when {
                            count == 1 -> "1 category"
                            count > 1 -> "$count categories"
                            else -> "Add, edit, or remove categories"
                        },
                        onClick = onNavigateToCategoryManager
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Savings,
                        title = "Monthly budget",
                        subtitle = "Set budget limits for each category",
                        onClick = onNavigateToBudgetSetup
                    )
                }

                Spacer(Modifier.height(GlassDims.SectionGap))

                // ── Account actions ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggerIn(3, reveal),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SignOutButton(onClick = { showSignOutDialog = true })
                    Text(
                        text = if (versionName.isNotBlank()) "Expense Tracker v$versionName" else "Expense Tracker",
                        color = g.textSecondary,
                        style = AppType.caption,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(GlassDims.SectionGap))
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }

    if (showSignOutDialog) {
        GlassAlertDialog(
            title = "Sign out?",
            message = if (email != null) {
                "Your expenses stay safely synced to $email."
            } else {
                "Your expenses stay safely synced to your Google account."
            },
            confirmText = "Sign out",
            onConfirm = {
                showSignOutDialog = false
                viewModel.signOut()
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
            destructive = true
        )
    }

    if (showCurrencyDialog) {
        CurrencyPickerDialog(
            currentSymbol = uiState.currencySymbol,
            onSave = { symbol ->
                if (symbol != uiState.currencySymbol) viewModel.setCurrencySymbol(symbol)
                showCurrencyDialog = false
            },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showBackgroundPicker) {
        BackgroundPickerSheet(onDismiss = { showBackgroundPicker = false })
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Building blocks
// ─────────────────────────────────────────────────────────────────────────────

/** Section label + glass card whose rows are separated by hairline dividers. */
@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(title)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            content = content
        )
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(thickness = 1.dp, color = LocalGlass.current.divider)
}

/** 36dp recessed tile (radius 12) holding a row's 20dp icon. */
@Composable
private fun IconTile(icon: ImageVector) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .glass(g, RoundedCornerShape(GlassDims.BadgeRadius), GlassLevel.Soft),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = g.textPrimary, modifier = Modifier.size(20.dp))
    }
}

/** Tappable divided row (design): icon tile, title + caption, chevron. Min height 56. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val g = LocalGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClickLabel = title, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTile(icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = g.textPrimary,
                style = AppType.bodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                color = g.textSecondary,
                style = AppType.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = g.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** "Appearance" row: icon + title, then a Light / Dark / System segmented control. */
@Composable
private fun AppearanceRow(
    selected: ThemePreference,
    onSelect: (ThemePreference) -> Unit,
) {
    val g = LocalGlass.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Rounded.Palette)
            Text("Appearance", color = g.textPrimary, style = AppType.bodyStrong)
        }
        LiquidSegmentedControl(
            items = ThemeOptions,
            selectedIndex = ThemeOptions.indexOf(selected),
            onSelect = { index -> onSelect(ThemeOptions[index]) },
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp
        ) { item, isSelected ->
            val color by animateColorAsState(
                if (isSelected) g.textPrimary else g.textSecondary,
                tween(120),
                label = "themeSeg"
            )
            Text(
                text = when (item) {
                    ThemePreference.LIGHT -> "Light"
                    ThemePreference.DARK -> "Dark"
                    ThemePreference.SYSTEM -> "System"
                },
                color = color,
                style = if (isSelected) AppType.labelMd else AppType.caption
            )
        }
    }
}

/** Full-width glass outlined danger button (design: radius 20, min-h 52, label-lg). */
@Composable
private fun SignOutButton(onClick: () -> Unit) {
    val g = LocalGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = GlassDims.ButtonHeight)
            .bounceClick(pressedScale = 0.97f, onClickLabel = "Sign out", onClick = onClick)
            .glass(g, RoundedCornerShape(GlassDims.CardRadius))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            tint = g.danger,
            modifier = Modifier.size(20.dp)
        )
        Text("Sign out", color = g.danger, style = AppType.labelLg)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Currency picker (design: settings-currency-picker)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CurrencyPickerDialog(
    currentSymbol: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val g = LocalGlass.current
    var pending by remember { mutableStateOf(currentSymbol) }
    val shape = RoundedCornerShape(GlassDims.CardRadius)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = GlassDims.MaxFormWidth)
                .fillMaxWidth()
                .clip(shape)
                .background(g.dialog)
                .background(g.glassBrush)
                .border(1.dp, g.borderBrush, shape)
                .padding(GlassDims.CardPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Country & currency", color = g.textPrimary, style = AppType.titleLg)
                Text(
                    "Amounts will format using your selected currency.",
                    color = g.textSecondary,
                    style = AppType.caption
                )
            }

            LazyColumn(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CountryCurrency.entries) { currency ->
                    CurrencyOption(
                        currency = currency,
                        selected = currency.symbol == pending,
                        onClick = { pending = currency.symbol }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                AppButton("Cancel", onDismiss, style = ButtonStyle.Text, height = 44.dp)
                SaveButton(onClick = { onSave(pending) })
            }
        }
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(GlassDims.FieldRadius))
            .background(g.primary)
            .bounceClick(pressedScale = 0.97f, onClickLabel = "Save", onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Save", color = g.onPrimary, style = AppType.labelLg)
    }
}

@Composable
private fun CurrencyOption(
    currency: CountryCurrency,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.RowRadius)
    val tileShape = RoundedCornerShape(GlassDims.BadgeRadius)
    val bg by animateColorAsState(
        if (selected) g.primaryContainer else Color.Transparent,
        tween(120),
        label = "currencyBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(
                if (selected) Modifier
                    .clip(shape)
                    .border(1.dp, g.primary, shape)
                else Modifier.glass(g, shape)
            )
            .background(bg)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .then(
                    if (selected) Modifier.clip(tileShape).background(g.selectedFill)
                    else Modifier.glass(g, tileShape, GlassLevel.Soft)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(currency.symbol, color = g.textPrimary, style = AppType.labelLg, maxLines = 1)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                currency.countryName(),
                color = g.textPrimary,
                style = AppType.bodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                currency.currencyName(),
                color = if (selected) g.textPrimary else g.textSecondary,
                style = AppType.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) g.primary else g.textSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

/** "India (₹)" → "India". */
private fun CountryCurrency.countryName(): String = displayName.substringBefore(" (").trim()

private fun CountryCurrency.isoCode(): String? = when (this) {
    CountryCurrency.INDIA -> "INR"
    CountryCurrency.USA -> "USD"
    CountryCurrency.UK -> "GBP"
    CountryCurrency.EUROPE -> "EUR"
    CountryCurrency.JAPAN -> "JPY"
    CountryCurrency.AUSTRALIA -> "AUD"
    CountryCurrency.CANADA -> "CAD"
    else -> null
}

private fun CountryCurrency.currencyName(): String = when (this) {
    CountryCurrency.INDIA -> "Indian Rupee (INR)"
    CountryCurrency.USA -> "US Dollar (USD)"
    CountryCurrency.UK -> "British Pound (GBP)"
    CountryCurrency.EUROPE -> "Euro (EUR)"
    CountryCurrency.JAPAN -> "Japanese Yen (JPY)"
    CountryCurrency.AUSTRALIA -> "Australian Dollar (AUD)"
    CountryCurrency.CANADA -> "Canadian Dollar (CAD)"
    else -> "Generic currency sign"
}

/** Caption for the settings row, e.g. "India (₹ INR)". */
private fun currencyRowCaption(symbol: String): String {
    val currency = CountryCurrency.entries.find { it.symbol == symbol } ?: return "Unknown ($symbol)"
    val code = currency.isoCode()
    return if (code != null) "${currency.countryName()} (${currency.symbol} $code)" else currency.displayName
}

private fun appVersionName(context: Context): String = runCatching {
    val pm = context.packageManager
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        pm.getPackageInfo(context.packageName, 0)
    }
    info.versionName
}.getOrNull().orEmpty()
