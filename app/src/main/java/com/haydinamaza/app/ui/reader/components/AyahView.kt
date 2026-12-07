package com.haydinamaza.app.ui.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import com.haydinamaza.app.domain.model.QAyah
import com.haydinamaza.app.domain.model.QWord
import com.haydinamaza.app.ui.reader.theme.AmiriQuranFontFamily
import com.haydinamaza.app.ui.reader.theme.ReaderActiveWordBg
import com.haydinamaza.app.ui.reader.theme.ReaderAyahNumberPurple
import com.haydinamaza.app.ui.reader.theme.ReaderTextDim

fun Int.toArabicDigits(): String =
    toString().map { c -> if (c in '0'..'9') ('٠' + (c - '0')) else c }.joinToString("")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahView(
    ayah: QAyah,
    activeWord: Int?,
    fontSize: Float,
    wordHighlightEnabled: Boolean,
    onWordClick: (QWord) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ayah.words.forEachIndexed { index, word ->
                val isActive = wordHighlightEnabled && index == activeWord
                val bgColor by animateColorAsState(
                    targetValue = if (isActive) ReaderActiveWordBg else Color.Transparent,
                    animationSpec = tween(durationMillis = 120),
                    label = "wordBg"
                )

                Text(
                    text = word.text,
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * 1.9f).sp,
                    color = if (isActive) Color.White else ReaderTextDim,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bgColor, RoundedCornerShape(50))
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(enabled = word.hasTiming) { onWordClick(word) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .semantics {
                            contentDescription = "${ayah.number}. ayet, kelime: ${word.text}"
                        }
                )
            }

            Text(
                text = "﴿${ayah.number.toArabicDigits()}﴾",
                fontFamily = AmiriQuranFontFamily,
                fontSize = (fontSize * 0.8f).sp,
                lineHeight = (fontSize * 1.9f).sp,
                color = ReaderAyahNumberPurple,
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .semantics {
                        contentDescription = "${ayah.number}. ayet sonu"
                    }
            )
        }
    }
}
