package com.example.autoclicker.Templates.Presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.customOutlineShape

@Composable
fun CustomTextField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    useNumericKeyboard: Boolean = true
) {
    var isFirstLaunch by remember { mutableStateOf(true) }

    val displayText = if (isFirstLaunch && text.isEmpty()) {
        "100"
    } else {
        text
    }

    BasicTextField(
        value = displayText,
        onValueChange = {
            if (isFirstLaunch) {
                isFirstLaunch = false
                onTextChange("") // Clear the default "100" on first input
            } else {
                onTextChange(it)
            }
        },
        modifier = modifier
            .customOutlineShape()
            .padding(horizontal = 15.dp)
            .fillMaxWidth(),
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = if (useNumericKeyboard) KeyboardType.Number else KeyboardType.Text
        ),
        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 16.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal
        ),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.padding(4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                innerTextField()
            }
        }
    )
}

