package com.fxpulse.converter.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fxpulse.converter.R
import com.fxpulse.converter.data.model.CurrencyCatalog
import com.fxpulse.converter.data.model.CurrencyItem
import com.fxpulse.converter.ui.viewmodel.CurrencyViewModel

/**
 * Main (and only) screen of the FxPulse app.
 * Displays a top bar with live refresh status, a search bar to add/remove unlimited currencies
 * by country or ISO code, and a vertical list of simultaneously converted currency cards.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(
    viewModel: CurrencyViewModel = viewModel()
) {
    // Collect the latest immutable UI state reactively from the ViewModel.
    val uiState by viewModel.uiState.collectAsState()

    // Controls whether the full searchable currency picker list is expanded beneath the search bar.
    var isSearchExpanded by remember { mutableStateOf(false) }

    // Layout info for the active currency list, used to resolve drop targets while dragging.
    val listState = rememberLazyListState()

    // ISO code of the card currently being dragged, or null when no drag is in progress.
    var draggingCode by remember { mutableStateOf<String?>(null) }

    // Vertical offset (px) of the dragged card relative to its current slot in the list.
    val dragOffsetY = remember { mutableFloatStateOf(0f) }

    // Live reorder: whenever the dragged card crosses a neighbour, swap the two entries in the
    // ViewModel and compensate the drag offset so the card keeps following the finger smoothly.
    fun onDragDelta(code: String, deltaY: Float) {
        dragOffsetY.floatValue += deltaY

        val layoutInfo = listState.layoutInfo
        val draggedInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == code } ?: return
        val draggedCenter = draggedInfo.offset + draggedInfo.size / 2f + dragOffsetY.floatValue

        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { info ->
            info.key != code &&
                draggedCenter >= info.offset &&
                draggedCenter < info.offset + info.size
        } ?: return

        val targetCode = targetInfo.key as? String ?: return
        val order = viewModel.uiState.value.selectedCodes
        val fromIndex = order.indexOf(code)
        val toIndex = order.indexOf(targetCode)
        if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return

        viewModel.moveCurrency(fromIndex, toIndex)
        // The dragged slot just jumped to the neighbour's position; offset the jump so the card
        // stays visually where the pointer left it.
        dragOffsetY.floatValue -= (targetInfo.offset - draggedInfo.offset).toFloat()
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
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.lastRefreshDisplay,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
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
                                contentDescription = "Refresh live rates"
                            )
                        }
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
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Vertical list of all selected currencies converting simultaneously.
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.selectedCodes,
                    key = { it }
                ) { code ->
                    val item = uiState.allCurrencies.find { it.code == code }
                        ?: CurrencyCatalog.getOrFallback(code)
                    val isBase = code == uiState.baseCurrency
                    val isDragging = draggingCode == code

                    CurrencyConversionCard(
                        item = item,
                        isBase = isBase,
                        amountDisplay = if (isBase) uiState.baseAmountInput else viewModel.getFormattedConversion(code),
                        unitRateLabel = viewModel.getUnitRateLabel(code),
                        canRemove = uiState.selectedCodes.size > 1,
                        isDragging = isDragging,
                        dragOffsetProvider = { if (isDragging) dragOffsetY.floatValue else 0f },
                        onSelectBase = { viewModel.onBaseCurrencySelected(code) },
                        onBaseAmountChange = { viewModel.onBaseAmountChanged(it) },
                        onRemove = { viewModel.toggleCurrencySelection(code) },
                        onDragStart = {
                            draggingCode = code
                            dragOffsetY.floatValue = 0f
                        },
                        onDragDelta = { deltaY -> onDragDelta(code, deltaY) },
                        onDragEnd = {
                            if (draggingCode == code) {
                                draggingCode = null
                                dragOffsetY.floatValue = 0f
                            }
                        }
                    )
                }
            }

            // Quick shortcuts that set the base amount to common values.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick set",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                )
                listOf("1", "1000", "1000000").forEach { rawAmount ->
                    OutlinedButton(
                        onClick = { viewModel.onBaseAmountChanged(rawAmount) },
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = formatAmountWithCommas(rawAmount),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Summary header (bottom) showing how many currencies are actively converting.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Currencies (${uiState.selectedCodes.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tap to set base • drag to reorder",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                )
            }

            // Expandable search results section: opens upward from the bottom search field.
            AnimatedVisibility(visible = isSearchExpanded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 4.dp),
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
                placeholder = { Text("Search country or ISO code (e.g., Japan, SGD)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty() || isSearchExpanded) {
                        IconButton(
                            onClick = {
                                viewModel.onSearchQueryChanged("")
                                isSearchExpanded = false
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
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
        Icon(
            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
            contentDescription = if (isSelected) "Selected" else "Add currency",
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
    canRemove: Boolean,
    isDragging: Boolean,
    dragOffsetProvider: () -> Float,
    onSelectBase: () -> Unit,
    onBaseAmountChange: (String) -> Unit,
    onRemove: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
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
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f), shape)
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
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isBase) 3.dp else 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Drag handle: press and drag to re-order the active currencies.
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .pointerInput(item.code) {
                            detectDragGestures(
                                onDragStart = { onDragStart() },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount.y)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = "Drag ${item.code} to reorder",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))
                Text(text = item.flag, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.code,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.country,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                            contentDescription = "Remove ${item.code}",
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
@Composable
private fun AmountInputField(
    rawValue: String,
    onRawValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatted = formatAmountWithCommas(rawValue)
    var fieldValue by remember { mutableStateOf(TextFieldValue(formatted, TextRange(formatted.length))) }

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
        modifier = modifier,
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                innerTextField()
            }
        }
    )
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
