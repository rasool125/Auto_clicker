package com.example.autoclicker

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.autoclicker.Commons.Domain.Methods.StopAfterOptions
import com.example.autoclicker.Commons.Domain.Utils.ACTION_CLEAR_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.ACTION_CLOSE
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SAVE
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SETTING
import com.example.autoclicker.Commons.Domain.Utils.SERVICE_BUTTON_CLICK_KEY
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Home.Domain.Methods.TimeUnitOption
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Utils.TemplateEvents
import com.example.autoclicker.Templates.Presentation.CustomTextField
import com.example.autoclicker.Templates.Presentation.TemplateViewModel
import com.example.autoclicker.Templates.Presentation.dropDownMenu
import com.example.autoclicker.ui.theme.primaryColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class TransparentActivity : ComponentActivity() {
    @SuppressLint("CoroutineCreationDuringComposition")
    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        setTheme(R.style.Theme_Transparent)
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {

            val context = LocalContext.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                val templateViewModel: TemplateViewModel = koinViewModel()
                val sharedViewModel: SharedViewModel = koinViewModel()

                sharedViewModel.getTemplate()

                var selectedMode by remember { mutableStateOf<Template?>(null) }

                LaunchedEffect(true) {
                    sharedViewModel.selectedMode.collectLatest { selected ->
                        if (selected != null) {
                            selectedMode = selected
                        } else {
                            selectedMode = Template(
                                id = 0,
                                name = "",
                                unit = TimeUnitOption.MILLISECOND.label,
                                timestamp = 100
                            )
                        }
                    }
                }

                Log.d("mode__", "onCreate: $selectedMode")

                var isSaveSheetVisible by remember { mutableStateOf(false) }
                var isSettingSheetVisible by remember { mutableStateOf(false) }
                var isShowDialogOnExit by remember { mutableStateOf(false) }

                templateViewModel.onEvents(TemplateEvents.GetTemplateNames)
                val scope  = rememberCoroutineScope()

                val myString = intent.getStringExtra(SERVICE_BUTTON_CLICK_KEY)

                when (myString) {
                    ACTION_SAVE -> isSaveSheetVisible = true
                    ACTION_SETTING -> isSettingSheetVisible = true
                    ACTION_CLOSE -> isShowDialogOnExit = true
                }

                if (isSaveSheetVisible) {
                    var isDefaultNameReady by remember { mutableStateOf(false) }
                    var defaultName by remember { mutableStateOf("") }

                    LaunchedEffect(isSaveSheetVisible) {
                        if (isSaveSheetVisible) {
                            templateViewModel.name.collectLatest { nameList ->
                                val numbers = nameList.mapNotNull { name ->
                                    name.removePrefix("Script").toIntOrNull()
                                }
                                val nextNumber =
                                    if (numbers.isEmpty()) 1 else (numbers.maxOrNull() ?: 0) + 1
                                defaultName = "Script$nextNumber"
                                isDefaultNameReady = true
                            }
                        }
                    }

                    if (isDefaultNameReady) {
                        SaveCurrentScriptDialog(
                            defaultName = defaultName,
                            onDismiss = { bool ->
                                isSaveSheetVisible = bool
                                finish()
                            },
                            onSave = { name ->
                                selectedMode?.let {
                                    TemplateEvents.InsertTemplate(
                                        it.copy(name = name)
                                    )
                                }?.let {
                                    templateViewModel.onEvents(
                                        it
                                    )
                                }
                                isSaveSheetVisible = false
                                finish()
                            }
                        )
                    }
                }

                if (isSettingSheetVisible) {
                    selectedMode?.let {
                        SettingsDialog(
                            selectedTemplate = it,
                            onSave = { template ->
                                sharedViewModel.setMode(template)
                                isSettingSheetVisible = false
                                finish()
                            },
                            onDismiss = { bool ->
                                isSettingSheetVisible = bool
                                finish()
                            }
                        )
                    }
                }

                if (isShowDialogOnExit) {
                    SaveOnCloseDialog(
                        onSave = {




                            isShowDialogOnExit =false
                            scope.launch {
                                delay(1000)
                            }
                            isSaveSheetVisible = true
                        },
                        onDismiss = { shouldShow->

                            val intent = Intent(ACTION_CLEAR_FLOATING_VIEWS)
                            intent.setPackage(packageName)
                            sendBroadcast(intent)

                            isShowDialogOnExit = shouldShow
                            finish()
                        }
                    )
                }
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SaveCurrentScriptDialog(
        defaultName: String,
        onDismiss: (Boolean) -> Unit,
        onSave: (String) -> Unit
    ) {
        val modalBottomSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        Log.d("name__", "before : $defaultName")

        var name by remember { mutableStateOf(defaultName) }

        Log.d("name__", "after: $name")

        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            scope.launch {
                modalBottomSheetState.show()
            }
        }

        ModalBottomSheet(
            modifier = Modifier.imePadding(),
            onDismissRequest = { onDismiss(false) },
            sheetState = modalBottomSheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Name",
                    fontSize = 16.sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                CustomTextField(
                    text = name,
                    onTextChange = { name = it },
                    modifier = Modifier.height(48.dp),
                    false
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ⚡ Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { onDismiss(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(end = 8.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(
                            1.dp,
                            Color(0xFF566789).copy(alpha = 0.26f)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            color = primaryColor
                        )
                    }

                    Button(
                        onClick = {
                            // Use the current name state, fall back to default if empty
                            val finalName = if (name.isBlank()) defaultName else name
                            onSave(finalName)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 8.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(4.dp),
                        enabled = name.isNotBlank() // Optional: disable if empty
                    ) {
                        Text(
                            text = "Save",
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SaveOnCloseDialog(
        onDismiss: (Boolean) -> Unit,
        onSave: () -> Unit
    ) {
        val modalBottomSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )




        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            scope.launch {
                modalBottomSheetState.show()
            }
        }

        ModalBottomSheet(
            modifier = Modifier.imePadding(),
            onDismissRequest = { onDismiss(false) },
            sheetState = modalBottomSheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Exit",
                    fontSize = 18.sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Do you want to save this Script",
                    fontSize = 14.sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ⚡ Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(end = 8.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(
                            1.dp,
                            Color(0xFF566789).copy(alpha = 0.26f)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            color = primaryColor
                        )
                    }

                    Button(
                        onClick = {
                            onSave()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 8.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Save",
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsDialog(
        selectedTemplate: Template,
        onDismiss: (Boolean) -> Unit,
        onSave: (Template) -> Unit
    ) {
        val modalBottomSheetStateSetting =
            rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()

        // Automatically expand the sheet
        LaunchedEffect(Unit) {
            scope.launch { modalBottomSheetStateSetting.show() }
        }

        var intervalText by remember { mutableStateOf("") }
        var cycleCountText by remember { mutableStateOf("") }
        var hrsText by remember { mutableStateOf("0") }
        var minsText by remember { mutableStateOf("0") }
        var secsText by remember { mutableStateOf("1") }
        var selectedUnit by remember { mutableStateOf(TimeUnitOption.entries.find { it.label == selectedTemplate.unit }) }
        var selectedStopOptions by remember { mutableStateOf(StopAfterOptions.entries.find { it.label == selectedTemplate.StopAfter }) }

        var isVisible by remember { mutableStateOf(false) }
        var isTimeValid by remember { mutableStateOf(true) }
        var errorTxt by remember { mutableStateOf("") }

        val options = TimeUnitOption.entries
        val stopoOptions = StopAfterOptions.entries

        LaunchedEffect(selectedTemplate) {
            intervalText = selectedTemplate.timestamp.toString()
            cycleCountText = selectedTemplate.cycle.toString()
            selectedUnit = TimeUnitOption.entries.find { it.label == selectedTemplate.unit }
            selectedStopOptions = StopAfterOptions.entries.find { it.label == selectedTemplate.StopAfter }

            if (selectedStopOptions == StopAfterOptions.STOPAFTERTIME) {
                val totalSecs = (selectedTemplate.duration / 1000).toInt()
                val hours = totalSecs / 3600
                val mins = (totalSecs % 3600) / 60
                val secs = totalSecs % 60
                hrsText = hours.toString()
                minsText = mins.toString()
                secsText = secs.toString()
            }
        }

        val isValidInput = intervalText.toLongOrNull() != null && intervalText.isNotBlank()

        ModalBottomSheet(
            modifier = Modifier
                .imePadding()
                .navigationBarsPadding(),
            onDismissRequest = { onDismiss(false) },
            sheetState = modalBottomSheetStateSetting,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column {
                Text(
                    "Interval",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryColor,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )
                Spacer(modifier = Modifier.height(15.dp))

                CustomTextField(
                    text = intervalText,
                    onTextChange = {
                        val trimmed = it.trim()
                        intervalText = trimmed
                        isVisible = trimmed.toLongOrNull()?.let { value -> value <= 50 } ?: false
                    },
                    modifier = Modifier
                        .padding(15.dp, 0.dp)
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
                    "Unit",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryColor,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))


                Log.d("luck__", "SettingsDialog: ${selectedUnit?.label}")

                dropDownMenu(
                    selectedValue = selectedUnit?.label ?: "",
                    options = options.map { it.label },
                    onTextChange = { label ->
                        selectedUnit = options.firstOrNull { it.label == label }
                    },
                    modifier = Modifier
                        .padding(horizontal = 15.dp)
                        .height(48.dp)
                )


                Spacer(modifier = Modifier.height(15.dp))


                Text(
                    "Stop After",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryColor,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Log.d("tag___", "SettingsDialog:  ${selectedStopOptions?.label}")

                dropDownMenu(
                    selectedValue = selectedStopOptions?.label ?: "",
                    options = stopoOptions.map { it.label },
                    onTextChange = { label ->
                        Log.d("tag___", "Dropdown selected: $label")
                        selectedStopOptions = stopoOptions.firstOrNull { it.label == label }
                        Log.d(
                            "tag___",
                            "Updated selectedStopOptions: ${selectedStopOptions?.label}"
                        )
                    },
                    modifier = Modifier
                        .padding(horizontal = 15.dp)
                        .height(48.dp)
                )

                if (selectedStopOptions == StopAfterOptions.CYClE) {
                    Spacer(modifier = Modifier.height(15.dp))
                    Text(
                        "Cycle",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                    CustomTextField(
                        text = cycleCountText,
                        onTextChange = {
                            val trimmed = it.trim()
                            cycleCountText = trimmed
                        },
                        modifier = Modifier
                            .padding(15.dp, 0.dp)
                            .height(48.dp)
                    )
                }

                if (selectedStopOptions == StopAfterOptions.STOPAFTERTIME) {
                    Spacer(modifier = Modifier.height(15.dp))
                    Row {
                        listOf(
                            Triple("hrs", hrsText) { value: String -> hrsText = value },
                            Triple("min", minsText) { value: String -> minsText = value },
                            Triple("sec", secsText) { value: String -> secsText = value }
                        ).forEach { (label, textValue, setter) ->
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    label,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = primaryColor,
                                    modifier = Modifier.padding(horizontal = 15.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                CustomTextField(
                                    text = textValue,
                                    onTextChange = {
                                        val trimmed = it.trim()
                                        setter(trimmed)
                                    },
                                    modifier = Modifier
                                        .padding(15.dp, 0.dp)
                                        .height(48.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                if (!isTimeValid) {
                    Text(
                        text = errorTxt,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = Color.Red,
                        modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                }


                Button(
                    onClick = {

                        val executionTime = if (selectedStopOptions == StopAfterOptions.STOPAFTERTIME) {
                            val h = hrsText.toIntOrNull() ?: 0
                            val m = minsText.toIntOrNull() ?: 0
                            val s = secsText.toIntOrNull() ?: 0
                            (h * 3600 + m * 60 + s) * 1000L
                        } else 1000L

                        val newTemplate = selectedTemplate.copy(
                            timestamp = intervalText.toLongOrNull() ?: selectedTemplate.timestamp,
                            unit = selectedUnit?.label ?: selectedTemplate.unit,
                            StopAfter = selectedStopOptions?.label ?: selectedTemplate.StopAfter,
                            cycle = if (selectedStopOptions == StopAfterOptions.CYClE)
                                cycleCountText.toIntOrNull() ?: 0 else 0,
                            duration = executionTime
                        )


                        when(selectedStopOptions?.label){
                            StopAfterOptions.STOPAFTERTIME.label->{
                                if(executionTime < 1000){
                                    isTimeValid = false
                                    errorTxt = "The time should be at least 1 second"
                                }else{
                                    isTimeValid =true
                                }
                            }
                            StopAfterOptions.CYClE.label->{
                                if(cycleCountText.toInt() < 1){
                                    isTimeValid = false
                                    errorTxt = "The cycle should be at least 1"
                                }else{
                                    isTimeValid =true
                                }

                            }else -> {
                                isTimeValid =true
                            }
                        }

                        if (isTimeValid){
                            onSave(newTemplate)
                        }

                    },
                    enabled = isValidInput,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text(
                        text = "Done",
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }

}








