package com.haydinamaza.app.ui.reader

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.ui.reader.theme.ReaderAyahNumberPurple
import com.haydinamaza.app.ui.reader.theme.ReaderBg
import com.haydinamaza.app.ui.reader.theme.ReaderTextDim
import com.haydinamaza.app.ui.reader.theme.ReaderTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ReaderBg,
        topBar = {
            TopAppBar(
                title = { Text("Hakkında ve Atıflar", color = Color.White, fontWeight = FontWeight.SemiBold) },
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
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Text(
                text = "Kur'an Metni ve Ses Zamanlamaları",
                color = ReaderAyahNumberPurple,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kur'an-ı Kerim metinleri, kelime ayrıştırmaları, kıraat ses dosyaları ve kelime bazlı zamanlama verileri Quran.com / Quran Foundation API v4 üzerinden sağlanmaktadır.",
                color = ReaderTextDim,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Yazı Tipi (Font)",
                color = ReaderAyahNumberPurple,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Amiri Quran (The Amiri Project Authors) — SIL Open Font License (OFL) 1.1 kapsamında kullanılmaktadır.",
                color = ReaderTextDim,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Haydi Namaza — Kur'an Oku Modülü",
                color = ReaderTextMuted,
                fontSize = 13.sp
            )
        }
    }
}
