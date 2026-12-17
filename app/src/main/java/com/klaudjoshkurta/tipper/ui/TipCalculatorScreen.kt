package com.klaudjoshkurta.tipper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.tipper.R
import com.klaudjoshkurta.tipper.calculator.MaxSplitCount
import com.klaudjoshkurta.tipper.calculator.MinSplitCount
import com.klaudjoshkurta.tipper.calculator.PresetTipPercentages
import com.klaudjoshkurta.tipper.calculator.TipCalculationResult
import com.klaudjoshkurta.tipper.calculator.TipCalculatorState
import com.klaudjoshkurta.tipper.calculator.formatCurrency
import com.klaudjoshkurta.tipper.calculator.formatTipPercent
import com.klaudjoshkurta.tipper.calculator.sanitizeBillInput
import com.klaudjoshkurta.tipper.calculator.sanitizeTipPercentInput
import com.klaudjoshkurta.tipper.ui.components.NeoBrutalButton
import com.klaudjoshkurta.tipper.ui.components.NeoBrutalCard
import com.klaudjoshkurta.tipper.ui.components.NeoBrutalIconBox
import com.klaudjoshkurta.tipper.ui.components.NeoBrutalSwitch
import com.klaudjoshkurta.tipper.ui.theme.TipperTheme
import com.klaudjoshkurta.tipper.ui.theme.TipperThemeTokens

@Composable
fun TipCalculatorRoute(
    modifier: Modifier = Modifier
) {
    var state by rememberSaveable(stateSaver = TipCalculatorState.Saver) {
        mutableStateOf(TipCalculatorState())
    }

    TipCalculatorScreen(
        state = state,
        onBillInputChange = { raw ->
            state = state.copy(billInput = sanitizeBillInput(raw))
        },
        onClearBillInput = {
            state = state.copy(billInput = "")
        },
        onSelectPresetTip = { percent ->
            state = state.copy(
                selectedPresetPercent = percent,
                isCustomTipSelected = false
            )
        },
        onSelectCustomTip = {
            state = state.copy(isCustomTipSelected = true)
        },
        onCustomTipInputChange = { raw ->
            state = state.copy(
                isCustomTipSelected = true,
                customTipInput = sanitizeTipPercentInput(raw)
            )
        },
        onDecrementSplit = {
            state = state.copy(splitCount = (state.splitCount - 1).coerceAtLeast(MinSplitCount))
        },
        onIncrementSplit = {
            state = state.copy(splitCount = (state.splitCount + 1).coerceAtMost(MaxSplitCount))
        },
        onRoundUpChange = { roundUp ->
            state = state.copy(roundUpTip = roundUp)
        },
        onReset = {
            state = TipCalculatorState()
        },
        modifier = modifier
    )
}

