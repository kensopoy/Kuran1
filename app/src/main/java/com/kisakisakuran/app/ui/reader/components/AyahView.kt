package com.kisakisakuran.app.ui.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisakisakuran.app.domain.model.QAyah
import com.kisakisakuran.app.domain.model.QWord
import com.kisakisakuran.app.ui.reader.theme.AmiriQuranFontFamily
import com.kisakisakuran.app.ui.reader.theme.ReaderAyahNumberPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim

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
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ayah.words.forEachIndexed { index, word ->
                val isActive = wordHighlightEnabled && index == activeWord
                val bgColor by animateColorAsState(
                    targetValue = if (isActive) Color.White.copy(alpha = 0.24f) else Color.Transparent,
                    animationSpec = tween(durationMillis = 140),
                    label = "wordBg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isActive) Color.White else ReaderTextDim,
                    animationSpec = tween(durationMillis = 140),
                    label = "wordColor"
                )

                Text(
                    text = word.text,
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * 1.55f).sp,
                    color = textColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor, RoundedCornerShape(12.dp))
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
