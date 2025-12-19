package com.example.gamemultiplayerdemo.navigation


import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gamemultiplayerdemo.presentation.GameMainScreen
import com.example.gamemultiplayerdemo.presentation.dotsAndBoxes.DotsAndBoxesGame
import com.example.gamemultiplayerdemo.presentation.dotsAndBoxes.LetGoScreen
import com.example.gamemultiplayerdemo.presentation.dotsAndBoxes.PlayerInfoScreen
import com.example.gamemultiplayerdemo.presentation.dotsAndBoxes.PlayerSetupViewModel
import com.example.gamemultiplayerdemo.presentation.imposter.config.ConfigImpostorGameScreen
import com.example.gamemultiplayerdemo.presentation.imposter.config.ConfigPlayerScreen
import com.example.gamemultiplayerdemo.presentation.imposter.ImpostorCardGameScreen
import com.example.gamemultiplayerdemo.presentation.imposter.config.DurationImpostorScreen
import com.example.gamemultiplayerdemo.presentation.imposter.config.ImpostorConfigViewModel
import com.example.gamemultiplayerdemo.presentation.imposter.config.ImpostorCountScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val playerSetupViewModel: PlayerSetupViewModel = viewModel()
    val configViewModel: ImpostorConfigViewModel = viewModel()
    NavHost(navController = navController, startDestination = AppRoutes.GAME_MAIN) {
        composable(route = AppRoutes.PLAYER_INFO_DOTS_AND_BOXES) {
            PlayerInfoScreen(
                viewModel = playerSetupViewModel,
                onNavigation = {
                    navController.navigate(AppRoutes.LET_GO_DOTS_AND_BOXES)
                },
                onBack={navController.popBackStack()}
            )
        }

        composable(route = AppRoutes.DOTS_AND_BOXES_GAME_SCREEN) {
            DotsAndBoxesGame(
                playerSetupViewModel = playerSetupViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoutes.LET_GO_DOTS_AND_BOXES) {
           LetGoScreen(
               onStartGame = {
                   navController.navigate(AppRoutes.DOTS_AND_BOXES_GAME_SCREEN)
               },
               viewModel = playerSetupViewModel,
               onBack = {navController.popBackStack()}
           )
        }

        composable(route = AppRoutes.GAME_MAIN) {
            GameMainScreen(
                onDotsAndBoxesGame ={
                    navController.navigate(AppRoutes.PLAYER_INFO_DOTS_AND_BOXES)
                },
                onImposterGame = {
                    navController.navigate(AppRoutes.CONFIG_IMPOSTER_GAME_SCREEN)
                }
            )
        }

        composable(route = AppRoutes.IMPOSTER_GAME_SCREEN) {
            ImpostorCardGameScreen(
                onBack = {navController.popBackStack()},
                configViewModel = configViewModel
            )

        }

        composable(route = AppRoutes.CONFIG_IMPOSTER_GAME_SCREEN) {
            ConfigImpostorGameScreen(
                onStartGame = {
                    navController.navigate(AppRoutes.IMPOSTER_GAME_SCREEN)
                },
                onNavigation = { dest -> navController.navigate(dest) },
                configViewModel = configViewModel
            )
        }
        composable(route = AppRoutes.CONFIG_PLAYER_IMPOSTER_GAME_SCREEN) {
            ConfigPlayerScreen(
                onBack = {navController.popBackStack()},
                configViewModel = configViewModel
            )
        }
        composable(route = AppRoutes.CONFIG_IMPOSTOR_IMPOSTER_GAME_SCREEN) {
            ImpostorCountScreen(
                onBack = {navController.popBackStack()},
                configViewModel = configViewModel
            )
        }

        composable(route = AppRoutes.CONFIG_DURATION_IMPOSTER_GAME_SCREEN) {
            DurationImpostorScreen(
                onBack = {navController.popBackStack()},
                configViewModel = configViewModel
            )
        }

    }
}


