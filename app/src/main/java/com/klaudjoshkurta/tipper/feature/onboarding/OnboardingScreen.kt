package com.klaudjoshkurta.tipper.feature.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.klaudjoshkurta.tipper.core.ui.theme.TipperTheme
import com.klaudjoshkurta.tipper.core.ui.theme.TipperThemeTokens
import com.klaudjoshkurta.tipper.domain.model.TipConstants

@Composable
fun OnboardingRoute(
    onOnboardingCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onOnboardingCompleted()
        }
    }

    OnboardingScreen(
        uiState = uiState,
        onSelectDefaultTipPercent = viewModel::onSelectDefaultTipPercent,
        onGetStartedClicked = viewModel::onGetStartedClicked,
        modifier = modifier
    )
}

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onSelectDefaultTipPercent: (Int) -> Unit,
    onGetStartedClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        iconRes = R.drawable.ic_receipt,
                        contentDescription = null,
                        containerColor = colors.sky,
                        boxSize = 42.dp,
                        iconSize = 22.dp,
                        borderWidth = 2.5.dp
                    )
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                }

                NeoBrutalBadge(
                    text = stringResource(R.string.onboarding_welcome_badge),
                    containerColor = colors.lilac
                )
            }

            NeoBrutalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = colors.yellow,
                contentColor = colors.onAccent,
                borderWidth = 3.dp,
                shadowOffset = 5.dp,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkle),
                            contentDescription = null,
                            tint = colors.onAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.onboarding_hero_eyebrow),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onAccent
                        )
                    }

                    Text(
                        text = stringResource(R.string.onboarding_hero_title),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 32.sp,
                            lineHeight = 36.sp
                        ),
                        color = colors.onAccent
                    )

                    Text(
                        text = stringResource(R.string.onboarding_hero_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onAccent.copy(alpha = 0.85f)
                    )
                }
            }

            NeoBrutalCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OnboardingFeatureRow(
                        iconRes = R.drawable.ic_coins,
                        accentColor = colors.mint,
                        title = stringResource(R.string.onboarding_feature_math_title),
                        subtitle = stringResource(R.string.onboarding_feature_math_subtitle)
                    )
                    OnboardingFeatureRow(
                        iconRes = R.drawable.ic_users,
                        accentColor = colors.sky,
                        title = stringResource(R.string.onboarding_feature_split_title),
                        subtitle = stringResource(R.string.onboarding_feature_split_subtitle)
                    )
                    OnboardingFeatureRow(
                        iconRes = R.drawable.ic_clock_counter_clockwise,
                        accentColor = colors.lilac,
                        title = stringResource(R.string.onboarding_feature_history_title),
                        subtitle = stringResource(R.string.onboarding_feature_history_subtitle)
                    )
                }
            }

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
                            iconRes = R.drawable.ic_percent,
                            contentDescription = null,
                            containerColor = colors.coral,
                            boxSize = 32.dp,
                            iconSize = 18.dp
                        )
                        Text(
                            text = stringResource(R.string.onboarding_default_tip_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ink
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TipConstants.PresetPercentages.forEach { percent ->
                            val isSelected = uiState.selectedDefaultTipPercent == percent
                            NeoBrutalButton(
                                onClick = { onSelectDefaultTipPercent(percent) },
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
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            NeoBrutalButton(
                onClick = onGetStartedClicked,
                enabled = !uiState.isSaving,
                containerColor = colors.mint,
                contentColor = colors.onAccent,
                shadowOffset = 4.dp,
                cornerRadius = 10.dp,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_cta_start),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    @DrawableRes iconRes: Int,
    accentColor: Color,
    title: String,
    subtitle: String
) {
    val colors = TipperThemeTokens.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeoBrutalIconBox(
            iconRes = iconRes,
            contentDescription = null,
            containerColor = accentColor,
            boxSize = 38.dp,
            iconSize = 20.dp
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
        }
    }
}

@Preview(name = "Onboarding - Light", showSystemUi = true)
@Composable
private fun OnboardingScreenLightPreview() {
    TipperTheme(darkTheme = false) {
        OnboardingScreen(
            uiState = OnboardingUiState(selectedDefaultTipPercent = 18),
            onSelectDefaultTipPercent = {},
            onGetStartedClicked = {}
        )
    }
}

@Preview(name = "Onboarding - Dark", showSystemUi = true)
@Composable
private fun OnboardingScreenDarkPreview() {
    TipperTheme(darkTheme = true) {
        OnboardingScreen(
            uiState = OnboardingUiState(selectedDefaultTipPercent = 20),
            onSelectDefaultTipPercent = {},
            onGetStartedClicked = {}
        )
    }
}
