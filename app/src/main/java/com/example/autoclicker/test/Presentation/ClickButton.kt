package com.example.autoclicker.test.Presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import kotlinx.coroutines.launch

@Composable
fun ClickButton(
    size1: Int,
    size2: Int,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onclick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    // Use Animatable to drive the scale animation.
    val scale = remember { Animatable(1f) }

    Box(
        contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth()
    ) {

        Box(contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size1.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))

                .clickable {
                    coroutineScope.launch {
                        // Animate scale down
                        scale.animateTo(0.9f, animationSpec = tween(durationMillis = 100))
                        // Animate back to original scale
                        scale.animateTo(1f, animationSpec = tween(durationMillis = 100))
                    }
                    // Call the provided onClick callback
                    onclick()
                }) {
            Box(
                contentAlignment = Alignment.Center,
                // Apply the animated scale modifier.
                modifier = Modifier
                    .size(size2.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .background(color)
            ) {
                Text(
                    "Click Me",
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }

}
