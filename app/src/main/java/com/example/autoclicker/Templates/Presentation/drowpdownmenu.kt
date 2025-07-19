package com.example.autoclicker.Templates.Presentation



import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import coil.compose.AsyncImagePainter.State.Empty.painter
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.customOutlineShape
import com.example.autoclicker.R
import com.example.autoclicker.ui.theme.backgroundDark


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dropDownMenu(
    selectedValue: String,
    onTextChange: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
    fixedHeight: Dp = 48.dp
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf(selectedValue) }
    val iconRes = if (expanded) R.drawable.ic_dropdown_up else R.drawable.ic_dropdown

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(fixedHeight)
                .customOutlineShape()
                .menuAnchor() // This connects the Box to the ExposedDropdownMenu
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedText.ifEmpty { "Select an option" },
                    color = Color.Black,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,

                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = "Dropdown Icon",
                    tint = Color.Black,
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchTextFieldWidth = true)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = Color.Black,
                            fontWeight = FontWeight.Normal,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )

                           },
                    onClick = {
                        selectedText = option
                        onTextChange(selectedText)
                        expanded = false
                    }
                )
            }
        }
    }
}
