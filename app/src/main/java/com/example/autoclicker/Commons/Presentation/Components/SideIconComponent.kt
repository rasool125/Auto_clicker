package com.example.autoclicker.Commons.Presentation.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.autoclicker.services.FloatingComposeView
import com.example.autoclicker.ui.theme.primaryColor

//@Preview(showBackground = true)
//@Composable
//fun SideIconComponent() {
//    var isExpanded by remember { mutableStateOf(false) }
//
//
//    if (isExpanded) {
//        FloatingComposeView { isExpanded = false } // Pass callback to close
//    } else {
//        Box(
//            modifier = Modifier
//                .size(40.dp, 30.dp)
//                .clip(RoundedCornerShape(topEnd = 50.dp, bottomEnd = 50.dp)) // Apply clipping first
//                .background(primaryColor) // Then apply background
//                .padding(6.dp) // Padding inside the box
//                .clickable { isExpanded = !isExpanded }
//        ) {
//            Column(
//                modifier = Modifier.padding(6.dp),
//                verticalArrangement = Arrangement.Center
//            ) {
//                Icon(imageVector = Icons.Default.Home, contentDescription = "Home")
//            }
//        }
//    }
//
//
//
//
//}