package com.museo.egipto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.museo.egipto.data.SeccionId

import com.museo.egipto.ui.screens.ArticleScreen
import com.museo.egipto.ui.screens.GalleryScreen
import com.museo.egipto.ui.screens.HomeScreen
import com.museo.egipto.ui.screens.SectionScreen
import com.museo.egipto.ui.screens.SettingsScreen
import com.museo.egipto.ui.screens.VideoScreen
import com.museo.egipto.ui.theme.MuseumTheme

class MainActivity : ComponentActivity() {

    private val vm: MuseoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // El audio solo suena con la app en primer plano
        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> vm.onAppForeground()
                Lifecycle.Event.ON_STOP -> vm.onAppBackground()
                else -> Unit
            }
        })

        setContent {
            val settings by vm.settings.collectAsState()
            MuseumTheme(settings) {
                val nav = rememberNavController()
                MuseumNavHost(nav, vm, Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            }
        }
    }
}

private object Routes {
    const val HOME = "inicio"
    const val SECCION = "sala/{section}"
    const val ARTICULO = "articulo/{section}/{index}"
    const val GALERIA = "galeria/{section}/{index}"
    const val VIDEO = "video/{doc}"
    const val AJUSTES = "ajustes"

    fun seccion(id: SeccionId) = "sala/${id.name}"
    fun articulo(id: SeccionId, index: Int) = "articulo/${id.name}/$index"
    fun galeria(id: SeccionId, index: Int) = "galeria/${id.name}/$index"
    fun video(doc: String) = "video/$doc"
}

@androidx.compose.runtime.Composable
private fun MuseumNavHost(nav: NavHostController, vm: MuseoViewModel, modifier: Modifier) {
    val sectionArg = navArgument("section") { type = NavType.StringType }
    val indexArg = navArgument("index") { type = NavType.IntType }
    val openSettings: () -> Unit = { nav.navigate(Routes.AJUSTES) { launchSingleTop = true } }
    val back: () -> Unit = { nav.popBackStack() }

    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        modifier = modifier,
        enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                onOpenSection = { nav.navigate(Routes.seccion(it)) },
                onOpenVideo = { nav.navigate(Routes.video(it)) },
                onOpenSettings = openSettings
            )
        }
        composable(Routes.SECCION, arguments = listOf(sectionArg)) { entry ->
            val id = SeccionId.valueOf(entry.arguments?.getString("section") ?: SeccionId.VIDA_COTIDIANA.name)
            SectionScreen(
                vm = vm,
                sectionId = id,
                onBack = back,
                onOpenArticle = { nav.navigate(Routes.articulo(id, it)) },
                onOpenGallery = { nav.navigate(Routes.galeria(id, it)) },
                onOpenVideo = { nav.navigate(Routes.video(it)) },
                onOpenSettings = openSettings
            )
        }
        composable(Routes.ARTICULO, arguments = listOf(sectionArg, indexArg)) { entry ->
            val id = SeccionId.valueOf(entry.arguments?.getString("section") ?: SeccionId.VIDA_COTIDIANA.name)
            ArticleScreen(
                vm = vm,
                sectionId = id,
                startIndex = entry.arguments?.getInt("index") ?: 0,
                onBack = back,
                onOpenGallery = { nav.navigate(Routes.galeria(id, it)) },
                onOpenSettings = openSettings
            )
        }
        composable(
            Routes.GALERIA,
            arguments = listOf(sectionArg, indexArg),
            enterTransition = { fadeIn() },
            popExitTransition = { fadeOut() }
        ) { entry ->
            val id = SeccionId.valueOf(entry.arguments?.getString("section") ?: SeccionId.VIDA_COTIDIANA.name)
            GalleryScreen(
                vm = vm,
                sectionId = id,
                startIndex = entry.arguments?.getInt("index") ?: 0,
                onClose = back
            )
        }
        composable(Routes.VIDEO, arguments = listOf(navArgument("doc") { type = NavType.StringType })) { entry ->
            VideoScreen(
                vm = vm,
                documentaryId = entry.arguments?.getString("doc") ?: "intro",
                onBack = back,
                onOpenSettings = openSettings
            )
        }
        composable(Routes.AJUSTES
        ) {
            SettingsScreen(vm = vm, onBack = back)
        }
    }
}
