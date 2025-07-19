package com.example.autoclicker.Templates.Presentation

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R
import com.example.autoclicker.ui.theme.primaryColor

//import com.developerstring.expandablefab_jetpackcompose.ui.theme.Pink80

// The coding and documentation of this file is done from a perspective of learning


/**This [CustomExpandableFAB] creates the UI for the FAB, a Material-3 looking Floating Action Button in Jetpack Compose that expands into a Sheet with multiple options when clicked.
 * - This composable function should be called in an floatingActionButton(value-parameter) inside of a Scaffold */
@SuppressLint("UnrememberedMutableInteractionSource")
@Composable
fun CustomExpandableFAB(
    onItemClick: (MiniFabItems) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }
    val items = listOf(
        MiniFabItems(R.drawable.ic_create_new, "Create New"),
        MiniFabItems(R.drawable.ic_import, "Import"),
    )
    Column(horizontalAlignment = Alignment.End) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(), // Fade in the entire container
            exit = fadeOut() // Fade out the entire container
        ) {
            LazyColumn(Modifier.padding(bottom = 8.dp)) {
                items(items.size) { index ->
                    // Animate each item individually
                    AnimatedVisibility(
                        visible = true, // Always visible since the parent handles visibility
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                    ) {
                        ItemUi(items[index]) { item->
                            onItemClick.invoke(item)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
        val transition = updateTransition(targetState = expanded, label = "transition")
        val rotation by transition.animateFloat(label = "rotation") {
            if (it) 315f else 0f
        }

        FloatingActionButton(
            onClick = { expanded = !expanded },
            shape = CircleShape,
            containerColor = primaryColor,
            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(0.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add, contentDescription = "", tint = Color.White,
                modifier = Modifier.rotate(rotation),

                )
        }
    }
}

@Composable
fun ItemUi(item: MiniFabItems, onItemClick: (MiniFabItems) -> Unit) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .padding(6.dp)
        ) {
            Text(
                text = item.title,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        FloatingActionButton(
            onClick = {
                onItemClick.invoke(item)
            },

            shape = CircleShape, // Makes the button circular
            containerColor = primaryColor,
            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(0.dp) // Removes elevation
        ) {
            Icon(painter = painterResource(item.icon), contentDescription = "", tint = Color.White)
        }
    }

}


data class MiniFabItems(
    val icon: Int,
    val title: String
)