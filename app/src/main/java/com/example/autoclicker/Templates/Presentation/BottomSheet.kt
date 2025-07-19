package com.example.autoclicker.Templates.Presentation

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Home.Domain.Methods.TimeUnitOption
import com.example.autoclicker.Templates.Domain.Methods.ModeOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(onDismiss: () -> Unit ,onStart: (String, String, String) -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        var text by remember { mutableStateOf("100") }
        val context = LocalContext.current


        var isVisible by remember { mutableStateOf(false) }

        var selectedUnit by remember { mutableStateOf(TimeUnitOption.MILLISECOND) }
        val options = TimeUnitOption.entries

        var mode by remember { mutableStateOf(ModeOption.SINGLE) }
        val modeOptions = ModeOption.values().toList()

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
                    text = it
                    isVisible = it.toLong() <= 50
                },
                modifier = Modifier
                    .padding(15.dp, 0.dp)
                    .height(48.dp)
                    .fillMaxWidth()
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
                selectedValue = mode.label, // 👈 Shows "Millisecond" by default
                options = modeOptions.map { it.label },
                onTextChange = { label ->
                    selectedUnit = options.firstOrNull { it.label == label } ?: TimeUnitOption.MILLISECOND
                },
                modifier = Modifier
                    .padding(horizontal = 15.dp)
                    .height(48.dp)
            )



            Spacer(modifier = Modifier.height(15.dp))

            Button(
                onClick = {

                    onStart.invoke(text, selectedUnit.label, mode.label)

                    val intent = Intent(ACTION_SHOW_FLOATING_VIEWS)
                    intent.setPackage(context.packageName) // important for >= API 33
                    context.sendBroadcast(intent)
                    onDismiss.invoke()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(text = "Start", fontWeight = FontWeight.Normal)
            }

        }

    }
}





