package com.example.autoclicker

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.autoclicker.Commons.Domain.Utils.ObserveAsEvents
import com.example.autoclicker.Commons.Domain.Utils.SetUpNavGraph
import com.example.autoclicker.Commons.Domain.Utils.SnackbarController
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.ui.theme.AutoClickerTheme
import com.example.autoclicker.ui.theme.primaryColor
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        window.statusBarColor = android.graphics.Color.TRANSPARENT
//        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()



        setContent {
            val sharedViewModel: SharedViewModel = koinViewModel()
            val isDarkTheme by sharedViewModel.isDarkTheme.collectAsState()

            AutoClickerTheme(darkTheme = isDarkTheme) {
                
                val snackbarHostState = remember {
                    SnackbarHostState()
                }

                val scope = rememberCoroutineScope()
                navController = rememberNavController()

                ObserveAsEvents(
                    flow = SnackbarController.events,
                    snackbarHostState
                ) { event ->

                    Log.d("bar__", "onCreate: call")
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()

                        val result = snackbarHostState.showSnackbar(
                            message = event.message,
                            actionLabel = event.action?.name,
                            duration = SnackbarDuration.Short
                        )

                        if(result == SnackbarResult.ActionPerformed) {
                            event.action?.action?.invoke()
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState){ data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = primaryColor,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        )
                    } }
                ) { innerPadding ->

                    Box(modifier = Modifier.padding(innerPadding)) {
                        SetUpNavGraph(navHostController = navController)
                    }
                }
            }
        }


    }


//    @Composable
//    fun setStatusBarColor(color: Color) {
//        val view = LocalView.current
//        if (!view.isInEditMode) {
//            LaunchedEffect(key1 = true) {
//                val window = (view.context as Activity).window
//                window.statusBarColor = color.toArgb()
//            }
//        }
//    }


}
