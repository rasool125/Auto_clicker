package com.example.autoclicker.Home.Presentation

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.R
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.ui.theme.primaryColor
import org.koin.androidx.compose.koinViewModel


@Composable
fun StartComponent(modifier: Modifier,isStarted: Boolean, onClick: () -> Unit) {

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.anim_not_connected))
    val lottieAnimatable = rememberLottieAnimatable()

    LaunchedEffect(composition) {
        lottieAnimatable.animate(
            composition = composition,
            iterations = LottieConstants.IterateForever // Loops indefinitely
        )
    }

    val btnTxt = if(isStarted) "Tap to enable" else  "Tap to disable"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp, 15.dp), // Fills entire screen
            contentAlignment = Alignment.Center // Centers the Box in the screen
        ) {
            LottieAnimation(
                modifier = Modifier.size(250.dp),
                composition = composition,
                progress = { lottieAnimatable.progress }
            )
        }



        OutlinedButton(
            onClick = {
                Log.d("check__", "StartComponent: click1")
                onClick.invoke()
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, primaryColor),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = primaryColor
            ),
            modifier = Modifier.padding(16.dp)

        ) {
            Text(
                btnTxt,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Thin,
                fontSize = 16.sp,
                modifier = Modifier.padding(12.dp, 6.dp)
            )
        }

    }
}

