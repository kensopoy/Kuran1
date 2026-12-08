package com.kisakisakuran.app.ui.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisakisakuran.app.domain.model.QAyah
import com.kisakisakuran.app.domain.model.QWord
import com.kisakisakuran.app.ui.reader.theme.AmiriQuranFontFamily
import com.kisakisakuran.app.ui.reader.theme.ReaderAyahNumberPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim
import com.kisakisakuran.app.ui.reader.theme.ReaderTextMuted
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

fun Int.toArabicDigits(): String =
    toString().map { c -> if (c in '0'..'9') ('٠' + (c - '0')) else c }.joinToString("")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahView(
    ayah: QAyah,
    activeWord: Int?,
    fontSize: Float,
    wordHighlightEnabled: Boolean,
    showTranslation: Boolean,
    onWordClick: (QWord) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val wordBounds = remember(ayah.number) { mutableStateMapOf<Int, Rect>() }

    val animX = remember { Animatable(0f) }
    val animY = remember { Animatable(0f) }
    val animW = remember { Animatable(0f) }
    val animH = remember { Animatable(0f) }
    val animAlpha = remember { Animatable(0f) }

    val targetRect = if (wordHighlightEnabled && activeWord != null) wordBounds[activeWord] else null

    LaunchedEffect(targetRect) {
        if (targetRect != null) {
            val glideSpec = spring<Float>(dampingRatio = 0.85f, stiffness = 280f)
            if (animAlpha.value < 0.05f) {
                animX.snapTo(targetRect.left)
                animY.snapTo(targetRect.top)
                animW.snapTo(targetRect.width)
                animH.snapTo(targetRect.height)
                animAlpha.animateTo(1f, tween(140))
            } else {
                launch { animX.animateTo(targetRect.left, glideSpec) }
                launch { animY.animateTo(targetRect.top, glideSpec) }
                launch { animW.animateTo(targetRect.width, glideSpec) }
                launch { animH.animateTo(targetRect.height, glideSpec) }
            }
        } else {
            animAlpha.animateTo(0f, tween(150))
        }
    }

    val spotlightBrush = remember {
        Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (animAlpha.value > 0.01f && animW.value > 0f && animH.value > 0f) {
                    Box(
                        modifier = Modifier
                            .absoluteOffset { IntOffset(animX.value.roundToInt(), animY.value.roundToInt()) }
                            .size(
                                width = with(density) { animW.value.toDp() },
                                height = with(density) { animH.value.toDp() }
                            )
                            .graphicsLayer { alpha = animAlpha.value }
                            .background(spotlightBrush, RoundedCornerShape(14.dp))
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(14.dp)
                            )
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ayah.words.forEachIndexed { index, word ->
                        val isActive = wordHighlightEnabled && index == activeWord
                        val textColor by animateColorAsState(
                            targetValue = if (isActive) Color.White else ReaderTextDim,
                            animationSpec = tween(120),
                            label = "wordColor"
                        )

                        Text(
                            text = word.text,
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.55f).sp,
                            color = textColor,
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    wordBounds[index] = coords.boundsInParent()
                                }
                                .clickable(
                                    enabled = word.hasTiming,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onWordClick(word) }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .semantics {
                                    contentDescription = "${ayah.number}. ayet, kelime: ${word.text}"
                                }
                        )
                    }

                    Text(
                        text = "﴿${ayah.number.toArabicDigits()}﴾",
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = (fontSize * 0.78f).sp,
                        lineHeight = (fontSize * 1.55f).sp,
                        softWrap = false,
                        maxLines = 1,
                        color = ReaderAyahNumberPurple,
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .semantics {
                                contentDescription = "${ayah.number}. ayet sonu"
                            }
                    )
                }
            }
        }

        if (showTranslation && !ayah.translationText.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${ayah.number}. ${ayah.translationText}",
                color = ReaderTextMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}
