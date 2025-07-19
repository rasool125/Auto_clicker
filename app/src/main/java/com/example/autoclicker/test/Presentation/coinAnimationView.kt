package com.example.autoclicker.test.Presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import com.example.autoclicker.R
import kotlin.math.roundToInt
import kotlin.random.Random


@Composable
fun CoinBurstView() {
    val coins = remember { mutableStateListOf<CoinData>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                // On click, spawn coins
                repeat(10) {
                    coins.add(CoinData.createRandom())
                }
            }
            .background(Color.DarkGray)
    ) {
        coins.forEach { coin ->
            Coin(
                coin = coin,
                onAnimationEnd = { coins.remove(coin) }
            )
        }
    }
}

@Composable
fun Coin(coin: CoinData, onAnimationEnd: () -> Unit) {
    val offsetX = remember { Animatable(coin.startX) }
    val offsetY = remember { Animatable(coin.startY) }

    LaunchedEffect(Unit) {
        launch {
            offsetX.animateTo(
                targetValue = coin.startX + coin.vectorX * coin.distance,
                animationSpec = tween(durationMillis = coin.duration)
            )
        }
        launch {
            offsetY.animateTo(
                targetValue = coin.startY + coin.vectorY * coin.distance,
                animationSpec = tween(durationMillis = coin.duration)
            )
        }
        delay(coin.duration.toLong())
        onAnimationEnd()
    }

    Image(
        painter = painterResource(id = R.drawable.iv_coin), // Replace with your coin drawable
        contentDescription = "Coin",
        modifier = Modifier
            .size(24.dp)
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
    )
}

data class CoinData(
    val startX: Float,
    val startY: Float,
    val vectorX: Float,
    val vectorY: Float,
    val distance: Float,
    val duration: Int
) {
    companion object {
        fun createRandom(): CoinData {
            val rand = Random(System.currentTimeMillis())
            return CoinData(
                startX = rand.nextInt(300).toFloat(),
                startY = rand.nextInt(600).toFloat(),
                vectorX = rand.nextFloat() * 2f - 1f, // direction x: -1 to 1
                vectorY = rand.nextFloat() * 2f - 1f, // direction y: -1 to 1
                distance = 200f + rand.nextFloat() * 200f,
                duration = 700 + rand.nextInt(500)
            )
        }
    }
}
