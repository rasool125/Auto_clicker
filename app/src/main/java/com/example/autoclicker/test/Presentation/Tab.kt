package com.example.autoclicker.test.Presentation


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import kotlinx.coroutines.launch


@Preview(showBackground = true)

@Composable
fun Tabs() {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(0.dp)) {
        TabRow(selectedTabIndex = pagerState.currentPage,
            modifier = Modifier.background(Color.Transparent),
            containerColor = Color.Transparent,
           divider = {
               Divider(
                   color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.1f),
                   thickness = 1.dp
               )
           }

        ) {
            val activeColor = MaterialTheme.colorScheme.primary  // Color for active tab
            val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant // Color for inactive tabs


            Tab(
                selected = pagerState.currentPage == 0,
                text = { Text("Single Point",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,) },
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(0) // Use animateScrollToPage
                    }
                },
                selectedContentColor = activeColor, // Active tab text color
                unselectedContentColor = inactiveColor // Inactive tab text color
            )

            Tab(
                selected = pagerState.currentPage == 1,
                text = { Text("Multi Point",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,

                    ) },
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(1)
                    }
                },
                selectedContentColor = activeColor, // Active tab text color
                unselectedContentColor = inactiveColor // Inactive tab text color
            )

            Tab(
                selected = pagerState.currentPage == 2,
                text = { Text("Swipe",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    ) },
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(2)
                    }
                }
            )
        }

        HorizontalPager(state = pagerState) { page ->
            when (page) {
                0 -> PointModeScreen()
                1 -> MultiModeScreen()
                2 -> SwipeModeScreen()
            }
        }
    }
}


