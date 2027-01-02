package com.fxpulse.converter.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fxpulse.converter.R
import com.fxpulse.converter.data.model.CurrencyCatalog
import com.fxpulse.converter.data.model.CurrencyItem
import com.fxpulse.converter.ui.localization.AppStrings
import com.fxpulse.converter.ui.localization.LocalStrings
import com.fxpulse.converter.ui.viewmodel.AppLanguage
import com.fxpulse.converter.ui.viewmodel.AppSettings
import com.fxpulse.converter.ui.viewmodel.CurrencyInfoDetail
import com.fxpulse.converter.ui.viewmodel.CurrencyViewModel
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import kotlin.math.roundToInt

/**
 * Main (and only) screen of the FxPulse app.
 * Displays a top bar with live refresh status, a search bar to add/remove unlimited currencies
 * by country or ISO code, and a vertical list of simultaneously converted currency cards.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CurrencyConverterScreen(
    viewModel: CurrencyViewModel = viewModel()
) {
    // Collect the latest immutable UI state reactively from the ViewModel.
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val strings = LocalStrings.current
    val rateFormatter = remember { DecimalFormat("0.####") }

    // Whether the settings panel is open.
    var showSettings by remember { mutableStateOf(false) }

    // Localised "1 USD = 0.9431 EUR" style label for a currency card.
    fun unitRateLabel(code: String): String {
        if (code == uiState.baseCurrency) return strings.baseCurrency
        val rate = uiState.rates[code] ?: return strings.loadingRate
        // Isolate the rate expression so right-to-left languages keep it in reading order.
        return "\u2066" + strings.unitRate.format(uiState.baseCurrency, rateFormatter.format(rate), code) + "\u2069"
    }

    // While the app is open (foreground), check once a minute and auto-refresh when the last
    // successful sync is more than an hour old. The check also runs right away on open/resume.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                viewModel.refreshRatesIfStale()
                delay(60_000L)
            }
        }
    }

    // Milliseconds since the last successful refresh, re-computed every second.
    val refreshAgeMillis by produceState(initialValue = -1L, key1 = uiState.lastRefreshMillis) {
        val refreshedAt = uiState.lastRefreshMillis
        if (refreshedAt == null) {
            value = -1L
            return@produceState
        }
        while (true) {
            value = System.currentTimeMillis() - refreshedAt
            delay(1_000L)
        }
    }
    val refreshAgeLabel = remember(refreshAgeMillis, strings) {
        if (refreshAgeMillis < 0L) "" else formatRefreshAge(refreshAgeMillis, strings)
    }

    // Controls whether the full searchable currency picker list is expanded beneath the search bar.
    var isSearchExpanded by remember { mutableStateOf(false) }

    // Layout info for the active currency list, used to resolve drop targets while dragging.
    val listState = rememberLazyListState()

    // ISO code of the card currently being dragged, or null when no drag is in progress.
    var draggingCode by remember { mutableStateOf<String?>(null) }

    // Vertical offset (px) of the dragged card relative to its current slot in the list.
    val dragOffsetY = remember { mutableFloatStateOf(0f) }

    // Viewport-relative top of the dragged card. Tracked independently of the list layout so the
    // card stays under the finger even when a swap makes the list re-anchor its scroll position.
    val dragVisualTop = remember { mutableFloatStateOf(0f) }

    // Lets the clear (X) button on the base card put the caret straight back into the amount field.
    val baseAmountFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Promote a currency removes it from the scrolling list, which makes LazyColumn re-anchor by
    // item key and can leave the first row partially scrolled behind the pinned card. Snap to the
    // top whenever the base currency changes so the list always starts cleanly below the pinned one.
    LaunchedEffect(uiState.baseCurrency) {
        listState.scrollToItem(0)
    }

    // Keep the floating card glued to the finger while the list re-lays out after each swap.
    LaunchedEffect(draggingCode) {
        val code = draggingCode ?: return@LaunchedEffect
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == code }?.offset
        }.collect { slotOffset ->
            if (slotOffset != null) {
                dragOffsetY.floatValue = dragVisualTop.floatValue - slotOffset
            }
        }
    }

    fun onDragStart(code: String) {
        draggingCode = code
        dragOffsetY.floatValue = 0f
        dragVisualTop.floatValue = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == code }
            ?.offset
            ?.toFloat() ?: 0f
    }

    // Live reorder: whenever the dragged card crosses a neighbour, swap the two entries in the
    // ViewModel. Positions are tracked in viewport coordinates and the translation is re-derived
    // from the current layout slot on every frame, so the card keeps following the finger.
    fun onDragDelta(code: String, deltaY: Float) {
        val layoutInfo = listState.layoutInfo
        val draggedInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == code } ?: return

        dragVisualTop.floatValue += deltaY
        val draggedCenter = dragVisualTop.floatValue + draggedInfo.size / 2f

        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { info ->
            info.key != code &&
                draggedCenter >= info.offset &&
                draggedCenter < info.offset + info.size
        }

        if (targetInfo != null) {
            val targetCode = targetInfo.key as? String
            val order = viewModel.uiState.value.selectedCodes
            val fromIndex = order.indexOf(code)
            val toIndex = if (targetCode != null) order.indexOf(targetCode) else -1
            if (fromIndex >= 0 && toIndex >= 0 && fromIndex != toIndex) {
                // LazyColumn re-anchors its scroll position by item key whenever the first visible
                // item changes, which would shift (and clip) the whole list mid-drag. Capture the
                // current scroll position and re-request it so the swap leaves the viewport alone.
                val keepIndex = listState.firstVisibleItemIndex
                val keepOffset = listState.firstVisibleItemScrollOffset
                viewModel.moveCurrency(fromIndex, toIndex)
                listState.requestScrollToItem(keepIndex, keepOffset)
            }
        }

        dragOffsetY.floatValue = dragVisualTop.floatValue - draggedInfo.offset
    }

    fun onDragEnd(code: String) {
        if (draggingCode == code) {
            draggingCode = null
            dragOffsetY.floatValue = 0f
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_app_logo),
                            contentDescription = "FxPulse Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FxPulse",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.lastRateUpdate.format(
                                    refreshAgeLabel.ifEmpty { strings.notYet }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = { viewModel.refreshRates() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = strings.refreshLiveRates
                            )
                        }
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = strings.settings
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            // Surface any network or API error banner cleanly without blocking conversions.
            val refreshError = uiState.refreshError
            AnimatedVisibility(visible = refreshError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val detail = refreshError?.detail ?: strings.connectionError
                    val message = if (refreshError?.hasSavedRates == true) {
                        strings.refreshFailedSaved.format(detail)
                    } else {
                        strings.refreshFailed.format(detail)
                    }
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            if (isSearchExpanded) {
                // Search mode: the results take over the space above the bottom search field so
                // the field itself always stays visible above the IME when the keyboard opens.
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(
                            items = uiState.filteredCatalog,
                            key = { "search_${it.code}" }
                        ) { currency ->
                            val isSelected = uiState.selectedCodes.contains(currency.code)
                            SearchCurrencyRow(
                                item = currency,
                                isSelected = isSelected,
                                onToggle = { viewModel.toggleCurrencySelection(currency.code) }
                            )
                            HorizontalDivider(thickness = 0.5.dp)
                        }
                    }
                }
            } else {
                // Quick shortcuts that set the base amount to common values (top, above the list).
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.quickSet,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    listOf("1", "10", "100", "1000").forEach { rawAmount ->
                        OutlinedButton(
                            onClick = { viewModel.onBaseAmountChanged(rawAmount) },
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = formatAmountWithCommas(rawAmount),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                // Pinned card for the selected (base) currency. Tapping another currency promotes it
                // here, and this card stays visible while the rest of the list scrolls.
                val baseItem = uiState.allCurrencies.find { it.code == uiState.baseCurrency }
                    ?: CurrencyCatalog.getOrFallback(uiState.baseCurrency)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp)
                ) {
                    CurrencyConversionCard(
                        item = baseItem,
                        isBase = true,
                        amountDisplay = uiState.baseAmountInput,
                        unitRateLabel = unitRateLabel(uiState.baseCurrency),
                        infoDetail = settings.infoDetail,
                        canRemove = true,
                        isDragging = false,
                        dragOffsetProvider = { 0f },
                        showDragHandle = false,
                        amountFocusRequester = baseAmountFocusRequester,
                        onSelectBase = {},
                        onBaseAmountChange = { viewModel.onBaseAmountChanged(it) },
                        // On the base card the X clears the amount instead of removing the currency,
                        // then re-enters active editing: focus the field and bring the keyboard up.
                        onRemove = {
                            viewModel.onBaseAmountChanged("")
                            focusManager.clearFocus()
                            baseAmountFocusRequester.requestFocus()
                            keyboardController?.show()
                        },
                        onDragStart = {},
                        onDragDelta = {},
                        onDragEnd = {}
                    )
                }

                // Vertical list of the remaining currencies converting simultaneously.
                LazyColumn(
                    state = listState,
                    // Scrolling is disabled while a card is being dragged so the gesture cannot be
                    // stolen by the list and the drag math never has to compensate for scrolling.
                    userScrollEnabled = draggingCode == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.selectedCodes.filter { it != uiState.baseCurrency },
                        key = { it }
                    ) { code ->
                        val item = uiState.allCurrencies.find { it.code == code }
                            ?: CurrencyCatalog.getOrFallback(code)
                        val isDragging = draggingCode == code

                        CurrencyConversionCard(
                            item = item,
                            isBase = false,
                            amountDisplay = viewModel.getFormattedConversion(code),
                            unitRateLabel = unitRateLabel(code),
                            infoDetail = settings.infoDetail,
                            canRemove = uiState.selectedCodes.size > 1,
                            isDragging = isDragging,
                            dragOffsetProvider = { if (isDragging) dragOffsetY.floatValue else 0f },
                            onSelectBase = { viewModel.onBaseCurrencySelected(code) },
                            onBaseAmountChange = { viewModel.onBaseAmountChanged(it) },
                            onRemove = { viewModel.toggleCurrencySelection(code) },
                            onDragStart = { onDragStart(code) },
                            onDragDelta = { deltaY -> onDragDelta(code, deltaY) },
                            onDragEnd = { onDragEnd(code) }
                        )
                    }
                }

                // Hint row above the search field.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                    )
                }
            }

            // Search bar at the very bottom for adding/removing currencies by country or ISO code.
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = {
                    viewModel.onSearchQueryChanged(it)
                    // Automatically expand the picker list as soon as the user begins typing.
                    isSearchExpanded = it.isNotBlank()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                placeholder = { Text(strings.addNewCurrency) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty() || isSearchExpanded) {
                        IconButton(
                            onClick = {
                                viewModel.onSearchQueryChanged("")
                                isSearchExpanded = false
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = strings.clearSearch)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onDarkThemeChange = viewModel::updateDarkTheme,
            onFontScaleChange = viewModel::updateFontScale,
            onInfoDetailChange = viewModel::updateInfoDetail,
            onLanguageChange = viewModel::updateLanguage,
            onDismiss = { showSettings = false }
        )
    }
}

private const val REPO_URL = "https://github.com/dorianmeric/FxPulse"

/**
 * Full-screen settings panel: theme, font size, currency info level and an about section.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDialog(
    settings: AppSettings,
    onDarkThemeChange: (Boolean) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onInfoDetailChange: (CurrencyInfoDetail) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var languageMenuOpen by remember { mutableStateOf(false) }

    // Font size under the finger, snapped to 10% steps. Only committed to the app when the slider
    // is released, so dragging does not re-scale (and flicker) the whole app on every movement.
    var dragFontScale by remember { mutableFloatStateOf(settings.fontScale) }
    LaunchedEffect(settings.fontScale) { dragFontScale = settings.fontScale }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // A Dialog is its own window and gets the system density, not the app-wide font scale
        // provided by FxPulseTheme, so apply the committed scale here explicitly.
        val dialogDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = dialogDensity.density,
                fontScale = dialogDensity.fontScale * settings.fontScale
            )
        ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        title = { Text(strings.settings) },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.back
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        // Keeps the slider thumb clear of the system back-gesture edge when set to 20%.
                        .padding(horizontal = 26.dp, vertical = 12.dp)
                ) {
                    SectionTitle(strings.appearance)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.darkTheme, style = MaterialTheme.typography.bodyLarge)
                            if (settings.darkTheme == null) {
                                Text(
                                    text = strings.followingSystem,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Switch(
                            checked = settings.darkTheme ?: isSystemInDarkTheme(),
                            onCheckedChange = onDarkThemeChange
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.fontSize, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "${(dragFontScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = dragFontScale,
                        onValueChange = { dragFontScale = AppSettings.snapFontScale(it) },
                        onValueChangeFinished = { onFontScaleChange(dragFontScale) },
                        valueRange = AppSettings.MIN_FONT_SCALE..AppSettings.MAX_FONT_SCALE
                    )
                    // Live sample of the size currently under the finger. Scaled relative to the
                    // committed app scale so it previews the exact result of releasing the slider.
                    val density = LocalDensity.current
                    val previewRatio = if (settings.fontScale > 0f) dragFontScale / settings.fontScale else 1f
                    CompositionLocalProvider(
                        LocalDensity provides Density(density.density, density.fontScale * previewRatio)
                    ) {
                        Text(
                            text = strings.unitRate.format("USD", "0.9431", "EUR"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    Text(
                        text = strings.fontSizeHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    SectionTitle(strings.language)
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { languageMenuOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = settings.language.nativeName,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                        DropdownMenu(
                            expanded = languageMenuOpen,
                            onDismissRequest = { languageMenuOpen = false }
                        ) {
                            AppLanguage.entries.forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language.nativeName) },
                                    onClick = {
                                        languageMenuOpen = false
                                        onLanguageChange(language)
                                    },
                                    trailingIcon = {
                                        if (language == settings.language) {
                                            Icon(Icons.Default.Check, contentDescription = null)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    SectionTitle(strings.currencyInfo)
                    Text(
                        text = strings.currencyInfoHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    listOf(
                        CurrencyInfoDetail.NOTHING to strings.infoNothing,
                        CurrencyInfoDetail.COUNTRY to strings.infoCountry,
                        CurrencyInfoDetail.CURRENCY_NAME to strings.infoCurrencyName,
                        CurrencyInfoDetail.COUNTRY_AND_NAME to strings.infoCountryAndName
                    ).forEach { (option, label) ->
                        val selected = settings.infoDetail == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { onInfoDetailChange(option) }
                                )
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    SectionTitle(strings.about)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("FxPulse 1.0.0", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = strings.aboutDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val uriHandler = LocalUriHandler.current
                    Text(
                        text = REPO_URL,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            runCatching { uriHandler.openUri(REPO_URL) }
                        }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

/**
 * Compact row inside the expandable search card for toggling currencies into or out of the main list.
 */
