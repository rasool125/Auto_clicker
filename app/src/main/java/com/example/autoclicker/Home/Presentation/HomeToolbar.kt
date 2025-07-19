package com.example.autoclicker.Home.Presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R


@Composable
fun HomeToolbar(
    title: String,
    onBackClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height((60.dp))
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onPrimary
        )

//        Icon(
//            painter = painterResource(id = R.drawable.ic_help),
//            contentDescription = "Back",
//            tint = Color.Black,
//            modifier = Modifier
//                .size(24.dp)
//                .clickable{
//                    requestSystemAlertWindowPermission(context)
//                }
//
//        )
//
//        Spacer(modifier = Modifier.width(10.dp))

        Icon(

            painter = painterResource(id = R.drawable.ic_setting),
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .size(24.dp)
                .clickable { onBackClick() }

        )


    }
    Divider(
        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.1f),
        thickness = 1.dp
    )
}

//
//
//fun requestSystemAlertWindowPermission(context: Context) {
//    if (!Settings.canDrawOverlays(context)) {
//        val intent = Intent(
//            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
//            Uri.parse("package:${context.packageName}")
//        )
//        context.startActivity(intent)
//    }
//}

