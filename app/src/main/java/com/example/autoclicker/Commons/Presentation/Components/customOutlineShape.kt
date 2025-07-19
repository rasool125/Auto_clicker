package com.example.autoclicker.Commons.Presentation.Components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp




fun Modifier.customOutlineShape(radius: Int = 4): Modifier = this.then(
    Modifier.drawBehind {
        val strokeWidth = 1.dp.toPx()
        val cornerRadius = radius.dp.toPx()

        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(
                        left = strokeWidth / 2,
                        top = strokeWidth / 2,
                        right = size.width - strokeWidth / 2,
                        bottom = size.height - strokeWidth / 2
                    ),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                )
            )
        }

        drawPath(
            path = path,
            color = Color(0xFF566789),
            style = Stroke(width = strokeWidth),
            alpha = 0.26f
        )
    }
)
