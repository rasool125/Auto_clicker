package com.example.autoclicker.Home.Presentation


import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.LocalRippleTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.RippleTheme
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Templates.Domain.Methods.ModeOption
import com.example.autoclicker.ui.theme.grayColor
import com.example.autoclicker.ui.theme.primaryColor
import org.koin.androidx.compose.koinViewModel
@Composable
fun CustomTabLayout(onSelectionChange: (String) -> Unit) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = ModeOption.values()

    // Notify selection change based on enum value
    LaunchedEffect(selectedTabIndex) {
        onSelectionChange(tabs[selectedTabIndex].label)
    }

    CompositionLocalProvider(LocalRippleTheme provides NoRippleTheme) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            indicator = { tabPositions ->
                Box(modifier = Modifier.zIndex(-1f)) {
                    TabBackgroundIndicator(tabPositions[selectedTabIndex])
                }
            },
            divider = {},
            containerColor = grayColor,
            modifier = Modifier
                .padding(16.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            tabs.forEachIndexed { index, mode ->
                val textColor = animateColorAsState(
                    targetValue = if (selectedTabIndex == index) primaryColor else MaterialTheme.colorScheme.onSecondary,
                    animationSpec = tween(durationMillis = 300, easing = LinearEasing),
                    label = ""
                )
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = mode.label,
                            color = textColor.value,
                            modifier = Modifier.zIndex(1f),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    },
                    modifier = Modifier
                        .padding(6.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = rememberRipple(color = Color.Red)
                        ) {
                            selectedTabIndex = index
                        }
                )
            }
        }
    }
}

@Composable
fun TabBackgroundIndicator(tabPosition: TabPosition) {
    val transition = animateDpAsState(
        targetValue = tabPosition.left,
        animationSpec = tween(durationMillis = 200, easing = LinearEasing),
        label = ""
    )
    val indicatorWidth = animateDpAsState(
        targetValue = tabPosition.width,
        animationSpec = tween(durationMillis = 200, easing = LinearEasing),
        label = ""
    )

    Box(modifier = Modifier
        .fillMaxSize()
        .wrapContentSize(Alignment.BottomStart)
        .offset(x = transition.value)
        .width(indicatorWidth.value)
        .fillMaxHeight()
        .padding(6.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(Color.White)
        .zIndex(0f)
    )

}


private object NoRippleTheme : RippleTheme {
    @Composable
    override fun defaultColor() = Color.Unspecified

    @Composable
    override fun rippleAlpha(): RippleAlpha = RippleAlpha(0.0f,0.0f,0.0f,0.0f)
}