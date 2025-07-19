package com.example.autoclicker.Templates.Presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R
import com.example.autoclicker.Templates.Domain.Methods.Template

@Composable
fun TemplateItem(
    template: Template,
    onEvents: (Int, Template) -> Unit,
    onPlay: (Template) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Options with icons
    val options = listOf(
        "Rename" to Icons.Default.Edit,
        "Delete" to Icons.Default.Delete,
        "Duplicate" to Icons.Default.CheckCircle,
        "Export" to Icons.Default.Share
    )

    Row(
        modifier = Modifier
            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 0.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.onBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                template.name,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color =  MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                template.mode,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color =  MaterialTheme.colorScheme.onSecondary
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_start),
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    onPlay.invoke(template)
                }
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Wrap the Icon and DropdownMenu in a Box
        Box {
            Icon(
                painter = painterResource(id = R.drawable.ic_more),
                contentDescription = "More Options",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(Color.White)// Align the dropdown to the top-end of the Box
            ) {
                options.forEach { (label, icon) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        leadingIcon = { Icon(imageVector = icon, contentDescription = label) },
                        onClick = {
                            when (label) {
                                "Rename" -> onEvents.invoke(1, template)
                                "Delete" -> onEvents.invoke(2, template)
                                "Duplicate" -> onEvents.invoke(3, template)
                                "Export" -> onEvents.invoke(4, template)
                            }
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}