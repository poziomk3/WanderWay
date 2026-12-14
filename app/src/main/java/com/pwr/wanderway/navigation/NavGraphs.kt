package com.pwr.wanderway.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.pwr.wanderway.data.repository.SettingsRepository
import com.pwr.wanderway.navigation.authorized.AuthorizedWrapper
import com.pwr.wanderway.navigation.extended.composable
import com.pwr.wanderway.navigation.extended.navigateTo
import com.pwr.wanderway.navigation.unathorized.UnauthorizedWrapper
import com.pwr.wanderway.presentation.commons.Loader
import com.pwr.wanderway.presentation.entryScreens.AuthViewModel
import com.pwr.wanderway.presentation.entryScreens.intro.IntroScreen
import java.io.IOException


@Composable
fun RootNavigationGraph(
    navController: NavHostController,
    settingsRepository: SettingsRepository,
    onEnterAuthorizedArea: () -> Unit
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    var isLoggedIn by remember { mutableStateOf<Boolean?>(null) }
    var introCompleted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val signedIn = authViewModel.isLoggedIn()
        introCompleted = try {
            settingsRepository.hasCompletedIntro()
        } catch (_: IOException) {
            false
        }
        if (signedIn && !introCompleted) {
            try {
                settingsRepository.completeIntro()
                introCompleted = true
            } catch (_: IOException) {
                // A settings write failure shouldn't lock an existing user out.
            }
        }
        isLoggedIn = signedIn
    }

    if (isLoggedIn == null) {
        Loader()
    } else if (isLoggedIn == false && !introCompleted) {
        IntroScreen(onComplete = {
            settingsRepository.completeIntro()
            introCompleted = true
        })
    } else {
        val startDestination = if (isLoggedIn == true) {
            Destination.AUTHORIZED_GROUP.route
        } else {
            Destination.UNAUTHORIZED_GROUP.route
        }

        NavHost(
            navController = navController,
            route = Destination.ROOT.route,
            startDestination = startDestination
        ) {

            composable(Destination.UNAUTHORIZED_GROUP) {
                UnauthorizedWrapper(
                    moveToAuthorized = {
                        navController.navigateTo(Destination.AUTHORIZED_GROUP)
                    },
                    authViewModel = authViewModel

                )
            }
            composable(Destination.AUTHORIZED_GROUP) {
                LaunchedEffect(Unit) { onEnterAuthorizedArea() }
                AuthorizedWrapper(
                    moveToUnauthorized = {
                        navController.navigateTo(Destination.UNAUTHORIZED_GROUP)
                    }
                )
            }
        }
    }
}




