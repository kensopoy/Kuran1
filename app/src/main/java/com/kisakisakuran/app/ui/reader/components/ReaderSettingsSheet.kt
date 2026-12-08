package com.kisakisakuran.app.ui.reader.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisakisakuran.app.domain.model.DefaultReciters
import com.kisakisakuran.app.domain.model.ReaderSettings
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPink
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderSurface
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim
import com.kisakisakuran.app.ui.reader.theme.ReaderTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    settings: ReaderSettings,
    onDismiss: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onWordHighlightChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onReciterSelect: (Int) -> Unit,
    onOpenAbout: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ReaderSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Okuyucu Ayarları", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Yazı Boyutu", color = ReaderTextDim, fontSize = 15.sp)
                Text("${settings.fontSizeSp.toInt()} sp", color = ReaderAccentPurple, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.fontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 24f..48f,
                colors = SliderDefaults.colors(thumbColor = ReaderAccentPink, activeTrackColor = ReaderAccentPurple)
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { onWordHighlightChange(!settings.wordHighlightEnabled) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Okuma Işığı (Kelime Takibi)", color = ReaderTextDim, fontSize = 15.sp)
                Switch(
                    checked = settings.wordHighlightEnabled,
                    onCheckedChange = onWordHighlightChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ReaderAccentPurple)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { onShowTranslationChange(!settings.showTranslation) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Türkçe Meal Göster", color = ReaderTextDim, fontSize = 15.sp)
                Switch(
                    checked = settings.showTranslation,
                    onCheckedChange = onShowTranslationChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ReaderAccentPurple)
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(Modifier.height(12.dp))

            Text("Kıraat / Okuyucu Seçimi", color = ReaderTextDim, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            DefaultReciters.list.forEach { reciter ->
                val selected = reciter.id == settings.reciterId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onReciterSelect(reciter.id) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onReciterSelect(reciter.id) },
                        colors = RadioButtonDefaults.colors(selectedColor = ReaderAccentPurple, unselectedColor = ReaderTextMuted)
                    )
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(reciter.nameTurkish, color = Color.White, fontSize = 14.sp)
                        Text(reciter.style, color = ReaderTextMuted, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            TextButton(
                onClick = { onDismiss(); onOpenAbout() },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Hakkında ve Veri Atıfları", color = ReaderAccentPurple)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
