package com.example.autoclicker.Settings.Presentation

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Commons.Presentation.Components.Toolbar
import com.example.autoclicker.R
import org.koin.androidx.compose.koinViewModel
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.runtime.remember

@Composable
fun SettingScreen(navController: NavController) {

    val sharedViewModel: SharedViewModel = koinViewModel()

    val isDarkTheme by sharedViewModel.isDarkTheme.collectAsState()

    val context = LocalContext.current
    val appVersion = remember { getAppVersion(context) }

    Log.d("them__", "onCreate:$isDarkTheme ")
    Column(Modifier.background(MaterialTheme.colorScheme.background)) {

        Toolbar("Setting") {
            navController.navigateUp()
        }
        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Preferences",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 15.dp)
        )

        Box(
            modifier = Modifier
                .padding(15.dp)
                .clip(RoundedCornerShape(10.dp))
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary)

        ) {

            Column{
                SettingItem(if (isDarkTheme) R.drawable.ic_dark_mode else R.drawable.ic_light_mode, "Theme"){
                    sharedViewModel.toggleTheme(!isDarkTheme)
                    Log.d("them__", "onCreate:$isDarkTheme ")
                }
                Divider(
                    color = MaterialTheme.colorScheme.background,
                    thickness = 1.dp
                )
                SettingItem(R.drawable.ic_languages, "Language"){

                }

            }

        }

        Text(
            text = "General",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 15.dp)
        )

        Box(
            modifier = Modifier
                .padding(15.dp)
                .clip(RoundedCornerShape(10.dp))
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary)

        ) {

            Column {
                SettingItem(R.drawable.ic_share, "Share App"){
                    shareApp(context)
                }
                Divider(
                    color = MaterialTheme.colorScheme.background,
                    thickness = 1.dp
                )
                SettingItem(R.drawable.ic_rate_us, "Rate Us"){
                    rateApp(context)
                }
                Divider(
                    color = MaterialTheme.colorScheme.background,
                    thickness = 1.dp
                )
                SettingItem(R.drawable.ic_feedback, "Feedback"){
                    sendFeedback(context)
                }
                Divider(
                    color = MaterialTheme.colorScheme.background,
                    thickness = 1.dp
                )
                SettingItem(R.drawable.ic_privacy_policy, "Privacy Policy"){

                }

            }

        }
    }

}


fun shareApp(context: Context) {
    val appPackageName = context.packageName // Get app package name
    val shareText = "Check out this awesome app: https://play.google.com/store/apps/details?id=$appPackageName"

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}



fun rateApp(context: Context) {
    val appPackageName = context.packageName
    try {
        // Open Play Store directly
        val uri = Uri.parse("market://details?id=$appPackageName")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // Fallback: Open in browser if Play Store is not available
        val uri = Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}


fun sendFeedback(context: Context) {
    val recipient = "your_email@example.com" // Replace with your email
    val subject = "App Feedback"
    val body = "Hello,\n\nI would like to share my feedback about the app:\n\n"

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:") // Only email apps should handle this
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }

    context.startActivity(Intent.createChooser(intent, "Send Feedback"))
}

fun getAppVersion(context: Context): String {
    return try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName.toString() // Returns version name like "1.0.0"
    } catch (e: PackageManager.NameNotFoundException) {
        "Unknown" // Fallback if package name is not found
    }
}

