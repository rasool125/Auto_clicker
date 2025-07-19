package com.example.autoclicker.Home.Presentation


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Home.Domain.Methods.TimeUnitOption
import com.example.autoclicker.Templates.Domain.Methods.ModeOption
import com.example.autoclicker.Templates.Presentation.CustomTextField
import com.example.autoclicker.Templates.Presentation.dropDownMenu


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClickerBottomSheet(onDismiss: (Boolean) -> Unit, onStart: (String , String, String) -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        modifier = Modifier
            .imePadding(),
        onDismissRequest = { onDismiss(false) },
        sheetState = modalBottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        BottomSheetContent(onStart = { time, unit, mode->
            onStart.invoke(time , unit, mode)
            onDismiss.invoke(false)
        })
    }
}



@Composable
fun BottomSheetContent(onStart: (String, String, String) -> Unit) {
    var text by remember { mutableStateOf("100") }
    var isVisible by remember { mutableStateOf(false) }

    var selectedUnit by remember { mutableStateOf(TimeUnitOption.MILLISECOND) }
    var selectedMode by remember { mutableStateOf(ModeOption.SINGLE) }
    val options = TimeUnitOption.values().toList()
    val modes = ModeOption.values().toList()

    val isValidInput = text.toLongOrNull() != null && text.isNotBlank()

    Column {
        Text(
            text = "Interval",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
        Spacer(modifier = Modifier.height(15.dp))

        CustomTextField(
            text = text,
            onTextChange = {
                val trimmed = it.trim()
                text = trimmed
                isVisible = trimmed.toLongOrNull()?.let { value -> value <= 50 } ?: false
            },
            modifier = Modifier
                .padding(15.dp, 0.dp)
                .height(48.dp)
        )
        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Unit",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
        Spacer(modifier = Modifier.height(15.dp))

        dropDownMenu(
            selectedValue = selectedUnit.label, // 👈 Shows "Millisecond" by default
            options = options.map { it.label },
            onTextChange = { label ->
                selectedUnit = options.firstOrNull { it.label == label } ?: TimeUnitOption.MILLISECOND
            },
            modifier = Modifier
                .padding(horizontal = 15.dp)
                .height(48.dp)
        )


        Spacer(modifier = Modifier.height(15.dp))

        if (isVisible) {
            Text(
                text = "A minimum of 50ms is recommended to avoid unexpected blocking",
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color.Red,
                modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
            )
            Spacer(modifier = Modifier.height(15.dp))
        }

        Text(
            text = "Mode",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
        Spacer(modifier = Modifier.height(15.dp))

        dropDownMenu(
            selectedValue = selectedMode.label,
            options = modes.map { it.label },
            onTextChange = { label ->
                selectedMode = modes.firstOrNull { it.label == label } ?: ModeOption.SINGLE
            },
            modifier = Modifier
                .padding(horizontal = 15.dp)
                .height(48.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                if (isValidInput) {
                    onStart.invoke(text, selectedUnit.label, selectedMode.label)
                }
            },
            enabled = isValidInput,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(4.dp),
        ) {
            Text(
                text = "Start",
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                fontSize = 14.sp
            )
        }
    }
}