@Composable
fun TipCalculatorScreen(
    state: TipCalculatorState,
    onBillInputChange: (String) -> Unit,
    onClearBillInput: () -> Unit,
    onSelectPresetTip: (Int) -> Unit,
    onSelectCustomTip: () -> Unit,
    onCustomTipInputChange: (String) -> Unit,
    onDecrementSplit: () -> Unit,
    onIncrementSplit: () -> Unit,
    onRoundUpChange: (Boolean) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val result = state.calculation

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TipperHeader(
                canReset = state.canReset,
                onReset = {
                    focusManager.clearFocus()
                    onReset()
                }
            )

            TipSummaryCard(
                result = result,
                splitCount = state.splitCount
            )

            BillAmountCard(
                billInput = state.billInput,
                onBillInputChange = onBillInputChange,
                onClearBillInput = onClearBillInput,
                onDone = { focusManager.clearFocus() }
            )

            TipPercentageCard(
                selectedPresetPercent = state.selectedPresetPercent,
                isCustomTipSelected = state.isCustomTipSelected,
                customTipInput = state.customTipInput,
                activeTipPercent = state.activeTipPercent,
                onSelectPresetTip = { percent ->
                    focusManager.clearFocus()
                    onSelectPresetTip(percent)
                },
                onSelectCustomTip = onSelectCustomTip,
                onCustomTipInputChange = onCustomTipInputChange,
                onDone = { focusManager.clearFocus() }
            )

            SplitBillCard(
                splitCount = state.splitCount,
                onDecrement = onDecrementSplit,
                onIncrement = onIncrementSplit
            )

            RoundUpCard(
                roundUpTip = state.roundUpTip,
                onRoundUpChange = onRoundUpChange
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun TipperHeader(
    canReset: Boolean,
    onReset: () -> Unit
) {
    val colors = TipperThemeTokens.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeoBrutalIconBox(
                iconRes = R.drawable.ic_receipt,
                contentDescription = null,
                containerColor = colors.sky,
                boxSize = 42.dp,
                iconSize = 22.dp,
                borderWidth = 2.5.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.header_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Box(
                    modifier = Modifier
                        .background(color = colors.lilac, shape = RoundedCornerShape(4.dp))
                        .border(1.5.dp, colors.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = stringResource(R.string.header_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onAccent
                    )
                }
            }
        }

        NeoBrutalButton(
            onClick = onReset,
            enabled = canReset,
            containerColor = colors.coral,
            contentColor = colors.onAccent,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrows_clockwise),
                contentDescription = stringResource(R.string.reset_calculator),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TipSummaryCard(
    result: TipCalculationResult,
    splitCount: Int
) {
    val colors = TipperThemeTokens.colors
    val isSplit = splitCount > 1
    val primaryAmount = formatCurrency(if (isSplit) result.totalPerPerson else result.totalAmount)
    val heroFontSize = when {
        primaryAmount.length > 13 -> 28.sp
        primaryAmount.length > 10 -> 34.sp
        else -> 40.sp
    }

    NeoBrutalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = colors.yellow,
        contentColor = colors.onAccent,
        borderWidth = 3.dp,
        shadowOffset = 5.dp,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_coins),
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(
                            if (isSplit) R.string.summary_per_person else R.string.summary_total_to_pay
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onAccent
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isSplit) {
                        SummaryBadge(
                            text = stringResource(R.string.badge_split_count, splitCount),
                            containerColor = colors.sky
                        )
                    }
                    if (result.wasRoundedUp) {
                        SummaryBadge(
                            text = stringResource(R.string.badge_rounded_up),
                            containerColor = colors.mint
                        )
                    }
                }
            }

            Text(
                text = primaryAmount,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = heroFontSize,
                    lineHeight = heroFontSize * 1.08f
                ),
                color = colors.onAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(
                thickness = 2.5.dp,
                color = colors.border
            )

            if (isSplit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatItem(
                        label = stringResource(R.string.summary_tip_per_person),
                        value = formatCurrency(result.tipPerPerson),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatItem(
                        label = stringResource(R.string.summary_total_tip),
                        value = formatCurrency(result.tipAmount),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatItem(
                        label = stringResource(R.string.summary_total_bill),
                        value = formatCurrency(result.totalAmount),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SummaryStatItem(
                        label = stringResource(R.string.summary_bill),
                        value = formatCurrency(result.billAmount),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatItem(
                        label = stringResource(
                            R.string.summary_tip_format,
                            formatTipPercent(result.tipPercent)
                        ),
                        value = formatCurrency(result.tipAmount),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryBadge(
    text: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    Box(
        modifier = modifier
            .background(color = containerColor, shape = RoundedCornerShape(6.dp))
            .border(width = 2.dp, color = colors.border, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onAccent
        )
    }
}

@Composable
private fun SummaryStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onAccent.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
            color = colors.onAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BillAmountCard(
    billInput: String,
    onBillInputChange: (String) -> Unit,
    onClearBillInput: () -> Unit,
    onDone: () -> Unit
) {
    val colors = TipperThemeTokens.colors
    val inputShape = RoundedCornerShape(8.dp)

    NeoBrutalCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeoBrutalIconBox(
                    iconRes = R.drawable.ic_receipt,
                    contentDescription = null,
                    containerColor = colors.sky,
                    boxSize = 32.dp,
                    iconSize = 18.dp
                )
                Text(
                    text = stringResource(R.string.section_bill_amount),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = colors.canvas, shape = inputShape)
                    .border(width = 2.5.dp, color = colors.border, shape = inputShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_currency_dollar),
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(24.dp)
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (billInput.isEmpty()) {
                        Text(
                            text = stringResource(R.string.bill_placeholder),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                            color = colors.inkMuted.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = billInput,
                        onValueChange = onBillInputChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 28.sp,
                            color = colors.ink
                        ),
                        cursorBrush = SolidColor(colors.ink),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onDone() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (billInput.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(color = colors.coral, shape = RoundedCornerShape(6.dp))
                            .border(2.dp, colors.border, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(
                                role = Role.Button,
                                onClick = onClearBillInput
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_x),
                            contentDescription = stringResource(R.string.clear_bill_amount),
                            tint = colors.onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TipPercentageCard(
    selectedPresetPercent: Int,
    isCustomTipSelected: Boolean,
    customTipInput: String,
    activeTipPercent: Double,
    onSelectPresetTip: (Int) -> Unit,
    onSelectCustomTip: () -> Unit,
    onCustomTipInputChange: (String) -> Unit,
    onDone: () -> Unit
) {
    val colors = TipperThemeTokens.colors
    val firstRowPresets = PresetTipPercentages.take(3)
    val secondRowPresets = PresetTipPercentages.drop(3)
    val activePercentFormatted = formatTipPercent(activeTipPercent)

    NeoBrutalCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeoBrutalIconBox(
                        iconRes = R.drawable.ic_percent,
                        contentDescription = null,
                        containerColor = colors.mint,
                        boxSize = 32.dp,
                        iconSize = 18.dp
                    )
                    Text(
                        text = stringResource(R.string.section_tip_percentage),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                }

                SummaryBadge(
                    text = activePercentFormatted,
                    containerColor = if (isCustomTipSelected) colors.coral else colors.yellow,
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = "Tip rate $activePercentFormatted"
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                firstRowPresets.forEach { percent ->
                    val isSelected = !isCustomTipSelected && selectedPresetPercent == percent
                    NeoBrutalButton(
                        onClick = { onSelectPresetTip(percent) },
                        containerColor = if (isSelected) colors.yellow else colors.canvas,
                        contentColor = if (isSelected) colors.onAccent else colors.ink,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = isSelected }
                    ) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                secondRowPresets.forEach { percent ->
                    val isSelected = !isCustomTipSelected && selectedPresetPercent == percent
                    NeoBrutalButton(
                        onClick = { onSelectPresetTip(percent) },
                        containerColor = if (isSelected) colors.yellow else colors.canvas,
                        contentColor = if (isSelected) colors.onAccent else colors.ink,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = isSelected }
                    ) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                NeoBrutalButton(
                    onClick = onSelectCustomTip,
                    containerColor = if (isCustomTipSelected) colors.coral else colors.canvas,
                    contentColor = if (isCustomTipSelected) colors.onAccent else colors.ink,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { selected = isCustomTipSelected }
                ) {
                    Text(
                        text = stringResource(R.string.tip_custom),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }

            AnimatedVisibility(
                visible = isCustomTipSelected,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val inputShape = RoundedCornerShape(8.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.canvas, shape = inputShape)
                        .border(width = 2.5.dp, color = colors.border, shape = inputShape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (customTipInput.isEmpty()) {
                            Text(
                                text = stringResource(R.string.custom_tip_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.inkMuted.copy(alpha = 0.65f)
                            )
                        }
                        BasicTextField(
                            value = customTipInput,
                            onValueChange = onCustomTipInputChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.ink),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onDone() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_percent),
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SplitBillCard(
    splitCount: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val colors = TipperThemeTokens.colors

    NeoBrutalCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                NeoBrutalIconBox(
                    iconRes = R.drawable.ic_users,
                    contentDescription = null,
                    containerColor = colors.lilac,
                    boxSize = 36.dp,
                    iconSize = 20.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.section_split_bill),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                    Text(
                        text = if (splitCount == 1) {
                            stringResource(R.string.split_single_person)
                        } else {
                            stringResource(R.string.split_multiple_people, splitCount)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeoBrutalButton(
                    onClick = onDecrement,
                    enabled = splitCount > MinSplitCount,
                    containerColor = colors.canvas,
                    contentColor = colors.ink,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_minus),
                        contentDescription = stringResource(R.string.decrease_split),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .widthIn(min = 34.dp)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = splitCount.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink,
                        textAlign = TextAlign.Center
                    )
                }

                NeoBrutalButton(
                    onClick = onIncrement,
                    enabled = splitCount < MaxSplitCount,
                    containerColor = colors.sky,
                    contentColor = colors.onAccent,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_plus),
                        contentDescription = stringResource(R.string.increase_split),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundUpCard(
    roundUpTip: Boolean,
    onRoundUpChange: (Boolean) -> Unit
) {
    val colors = TipperThemeTokens.colors

    NeoBrutalCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                NeoBrutalIconBox(
                    iconRes = R.drawable.ic_arrow_up,
                    contentDescription = null,
                    containerColor = if (roundUpTip) colors.mint else colors.canvas,
                    iconTint = if (roundUpTip) colors.onAccent else colors.ink,
                    boxSize = 36.dp,
                    iconSize = 20.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.section_round_up),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                    Text(
                        text = stringResource(R.string.round_up_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            NeoBrutalSwitch(
                checked = roundUpTip,
                onCheckedChange = onRoundUpChange
            )
        }
    }
}

@Preview(name = "Light - Populated Split & Round Up", showSystemUi = true)
@Composable
private fun TipCalculatorScreenPopulatedPreview() {
    TipperTheme(darkTheme = false) {
        TipCalculatorScreen(
            state = TipCalculatorState(
                billInput = "128.45",
                selectedPresetPercent = 18,
                splitCount = 4,
                roundUpTip = true
            ),
            onBillInputChange = {},
            onClearBillInput = {},
            onSelectPresetTip = {},
            onSelectCustomTip = {},
            onCustomTipInputChange = {},
            onDecrementSplit = {},
            onIncrementSplit = {},
            onRoundUpChange = {},
            onReset = {}
        )
    }
}

@Preview(name = "Light - Custom Tip Single Bill", showSystemUi = true)
@Composable
private fun TipCalculatorScreenCustomTipPreview() {
    TipperTheme(darkTheme = false) {
        TipCalculatorScreen(
            state = TipCalculatorState(
                billInput = "64.00",
                isCustomTipSelected = true,
                customTipInput = "22.5",
                splitCount = 1,
                roundUpTip = false
            ),
            onBillInputChange = {},
            onClearBillInput = {},
            onSelectPresetTip = {},
            onSelectCustomTip = {},
            onCustomTipInputChange = {},
            onDecrementSplit = {},
            onIncrementSplit = {},
            onRoundUpChange = {},
            onReset = {}
        )
    }
}

@Preview(name = "Dark - Populated", showSystemUi = true)
@Composable
private fun TipCalculatorScreenDarkPreview() {
    TipperTheme(darkTheme = true) {
        TipCalculatorScreen(
            state = TipCalculatorState(
                billInput = "85.50",
                selectedPresetPercent = 20,
                splitCount = 2,
                roundUpTip = false
            ),
            onBillInputChange = {},
            onClearBillInput = {},
            onSelectPresetTip = {},
            onSelectCustomTip = {},
            onCustomTipInputChange = {},
            onDecrementSplit = {},
            onIncrementSplit = {},
            onRoundUpChange = {},
            onReset = {}
        )
    }
}
