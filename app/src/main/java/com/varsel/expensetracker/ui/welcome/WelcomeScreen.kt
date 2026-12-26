package com.varsel.expensetracker.ui.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class WelcomeSlide(
    val eyebrow: String,
    val title: String,
    val description: String,
    val mainIcon: ImageVector,
    val leftIcon: ImageVector,
    val rightIcon: ImageVector,
    val accentRole: SlideAccentRole
)

private enum class SlideAccentRole {
    PRIMARY,
    SECONDARY,
    TERTIARY
}

private val welcomeSlides = listOf(
    WelcomeSlide(
        eyebrow = "PRIVACY FIRST",
        title = "100% Offline & Private",
        description = "Your statements, balances, and transactions never leave your device—always encrypted locally with optional Biometric Lock and Screen Privacy.",
        mainIcon = Icons.Rounded.Shield,
        leftIcon = Icons.Rounded.Lock,
        rightIcon = Icons.Rounded.VisibilityOff,
        accentRole = SlideAccentRole.PRIMARY
    ),
    WelcomeSlide(
        eyebrow = "FAST CAPTURE",
        title = "Effortless Entry & Import",
        description = "Import bank PDF statements in seconds, calculate directly inside the built-in keypad, and log faster with launcher shortcuts or the home widget.",
        mainIcon = Icons.Rounded.DocumentScanner,
        leftIcon = Icons.Rounded.Calculate,
        rightIcon = Icons.Rounded.Widgets,
        accentRole = SlideAccentRole.SECONDARY
    ),
    WelcomeSlide(
        eyebrow = "FULL PICTURE",
        title = "Clarity on Every Rupee",
        description = "Budgets, savings goals, loan EMIs, recurring bills, and insightful spending reports brought together in one calm place.",
        mainIcon = Icons.Rounded.PieChart,
        leftIcon = Icons.Rounded.Savings,
        rightIcon = Icons.Rounded.AccountBalance,
        accentRole = SlideAccentRole.TERTIARY
    )
)

@Composable
fun WelcomeScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { welcomeSlides.size })
    val scope = rememberCoroutineScope()
    val isLastSlide = pagerState.currentPage == welcomeSlides.lastIndex

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar with subtle brand mark and Skip action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Varsel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )

                    AnimatedVisibility(
                        visible = !isLastSlide,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        TextButton(
                            onClick = onComplete,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("welcome_skip_button")
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Swipeable 3-slide pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("welcome_pager")
                ) { page ->
                    val slide = welcomeSlides[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)

                    WelcomeSlideContent(
                        slide = slide,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val scale = 1f - (pageOffset * 0.06f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (pageOffset * 0.35f)
                            }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Animated pill page indicator dots
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .semantics {
                            contentDescription = "Slide ${pagerState.currentPage + 1} of ${welcomeSlides.size}"
                        },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(welcomeSlides.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 28.dp else 8.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "welcome_dot_width"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            },
                            label = "welcome_dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Full-width pill primary CTA
                Button(
                    onClick = {
                        if (isLastSlide) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("welcome_cta_button")
                ) {
                    AnimatedContent(
                        targetState = isLastSlide,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "welcome_cta_label"
                    ) { last ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (last) "Get Started" else "Next",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!last) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun WelcomeSlideContent(
    slide: WelcomeSlide,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor: Color
    val onContainerColor: Color
    val haloTint: Color

    when (slide.accentRole) {
        SlideAccentRole.PRIMARY -> {
            containerColor = colorScheme.primaryContainer
            onContainerColor = colorScheme.onPrimaryContainer
            haloTint = colorScheme.primary
        }
        SlideAccentRole.SECONDARY -> {
            containerColor = colorScheme.secondaryContainer
            onContainerColor = colorScheme.onSecondaryContainer
            haloTint = colorScheme.secondary
        }
        SlideAccentRole.TERTIARY -> {
            containerColor = colorScheme.tertiaryContainer
            onContainerColor = colorScheme.onTertiaryContainer
            haloTint = colorScheme.tertiary
        }
    }

    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Layered tonal expressive hero composition (adapts to Light/Dark/Dynamic/AMOLED)
        Box(
            modifier = Modifier
                .size(240.dp)
                .semantics { contentDescription = slide.title },
            contentAlignment = Alignment.Center
        ) {
            // Soft outer halo ring
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                haloTint.copy(alpha = 0.14f),
                                haloTint.copy(alpha = 0.03f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Secondary concentric ring
            Surface(
                shape = CircleShape,
                color = containerColor.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, haloTint.copy(alpha = 0.16f)),
                modifier = Modifier.size(164.dp)
            ) {}

            // Center hero squircle card
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = containerColor,
                border = BorderStroke(1.5.dp, haloTint.copy(alpha = 0.28f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(116.dp)
                    .rotate(-4f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = slide.mainIcon,
                        contentDescription = null,
                        tint = onContainerColor,
                        modifier = Modifier
                            .size(56.dp)
                            .rotate(4f)
                    )
                }
            }

            // Orbiting left badge
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 18.dp, y = (-34).dp)
                    .rotate(-10f)
                    .size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = slide.leftIcon,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier
                            .size(26.dp)
                            .rotate(10f)
                    )
                }
            }

            // Orbiting right badge
            Surface(
                shape = CircleShape,
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-18).dp, y = 26.dp)
                    .size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = slide.rightIcon,
                        contentDescription = null,
                        tint = haloTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Subtle eyebrow pill
        Surface(
            shape = CircleShape,
            color = containerColor.copy(alpha = 0.65f)
        ) {
            Text(
                text = slide.eyebrow,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                color = onContainerColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = slide.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = slide.description,
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
