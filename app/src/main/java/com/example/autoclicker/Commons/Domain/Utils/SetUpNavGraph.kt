package com.example.autoclicker.Commons.Domain.Utils

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

import androidx.navigation.compose.composable
import com.example.autoclicker.Home.Presentation.HomeScreen
import com.example.autoclicker.Settings.Presentation.SettingScreen
import com.example.autoclicker.Splash.Presentation.SplashScreen
import com.example.autoclicker.Templates.Presentation.TemplateScreen
import com.example.autoclicker.Templates.Presentation.TemplateViewModel
import com.example.autoclicker.Tutotorial.Presentation.TutorialScreen
import com.example.autoclicker.test.Presentation.TestScreen


@Composable
fun SetUpNavGraph(navHostController: NavHostController) {


    NavHost(navController = navHostController, startDestination = Screens.splash.route) {
        composable(route = Screens.splash.route) {
            SplashScreen(navHostController = navHostController)
        }

        composable(route = Screens.home.route) {

            HomeScreen(navController = navHostController)
        }

        composable(route = Screens.setting.route) {
            SettingScreen(navController = navHostController)
        }

        composable(route = Screens.template.route) {
            TemplateScreen(navHostController)
        }

        composable(route = Screens.test.route) {
            TestScreen(navHostController)
        }


        composable(route = Screens.tutorial.route) {
            TutorialScreen(navHostController)
        }

    }
}