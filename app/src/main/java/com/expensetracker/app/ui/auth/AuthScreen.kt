package com.expensetracker.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassSnackbarHost
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass

@Composable
fun AuthScreen(
    onSignInSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val g = LocalGlass.current
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val reveal = rememberRevealWindow()

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> onSignInSuccess()
            is AuthUiState.Error -> {
                val result = snackbarHostState.showSnackbar(
                    message = (uiState as AuthUiState.Error).message,
                    actionLabel = "Retry"
                )
                viewModel.resetState()
                if (result == SnackbarResult.ActionPerformed) viewModel.signInWithGoogle(context)
            }
            else -> {}
        }
    }

    val isLoading = uiState is AuthUiState.Loading

    Scaffold(
        // Floats above the sign-in button (design: snackbar over the footer).
        snackbarHost = { GlassSnackbarHost(snackbarHostState, bottomOffset = 112.dp) },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        AdaptiveContent(
            modifier = Modifier
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            maxWidth = GlassDims.MaxFormWidth
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val minHeight = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minHeight)
                            .padding(horizontal = GlassDims.Gutter)
                            .padding(top = 16.dp, bottom = 32.dp)
                    ) {
                        // ── Brand & value props ──
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = true),
                            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically)
                        ) {
                            BrandBlock(Modifier.staggerIn(0, reveal))
                            Highlights(Modifier.staggerIn(1, reveal))
                        }

                        Spacer(Modifier.height(32.dp))

                        // ── Sign-in CTA ──
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggerIn(2, reveal),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GoogleSignInButton(
                                loading = isLoading,
                                onClick = { viewModel.signInWithGoogle(context) }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = g.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Your data is private & encrypted",
                                    color = g.textSecondary,
                                    style = AppType.caption,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 64dp primary tile with the wallet mark, app name and tagline. */
@Composable
private fun BrandBlock(modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(GlassDims.CardRadius))
                .background(g.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "Expense Tracker logo",
                tint = g.onPrimary,
                modifier = Modifier.size(32.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Expense Tracker",
                color = g.textPrimary,
                style = AppType.titleLg,
                textAlign = TextAlign.Center
            )
            Text(
                "Calm daily spending & monthly budgets",
                color = g.textSecondary,
                style = AppType.body,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Highlights(modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            HighlightRow(Icons.Rounded.PieChart, "See where your money goes", "Clear weekly and monthly breakdowns")
            HighlightRow(Icons.Rounded.Savings, "Stay ahead of monthly budgets", "Know what's left before you overspend")
            HighlightRow(Icons.Rounded.CloudDone, "Synced safely across devices", "Backed up to your Google account")
        }
    }
}

@Composable
private fun HighlightRow(icon: ImageVector, title: String, caption: String) {
    val g = LocalGlass.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(GlassDims.BadgeRadius))
                .background(g.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = g.textPrimary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = g.textPrimary, style = AppType.bodyStrong)
            Text(caption, color = g.textSecondary, style = AppType.caption)
        }
    }
}

/**
 * Design's Google button: glass surface, h52 radius 14, "G" mark + label. While signing in it
 * becomes a recessed, disabled well with a spinner and "Signing you in…".
 */
@Composable
private fun GoogleSignInButton(loading: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(GlassDims.ButtonHeight)
            .bounceClick(
                enabled = !loading,
                pressedScale = 0.97f,
                role = Role.Button,
                onClickLabel = "Continue with Google",
                onClick = onClick
            )
            .glass(g, shape, if (loading) GlassLevel.Soft else GlassLevel.Regular),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(120)) },
            label = "googleBtn"
        ) { isLoading ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = g.primary,
                        trackColor = Color.Transparent,
                        strokeWidth = 2.dp
                    )
                    Text("Signing you in…", color = g.textSecondary, style = AppType.labelLg)
                } else {
                    Icon(
                        imageVector = GoogleG,
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Continue with Google", color = g.textPrimary, style = AppType.labelLg)
                }
            }
        }
    }
}

/** Google's four-colour "G" (brand mark; colours are Google's, not theme tokens). */
private val GoogleG: ImageVector by lazy {
    ImageVector.Builder(
        name = "GoogleG",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes("M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"),
            fill = SolidColor(Color(0xFF4285F4))
        )
        addPath(
            pathData = addPathNodes("M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"),
            fill = SolidColor(Color(0xFF34A853))
        )
        addPath(
            pathData = addPathNodes("M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"),
            fill = SolidColor(Color(0xFFFBBC05))
        )
        addPath(
            pathData = addPathNodes("M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"),
            fill = SolidColor(Color(0xFFEA4335))
        )
    }.build()
}