@Composable
private fun SearchCurrencyRow(
    item: CurrencyItem,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = item.flag, fontSize = 22.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${item.code} • ${item.name}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.country,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        val strings = LocalStrings.current
        Icon(
            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
            contentDescription = if (isSelected) strings.selected else strings.addCurrency,
            tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Individual card representing one active currency.
 * When [isBase] is true, displays an editable numeric text field; otherwise displays the live converted amount.
 */
@Composable
private fun CurrencyConversionCard(
    item: CurrencyItem,
    isBase: Boolean,
    amountDisplay: String,
    unitRateLabel: String,
    infoDetail: CurrencyInfoDetail = CurrencyInfoDetail.COUNTRY,
    canRemove: Boolean,
    isDragging: Boolean,
    dragOffsetProvider: () -> Float,
    showDragHandle: Boolean = true,
    amountFocusRequester: FocusRequester? = null,
    onSelectBase: () -> Unit,
    onBaseAmountChange: (String) -> Unit,
    onRemove: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val strings = LocalStrings.current
    val shape = RoundedCornerShape(16.dp)
    // Same stroke width for every card; only the colour marks the active base currency.
    val border = BorderStroke(
        width = 1.dp,
        color = if (isBase) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
    ) {
        // Dotted/dashed empty spot showing where the dragged currency will end up.
        if (isDragging) {
            val dashColor = MaterialTheme.colorScheme.secondary
            val placeholderFill = lerp(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.secondaryContainer,
                0.2f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(placeholderFill, shape)
                    .drawBehind {
                        drawRoundRect(
                            color = dashColor,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            )
                        )
                    }
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = dragOffsetProvider() }
                .clickable { onSelectBase() },
            shape = shape,
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = if (isBase) {
                    // Opaque blend of the emerald container over the background: a translucent
                    // container colour makes the elevation shadow bleed through and paint a
                    // visible rectangle around the card's content.
                    lerp(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer,
                        0.25f
                    )
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isBase) 3.dp else 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // Half-height vertical padding keeps each currency row compact.
                    .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Drag handle: press and drag to re-order the active currencies.
                // Hidden on the pinned base card, which cannot be re-ordered.
                if (showDragHandle) {
                    val currentOnDragStart by rememberUpdatedState(onDragStart)
                    val currentOnDragDelta by rememberUpdatedState(onDragDelta)
                    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
                    val dragState = rememberDraggableState { delta -> currentOnDragDelta(delta) }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            // startDragImmediately claims the gesture on touch-down so the surrounding
                            // LazyColumn never starts scrolling instead of the drag.
                            .draggable(
                                state = dragState,
                                orientation = Orientation.Vertical,
                                startDragImmediately = true,
                                onDragStarted = { currentOnDragStart() },
                                onDragStopped = { currentOnDragEnd() }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = LocalStrings.current.dragToReorder.format(item.code),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                }

                Text(text = item.flag, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.code,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    when (infoDetail) {
                        CurrencyInfoDetail.NOTHING -> Unit
                        CurrencyInfoDetail.COUNTRY -> Text(
                            text = item.country,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        CurrencyInfoDetail.CURRENCY_NAME -> Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        CurrencyInfoDetail.COUNTRY_AND_NAME -> {
                            Text(
                                text = item.country,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = unitRateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isBase) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                    )
                }

                if (isBase) {
                    AmountInputField(
                        rawValue = amountDisplay,
                        onRawValueChange = onBaseAmountChange,
                        focusRequester = amountFocusRequester,
                        modifier = Modifier.width(132.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier.padding(end = 4.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = amountDisplay,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (canRemove) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isBase) {
                                strings.clearAmount
                            } else {
                                strings.removeCurrency.format(item.code)
                            },
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Numeric amount editor that groups thousands with commas while the user types.
 * The ViewModel keeps the raw, comma-free value so parsing stays trivial.
 *
 * Built on [BasicTextField] so the base amount has exactly the same text size and
 * height as the read-only amounts of the other cards (selecting a currency must not
 * change the card's height).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmountInputField(
    rawValue: String,
    onRawValueChange: (String) -> Unit,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val formatted = formatAmountWithCommas(rawValue)
    var fieldValue by remember { mutableStateOf(TextFieldValue(formatted, TextRange(formatted.length))) }
    val focusManager = LocalFocusManager.current

    // The caret should only blink while the user is actually editing, i.e. while the keyboard is up.
    // Focus can outlive the keyboard (e.g. after dismissing it with Back), which would otherwise
    // leave a blinking caret sitting in the field.
    val isEditing = WindowInsets.isImeVisible

    // When the keyboard goes away, drop focus as well so the cursor handle does not linger.
    LaunchedEffect(isEditing) {
        if (!isEditing) focusManager.clearFocus()
    }

    // Adopt values set from outside the field (shortcut buttons, base switch, recalculation).
    LaunchedEffect(formatted) {
        if (fieldValue.text != formatted) {
            fieldValue = TextFieldValue(formatted, TextRange(formatted.length))
        }
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { proposed ->
            val raw = sanitizeAmountInput(proposed.text)
            val formattedNew = formatAmountWithCommas(raw)
            // Keep the caret next to the same digit it was touching before re-formatting.
            val significantBeforeCursor = proposed.text
                .take(proposed.selection.start.coerceIn(0, proposed.text.length))
                .count { it.isDigit() || it == '.' }
            fieldValue = TextFieldValue(
                text = formattedNew,
                selection = TextRange(cursorPositionAfter(significantBeforeCursor, formattedNew))
            )
            if (raw != rawValue) onRawValueChange(raw)
        },
        modifier = if (focusRequester != null) modifier.focusRequester(focusRequester) else modifier,
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        cursorBrush = SolidColor(
            if (isEditing) MaterialTheme.colorScheme.primary else Color.Transparent
        )
    )
}

/**
 * Formats the age of the last refresh using only its highest unit (seconds, minutes, hours or days)
 * in the active language.
 */
private fun formatRefreshAge(ageMillis: Long, strings: AppStrings): String {
    val totalSeconds = ageMillis.coerceAtLeast(0L) / 1000L
    return when {
        totalSeconds < 60L -> strings.agoSeconds.format(totalSeconds)
        totalSeconds < 3600L -> strings.agoMinutes.format(totalSeconds / 60L)
        totalSeconds < 86_400L -> strings.agoHours.format(totalSeconds / 3600L)
        else -> strings.agoDays.format(totalSeconds / 86_400L)
    }
}

/**
 * Strips everything except digits and a single decimal point from user input.
 */
private fun sanitizeAmountInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) {
        filtered
    } else {
        filtered.substring(0, firstDot + 1) + filtered.substring(firstDot + 1).replace(".", "")
    }
}

/**
 * Formats a raw amount ("1234567.5") as "1,234,567.5", leaving the decimal part exactly as typed
 * so a trailing dot or trailing zeros are not swallowed mid-edit.
 */
private fun formatAmountWithCommas(raw: String): String {
    if (raw.isEmpty()) return ""
    val dotIndex = raw.indexOf('.')
    return if (dotIndex < 0) {
        groupThousands(raw)
    } else {
        groupThousands(raw.substring(0, dotIndex)) + "." + raw.substring(dotIndex + 1)
    }
}

private fun groupThousands(digits: String): String {
    if (digits.length <= 3) return digits
    val builder = StringBuilder(digits.length + digits.length / 3)
    val leading = digits.length % 3
    if (leading > 0) {
        builder.append(digits, 0, leading)
    }
    var index = if (leading > 0) leading else 0
    while (index < digits.length) {
        if (builder.isNotEmpty()) builder.append(',')
        builder.append(digits, index, index + 3)
        index += 3
    }
    return builder.toString()
}

/**
 * Maps a count of significant characters (digits and decimal point) back to a caret offset in the
 * comma-formatted string.
 */
private fun cursorPositionAfter(significantCount: Int, formatted: String): Int {
    if (significantCount <= 0) return 0
    var seen = 0
    for (index in formatted.indices) {
        val char = formatted[index]
        if (char.isDigit() || char == '.') {
            seen++
            if (seen == significantCount) return index + 1
        }
    }
    return formatted.length
}
