package com.kisakisakuran.app.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kisakisakuran.app.domain.model.SurahInfo
import com.kisakisakuran.app.ui.reader.theme.AmiriQuranFontFamily
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderAyahNumberPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderBg
import com.kisakisakuran.app.ui.reader.theme.ReaderSurface
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim
import com.kisakisakuran.app.ui.reader.theme.ReaderTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahListScreen(
    onBack: () -> Unit,
    onSurahSelected: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SurahListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = ReaderBg,
        topBar = {
            TopAppBar(
                title = { Text("Kısa Kısa Kur'ân", color = Color.White, fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReaderBg),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Geri dön" }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Hakkında ve atıflar" }
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ReaderTextDim)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Kaldığın yerden devam et kartı
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable {
                        onSurahSelected(uiState.lastSurahNumber, uiState.lastAyahNumber)
                    },
                colors = CardDefaults.cardColors(containerColor = ReaderSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = ReaderAyahNumberPurple
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kaldığın Yerden Devam Et", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Sure ${uiState.lastSurahNumber} • Ayet ${uiState.lastAyahNumber}",
                            color = ReaderTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Sure adı veya numarası ara...", color = ReaderTextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ReaderTextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = ReaderAccentPurple,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedContainerColor = ReaderSurface,
                    unfocusedContainerColor = ReaderSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val content = uiState.contentState) {
                is SurahListContentState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ReaderAccentPurple)
                    }
                }
                is SurahListContentState.Error -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(content.message, color = ReaderTextDim)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.loadSurahs(forceRefresh = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = ReaderAccentPurple)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Tekrar Dene")
                            }
                        }
                    }
                }
                is SurahListContentState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(content.surahs, key = { it.number }) { surah ->
                            SurahRow(
                                surah = surah,
                                onClick = { onSurahSelected(surah.number, 1) }
                            )
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRow(
    surah: SurahInfo,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                contentDescription = "${surah.number}. sure ${surah.nameTurkish}, ${surah.versesCount} ayet"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(ReaderSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.number.toString(),
                    color = ReaderAyahNumberPurple,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(surah.nameTurkish, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text("${surah.versesCount} ayet", color = ReaderTextMuted, fontSize = 12.sp)
            }
        }

        Text(
            text = surah.nameArabic,
            fontFamily = AmiriQuranFontFamily,
            color = ReaderTextDim,
            fontSize = 22.sp
        )
    }
}
