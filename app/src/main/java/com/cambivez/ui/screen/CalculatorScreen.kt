package com.cambivez.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cambivez.ui.component.*
import com.cambivez.ui.state.ActiveField
import com.cambivez.ui.state.formatAmount
import com.cambivez.ui.viewmodel.CalculatorViewModel
import java.time.format.DateTimeFormatter

private val NUMPAD_KEYS = listOf(
    listOf("1", "2", "3", "C"),
    listOf("4", "5", "6", "+"),
    listOf("7", "8", "9", "-"),
    listOf(",", "0", "⌫")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val formatter = remember { DateTimeFormatter.ofPattern("d MMM 'a las' HH:mm") }

    // ─── One-shot side effects ─────────────────────────────────────────────
    LaunchedEffect(state.copyToClipboardEvent) {
        state.copyToClipboardEvent?.let { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("CambiApp", text))
            snackbarHostState.showSnackbar("Copiado al portapapeles")
            viewModel.onCopyEventConsumed()
        }
    }

    LaunchedEffect(state.shareEvent) {
        state.shareEvent?.let { text ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir tasa"))
            viewModel.onShareEventConsumed()
        }
    }

    LaunchedEffect(state.ratesError) {
        state.ratesError?.let { error ->
            snackbarHostState.showSnackbar(error)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Calculadora",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    val rotation by rememberInfiniteTransition(label = "refresh").animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "refresh"
                    )

                    IconButton(
                        onClick = { viewModel.refresh() },
                        enabled = !state.isLoadingRates
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar tasas",
                            modifier = if (state.isLoadingRates) Modifier.rotate(rotation) else Modifier
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // ─── TOP field (Limited dynamically) ────────────────────
                AmountDisplay(
                    currency = state.fromCurrency,
                    amount = state.fromDisplay,
                    isActive = state.activeField == ActiveField.FROM,
                    onCurrencySelect = viewModel::setFromCurrency,
                    availableCurrencies = state.topCurrencies,
                    onTap = { viewModel.setActiveField(ActiveField.FROM) },
                    onCopy = viewModel::copyResult,
                    onShare = viewModel::shareResult
                )

                // ─── Swap button line ──────────────────────────────────────────
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                    SwapButton(onClick = viewModel.swapCurrencies)
                }

                // ─── BOTTOM field (Limited dynamically) ───────────────────────
                AmountDisplay(
                    currency = state.toCurrency,
                    amount = state.toDisplay,
                    isActive = state.activeField == ActiveField.TO,
                    onCurrencySelect = viewModel::setToCurrency,
                    availableCurrencies = state.bottomCurrencies,
                    onTap = { viewModel.setActiveField(ActiveField.TO) },
                    onCopy = viewModel::copyResult,
                    onShare = viewModel::shareResult
                )

                Spacer(Modifier.height(16.dp))

                // ─── Rate info text ──────────────────────────────────────────
                if (state.rates != null) {
                    val rate = state.rates!!.convert(1.0, state.fromCurrency, state.toCurrency)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "1 ${state.fromCurrency.code} = ${state.toCurrency.symbol} ${rate.formatAmount()}",
                            style = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Actualizado ${state.rates!!.updatedAt.format(formatter)}",
                            style = TextStyle(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            // ─── Numpad ───────────────────────────────────────────────────
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                NUMPAD_KEYS.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { key ->
                            NumpadKey(
                                label = key,
                                onClick = { viewModel.onKeyPress(key) },
                                isSpecial = key in listOf("C", "+", "-", "⌫"),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
