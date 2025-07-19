package com.example.autoclicker.test.Presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily

@Preview(showBackground = true)
@Composable
fun MultiModeScreen() {

    var red = remember { mutableStateOf(0) }
    var green = remember { mutableStateOf(0) }
    var blue = remember { mutableStateOf(0) }



    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {

        Box(modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center){

            Column {
                Row(modifier = Modifier.padding(15.dp)) {
                    ClickButton(
                        150,
                        120,
                        Color.Red,
                        modifier = Modifier.weight(1f),
                        onclick = {
                            red.value++
                        })
                    ClickButton(
                        180,
                        140,
                        Color.Green,
                        modifier = Modifier.weight(1f),
                        onclick = {
                            green.value++
                        })

                }


                ClickButton(
                    200,
                    150,
                    modifier = Modifier,
                    onclick = {

                        blue.value++

                    })

            }

        }


        Row {
            Text(
                red.value.toString(),
                modifier = Modifier.weight(1f)
                    .background(Color.Red)
                    .padding(15.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                color = Color.White
            )

            Text(
                blue.value.toString(),
                modifier = Modifier.weight(1f)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(15.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                color = Color.White
            )

            Text(
                green.value.toString(),
                modifier = Modifier.weight(1f)
                    .background(Color.Green)
                    .padding(15.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                color = Color.White
            )
        }


    }


}
