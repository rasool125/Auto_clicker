package com.example.autoclicker.Settings.Presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily

@Composable
fun SettingItem(
    iconResId: Int, // Icon resource ID (e.g., from R.drawable)
    text: String, // Text to display
    iconTint: Color =  MaterialTheme.colorScheme.onSurface, // Icon tint color
    onclick: () -> Unit

) {
    Row(
        verticalAlignment = Alignment.CenterVertically, // Align icon and text vertically
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onclick.invoke()
            }
            .padding(15.dp)
    ) {
        // Icon
        Icon(
            painter = painterResource(id = iconResId), // Icon resource
            contentDescription = null, // Content description for accessibility
            tint = iconTint, // Icon tint color
            modifier = Modifier.size(24.dp) // Icon size
        )

        // Text
        Text(
            text = text,
            color =  MaterialTheme.colorScheme.onPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = fontFamily,
            modifier = Modifier.padding(start = 15.dp) // Add spacing between icon and text
        )
    }
}