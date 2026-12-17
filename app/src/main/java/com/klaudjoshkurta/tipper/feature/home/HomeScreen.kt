package com.klaudjoshkurta.tipper.feature.home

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.tipper.R
import com.klaudjoshkurta.tipper.core.ui.components.NeoBrutalBadge
import com.klaudjoshkurta.tipper.core.ui.components.NeoBrutalButton
import com.klaudjoshkurta.tipper.core.ui.components.NeoBrutalCard
import com.klaudjoshkurta.tipper.core.ui.components.NeoBrutalIconBox
import com.klaudjoshkurta.tipper.core.ui.components.NeoBrutalSwitch
import com.klaudjoshkurta.tipper.core.ui.format.formatCurrency
import com.klaudjoshkurta.tipper.core.ui.format.formatTipPercent
import com.klaudjoshkurta.tipper.core.ui.theme.TipperTheme
import com.klaudjoshkurta.tipper.core.ui.theme.TipperThemeTokens
import com.klaudjoshkurta.tipper.domain.model.TipCalculation
import com.klaudjoshkurta.tipper.domain.model.TipConstants
import com.klaudjoshkurta.tipper.domain.model.TipRecord

@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onBillInputChange = viewModel::onBillInputChange,
        onClearBillInput = viewModel::onClearBillInput,
        onSelectPresetTip = viewModel::onSelectPresetTip,
        onSelectCustomTip = viewModel::onSelectCustomTip,
        onCustomTipInputChange = viewModel::onCustomTipInputChange,
        onDecrementSplit = viewModel::onDecrementSplit,
        onIncrementSplit = viewModel::onIncrementSplit,
        onRoundUpChange = viewModel::onRoundUpChange,
        onSaveCalculation = viewModel::onSaveCalculation,
        onDeleteTipRecord = viewModel::onDeleteTipRecord,
        onReset = viewModel::onReset,
        modifier = modifier
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onBillInputChange: (String) -> Unit,
    onClearBillInput: () -> Unit,
    onSelectPresetTip: (Int) -> Unit,
    onSelectCustomTip: () -> Unit,
    onCustomTipInputChange: (String) -> Unit,
    onDecrementSplit: () -> Unit,
    onIncrementSplit: () -> Unit,
    onRoundUpChange: (Boolean) -> Unit,
    onSaveCalculation: () -> Unit,
    onDeleteTipRecord: (Long) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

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
            HomeHeader(
                canReset = uiState.canReset,
                onReset = {
                    focusManager.clearFocus()
                    onReset()
                }
            )

            TipSummaryCard(
                result = uiState.calculation,
                splitCount = uiState.splitCount
            )

            BillAmountCard(
                billInput = uiState.billInput,
                onBillInputChange = onBillInputChange,
                onClearBillInput = onClearBillInput,
                onDone = { focusManager.clearFocus() }
            )

            TipPercentageCard(
                selectedPresetPercent = uiState.selectedPresetPercent,
                isCustomTipSelected = uiState.isCustomTipSelected,
                customTipInput = uiState.customTipInput,
                activeTipPercent = uiState.activeTipPercent,
                onSelectPresetTip = { percent ->
                    focusManager.clearFocus()
                    onSelectPresetTip(percent)
                },
                onSelectCustomTip = onSelectCustomTip,
                onCustomTipInputChange = onCustomTipInputChange,
                onDone = { focusManager.clearFocus() }
            )

            SplitBillCard(
                splitCount = uiState.splitCount,
                onDecrement = onDecrementSplit,
                onIncrement = onIncrementSplit
            )

            RoundUpCard(
                roundUpTip = uiState.roundUpTip,
                onRoundUpChange = onRoundUpChange
            )

            NeoBrutalButton(
                onClick = {
                    focusManager.clearFocus()
                    onSaveCalculation()
                },
                enabled = uiState.canSave,
                containerColor = if (uiState.justSaved) colors.yellow else colors.mint,
                contentColor = colors.onAccent,
                shadowOffset = 4.dp,
                cornerRadius = 10.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bookmark_simple),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            if (uiState.justSaved) {
                                R.string.action_saved_calculation
                            } else {
                                R.string.action_save_calculation
                            }
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            RecentTipsCard(
                recentTips = uiState.recentTips,
                onDeleteTipRecord = onDeleteTipRecord
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HomeHeader(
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
    result: TipCalculation,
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
                        NeoBrutalBadge(
                            text = stringResource(R.string.badge_split_count, splitCount),
                            containerColor = colors.sky
                        )
                    }
                    if (result.wasRoundedUp) {
                        NeoBrutalBadge(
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
    val firstRowPresets = TipConstants.PresetPercentages.take(3)
    val secondRowPresets = TipConstants.PresetPercentages.drop(3)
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

                NeoBrutalBadge(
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
                    enabled = splitCount > TipConstants.MinSplitCount,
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
                    enabled = splitCount < TipConstants.MaxSplitCount,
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

@Composable
private fun RecentTipsCard(
    recentTips: List<TipRecord>,
    onDeleteTipRecord: (Long) -> Unit
) {
    val colors = TipperThemeTokens.colors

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
                        iconRes = R.drawable.ic_clock_counter_clockwise,
                        contentDescription = null,
                        containerColor = colors.yellow,
                        boxSize = 32.dp,
                        iconSize = 18.dp
                    )
                    Text(
                        text = stringResource(R.string.section_recent_tips),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                }

                if (recentTips.isNotEmpty()) {
                    NeoBrutalBadge(
                        text = recentTips.size.toString(),
                        containerColor = colors.sky
                    )
                }
            }

            if (recentTips.isEmpty()) {
                Text(
                    text = stringResource(R.string.recent_tips_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentTips.forEach { record ->
                        RecentTipRow(
                            record = record,
                            onDelete = { onDeleteTipRecord(record.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTipRow(
    record: TipRecord,
    onDelete: () -> Unit
) {
    val colors = TipperThemeTokens.colors
    val rowShape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = colors.canvas, shape = rowShape)
            .border(width = 2.dp, color = colors.border, shape = rowShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = formatCurrency(record.totalAmount),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                text = if (record.splitCount > 1) {
                    stringResource(
                        R.string.recent_tip_detail_split,
                        formatCurrency(record.billAmount),
                        formatTipPercent(record.tipPercent),
                        record.splitCount,
                        formatCurrency(record.totalPerPerson)
                    )
                } else {
                    stringResource(
                        R.string.recent_tip_detail_single,
                        formatCurrency(record.billAmount),
                        formatCurrency(record.tipAmount),
                        formatTipPercent(record.tipPercent)
                    )
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        NeoBrutalButton(
            onClick = onDelete,
            containerColor = colors.coral,
            contentColor = colors.onAccent,
            shadowOffset = 2.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_trash),
                contentDescription = stringResource(R.string.delete_tip_record),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(name = "Home - Light Populated & History", showSystemUi = true)
@Composable
private fun HomeScreenPopulatedPreview() {
    TipperTheme(darkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                billInput = "128.45",
                selectedPresetPercent = 18,
                splitCount = 4,
                roundUpTip = true,
                calculation = TipCalculation(
                    billAmount = 128.45,
                    tipPercent = 18.0,
                    tipAmount = 24.0,
                    totalAmount = 152.45,
                    splitCount = 4,
                    tipPerPerson = 6.0,
                    totalPerPerson = 38.11,
                    wasRoundedUp = true
                ),
                recentTips = listOf(
                    TipRecord(
                        id = 1L,
                        billAmount = 85.50,
                        tipPercent = 20.0,
                        tipAmount = 17.10,
                        totalAmount = 102.60,
                        splitCount = 2,
                        roundUpTip = false,
                        createdAtMillis = 1L
                    )
                )
            ),
            onBillInputChange = {},
            onClearBillInput = {},
            onSelectPresetTip = {},
            onSelectCustomTip = {},
            onCustomTipInputChange = {},
            onDecrementSplit = {},
            onIncrementSplit = {},
            onRoundUpChange = {},
            onSaveCalculation = {},
            onDeleteTipRecord = {},
            onReset = {}
        )
    }
}

@Preview(name = "Home - Dark Mode", showSystemUi = true)
@Composable
private fun HomeScreenDarkPreview() {
    TipperTheme(darkTheme = true) {
        HomeScreen(
            uiState = HomeUiState(
                billInput = "85.50",
                selectedPresetPercent = 20,
                splitCount = 2,
                calculation = TipCalculation(
                    billAmount = 85.50,
                    tipPercent = 20.0,
                    tipAmount = 17.10,
                    totalAmount = 102.60,
                    splitCount = 2,
                    tipPerPerson = 8.55,
                    totalPerPerson = 51.30,
                    wasRoundedUp = false
                )
            ),
            onBillInputChange = {},
            onClearBillInput = {},
            onSelectPresetTip = {},
            onSelectCustomTip = {},
            onCustomTipInputChange = {},
            onDecrementSplit = {},
            onIncrementSplit = {},
            onRoundUpChange = {},
            onSaveCalculation = {},
            onDeleteTipRecord = {},
            onReset = {}
        )
    }
}
