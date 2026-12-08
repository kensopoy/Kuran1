package com.kisakisakuran.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.kisakisakuran.app.ui.reader.ReaderRoutes
import com.kisakisakuran.app.ui.reader.readerNavGraph
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderBg
import com.kisakisakuran.app.ui.reader.theme.ReaderSurface
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* İzin verilmezse ses yine çalar, yalnızca bildirim görünmez */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askNotificationPermissionIfNeeded()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = ReaderAccentPurple,
                    background = ReaderBg,
                    surface = ReaderSurface
                )
            ) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = ReaderRoutes.SURAH_LIST
                ) {
                    readerNavGraph(navController)
                }
            }
        }
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
