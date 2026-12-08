package com.kisakisakuran.app.ui.reader

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

object ReaderRoutes {
    const val SURAH_LIST = "reader/surahs"
    const val READER_BASE = "reader/surah"
    const val READER_PATTERN = "reader/surah/{surahNumber}?ayah={ayahNumber}"
    const val ABOUT = "reader/about"

    fun readerRoute(surahNumber: Int, ayahNumber: Int = 1): String =
        "$READER_BASE/$surahNumber?ayah=$ayahNumber"
}

fun NavGraphBuilder.readerNavGraph(navController: NavController) {
    composable(ReaderRoutes.SURAH_LIST) {
        SurahListScreen(
            onBack = { navController.popBackStack() },
            onSurahSelected = { surahNumber, ayahNumber ->
                navController.navigate(ReaderRoutes.readerRoute(surahNumber, ayahNumber))
            },
            onOpenAbout = { navController.navigate(ReaderRoutes.ABOUT) }
        )
    }

    composable(
        route = ReaderRoutes.READER_PATTERN,
        arguments = listOf(
            navArgument("surahNumber") { type = NavType.IntType },
            navArgument("ayahNumber") { type = NavType.IntType; defaultValue = 1 }
        )
    ) {
        ReaderScreen(
            onBack = { navController.popBackStack() },
            onOpenAbout = { navController.navigate(ReaderRoutes.ABOUT) },
            onNavigateToSurah = { nextSurah ->
                navController.navigate(ReaderRoutes.readerRoute(nextSurah, 1)) {
                    popUpTo(ReaderRoutes.SURAH_LIST)
                }
            }
        )
    }

    composable(ReaderRoutes.ABOUT) {
        AboutScreen(onBack = { navController.popBackStack() })
    }
}
