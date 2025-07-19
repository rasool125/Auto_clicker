package com.example.autoclicker.test.Presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R
import kotlinx.coroutines.launch

@Preview
@Composable
fun PointModeScreen() {

    var text = remember { mutableStateOf(0) }

    val coroutineScope = rememberCoroutineScope()

    val scale = remember { Animatable(1f) }

    val progress = remember { mutableStateOf(0f) }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {


        Text(
            text.value.toString(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            fontFamily = fontFamily,
            fontSize = 24.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        CustomLinearProgressIndicator(modifier = Modifier.fillMaxWidth(), progress.value)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.iv_coin),
                "coin image",
                modifier = Modifier
                    .size(250.dp)
                    .clickable {
                        coroutineScope.launch {
                            // Animate scale down
                            scale.animateTo(0.9f, animationSpec = tween(durationMillis = 100))
                            // Animate back to original scale
                            scale.animateTo(1f, animationSpec = tween(durationMillis = 100))
                        }

                        text.value++

                        progress.value = text.value.toFloat()/1000

                    }
                    .scale(scale.value)
            )
        }


    }

}



