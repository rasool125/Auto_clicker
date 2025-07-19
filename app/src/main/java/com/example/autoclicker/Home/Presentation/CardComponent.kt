package com.example.autoclicker.Home.Presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R


@Composable
fun CardComponent(
    title: String,
    painter: Painter,
    color: Color,
    modifier: Modifier = Modifier,
    onclick: () -> Unit
) {


    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onclick.invoke()
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = color
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 30.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painter,
                contentDescription = "Card Image",
                alignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
            )
            Spacer(modifier = Modifier.padding(10.dp))

            Text(
                text = title,
                color = Color.White,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                modifier = Modifier.weight(1f)
            )

            Image(
                painter = painterResource(R.drawable.ic_arrow_more),
                contentDescription = "arrow",
                alignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
            )
        }
    }
}
