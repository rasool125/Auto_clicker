package com.example.autoclicker.Home.Presentation


import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils.SimpleStringSplitter
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.autoclicker.Commons.Domain.Utils.ACTION_CLEAR_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.Screens
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.services.MyAccessibilityService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val viewModel: SharedViewModel = koinViewModel()

    var isSheetVisible by rememberSaveable { mutableStateOf(false) }
    var isPermissionSheetVisible by rememberSaveable { mutableStateOf(false) }

    // Observe service status on start
    LaunchedEffect(Unit) {
        isPermissionSheetVisible = !isAccessibilityServiceEnabled(
            context,
            MyAccessibilityService::class.java
        )
        viewModel.getStarted()
    }


    var isStarted by remember { mutableStateOf(true) }


    LaunchedEffect(isStarted) {
         viewModel.isStarted.collectLatest { started->
             isStarted = started
         }

    }

    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column {
            HomeToolbar(title = "AutoClicker") {
                navController.navigate(Screens.setting.route)
            }

            StartComponent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                isStarted = isStarted,
                onClick = {
                    coroutineScope.launch {
                        val enabled = isAccessibilityServiceEnabled(
                            context,
                            MyAccessibilityService::class.java
                        )
                        if (enabled) {
                            isSheetVisible = true
                        } else {
                            isPermissionSheetVisible = true
                        }
                    }
                }
            )

            CardGridComponent(navController)

            HowToUseText {
                navController.navigate(Screens.tutorial.route)
            }
        }

        if (isSheetVisible) {
            AddClickerBottomSheet(
                onDismiss = { isSheetVisible = it },
                onStart = { time, unit, mode ->
                    viewModel.setMode(
                        Template(
                            id = 0,
                            name = "Script",
                            timestamp = time.toLong(),
                            unit = unit,
                            mode = mode
                        )
                    )

                    val intent = Intent(
                        if (isStarted) ACTION_SHOW_FLOATING_VIEWS
                        else ACTION_CLEAR_FLOATING_VIEWS
                    ).apply {
                        setPackage(context.packageName)
                    }
                    context.sendBroadcast(intent)

                    viewModel.setStarted(!isStarted)
                }
            )
        }

        if (isPermissionSheetVisible) {
            PermissionBottomSheet {
                isPermissionSheetVisible = false
            }
        }
    }
}

@Composable
private fun HowToUseText(onClick: () -> Unit) {
    Text(
        text = "How To Use",
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        fontFamily = fontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onSecondary,
        textAlign = TextAlign.Center,
        textDecoration = TextDecoration.Underline
    )
}


fun isAccessibilityServiceEnabled(context: Context, accessibilityService: Class<*>?): Boolean {
    if (accessibilityService == null) return false

    val expectedComponentName = ComponentName(context, accessibilityService)

    val enabledServicesSetting = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false

    val colonSplitter = SimpleStringSplitter(':')
    colonSplitter.setString(enabledServicesSetting)

    while (colonSplitter.hasNext()) {
        val componentNameString = colonSplitter.next()
        val enabledService = ComponentName.unflattenFromString(componentNameString)

        if (enabledService != null && enabledService == expectedComponentName) {
            Log.d("grCheck___", "isAccessibilityServiceEnabled: $enabledService")
            return true
        }
    }

    return false
}
