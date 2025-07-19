package com.example.autoclicker.test.Presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key.Companion.Tab
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.autoclicker.Commons.Presentation.Components.Toolbar

@Composable
fun TestScreen(navHostController: NavHostController){
    Column(modifier = Modifier.fillMaxSize()){
        Toolbar("Test") {
            navHostController.navigateUp()
        }
        Tabs()
    }
}