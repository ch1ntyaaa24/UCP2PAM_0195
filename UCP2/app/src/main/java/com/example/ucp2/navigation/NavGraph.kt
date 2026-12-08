package com.example.ucp2.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.lokal.TokenManager
import com.example.ucp2.screen.*
import kotlinx.coroutines.flow.first
object Routes {
    const val LOGIN = "login"
    const val LIST = "list"
    const val ADD = "form"
    const val EDIT = "form/{id}"
    const val DETAIL = "detail/{id}"
    fun edit(id: Int) = "form/$id"
    fun detail(id: Int) = "detail/$id"
}

@Composable
fun NavGraph() {
    val context = LocalContext.current
    // Cek token tersimpan: ada -> ke daftar, tidak ada -> Login
    val hasToken by produceState<Boolean?>(null) {
        value = !TokenManager(context).token.first().isNullOrBlank()
    }
    val loggedIn = hasToken
    if (loggedIn == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val nav = rememberNavController()
    val toLogin: () -> Unit = {
        nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
    }
    NavHost(nav, startDestination = if (loggedIn) Routes.LIST else Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                nav.navigate(Routes.LIST) { popUpTo(Routes.LOGIN) { inclusive = true } }
            })
        }
        composable(Routes.LIST) {
            KatalogListScreen(
                onAdd = { nav.navigate(Routes.ADD) },
                onDetail = { nav.navigate(Routes.detail(it)) },
                onLogout = toLogin
            )
        }
        composable(Routes.DETAIL, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            KatalogDetailScreen(
                id = it.arguments!!.getInt("id"),
                onBack = { nav.popBackStack() },
                onEdit = { id -> nav.navigate(Routes.edit(id)) },
                onUnauthorized = toLogin
            )
        }
        composable(Routes.ADD) {
            KatalogFormScreen(null, onDone = { nav.popBackStack() }, onBack = { nav.popBackStack() }, onUnauthorized = toLogin)
        }
        composable(Routes.EDIT, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            KatalogFormScreen(
                it.arguments!!.getInt("id"),
                onDone = { nav.popBackStack(Routes.LIST, inclusive = false) },
                onBack = { nav.popBackStack() },
                onUnauthorized = toLogin
            )
        }
    }
}
