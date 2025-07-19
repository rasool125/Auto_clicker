package com.example.autoclicker.Templates.Presentation

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.R
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Utils.TemplateEvents
import org.koin.androidx.compose.koinViewModel

@Composable
fun TemplateList(
    modifier: Modifier = Modifier,
    viewModel: TemplateViewModel,
    onEvent: (Int, Template) -> Unit
) {
    viewModel.onEvents(TemplateEvents.GetAllTemplate)

    val sharedViewModel: SharedViewModel = koinViewModel()

    val templateList by viewModel.templates.collectAsState()

    val context = LocalContext.current


    Log.d("this__", "TemplateList: ${templateList.size}")

    Box(modifier = modifier.fillMaxWidth()) {
        if (templateList.isEmpty()) {
            // Show Placeholder when list is empty
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_script_palceholder), // Replace with your image
                    contentDescription = "Placeholder Image",
                    modifier = Modifier.size(100.dp) // Adjust size
                )

                Text(
                    "Tap Plus to create new or Import",
                    fontWeight = FontWeight.Normal,
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontFamily = fontFamily,
                    modifier = Modifier.padding(4.dp)
                )
            }
        } else {
            // Show List when templates are available
            LazyColumn {
                items(templateList) { template ->
                    TemplateItem(template = template,
                        onEvents = { value, temp ->
                            onEvent.invoke(value, temp)
                        },
                        onPlay = { item ->
                            sharedViewModel.setMode(item)

                            val intent = Intent(ACTION_SHOW_FLOATING_VIEWS)
                            intent.setPackage(context.packageName)
                            context.sendBroadcast(intent)
                        })
                }
            }
        }
    }
}

