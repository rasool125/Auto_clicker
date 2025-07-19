package com.example.autoclicker.Home.Presentation

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.autoclicker.Commons.Domain.Utils.Screens
import com.example.autoclicker.R

@Composable
fun CardGridComponent(navController: NavController) {

    val context = LocalContext.current

    val packageName = context.packageName
    val intent = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.parse("package:$packageName")
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val isIgnoring = ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            Log.d("BatteryOptimization", "Is Ignoring Battery Optimizations: $isIgnoring")
        }
    }


    Column {
        CardComponent(
            "Templates",
            painterResource(id = R.drawable.ic_script),
            color = Color.Red,
            modifier = Modifier
                .padding(20.dp, 12.dp, 20.dp, 0.dp)

        ) {
            navController.navigate(Screens.template.route)
        }


        CardComponent(
            "Test",
            painterResource(id = R.drawable.ic_test),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(20.dp, 12.dp, 20.dp, 0.dp)
        ) {

            navController.navigate((Screens.test.route))
        }
    }
}
