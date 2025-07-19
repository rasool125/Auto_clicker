package com.example.autoclicker.Templates.Presentation

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.SnackbarController
import com.example.autoclicker.Commons.Domain.Utils.SnackbarEvent
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Commons.Presentation.Components.Toolbar
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Utils.TemplateEvents
import com.example.autoclicker.test.Presentation.SetNameDialog
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.io.FileOutputStream
import kotlin.math.log

@SuppressLint("CoroutineCreationDuringComposition", "UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TemplateScreen(navController: NavController) {

    val viewModel: TemplateViewModel = koinViewModel()
    val sharedViewModel: SharedViewModel = koinViewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showSheet by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf<Template?>(null) }

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                viewModel.onEvents(TemplateEvents.ExportTemplate(context, it))
            }
        }
    )



    if (showSheet) {
        BottomSheet(
            onStart = { time, unit, modeLabel ->

                Log.d("tag__", "TemplateScreen: $time  $unit  $modeLabel")
                sharedViewModel.setMode(Template(id = 0, name = "current", unit = unit, timestamp = time.toLong()))
                val intent = Intent(ACTION_SHOW_FLOATING_VIEWS).apply {
                    setPackage(context.packageName)
                }
                context.sendBroadcast(intent)
            },
            onDismiss = { showSheet = false }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            CustomExpandableFAB(
                onItemClick = { item ->
                    when (item.title) {
                        "Create New" -> showSheet = true
                        "Import" -> filePickerLauncher.launch("text/plain")
                    }
                }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Toolbar("Template") {
                navController.navigateUp()
            }

            TemplateList(
                modifier = Modifier.weight(1f),
                viewModel = viewModel
            ) { action, template ->
                when (action) {
                    1 ->{
                        selectedTemplate = template
                        showRenameDialog = true

                    }
                    2 -> {
                        selectedTemplate = template
                        showDialog = true
                    }
                    3 -> {
                        viewModel.onEvents(
                            TemplateEvents.InsertTemplate(
                                Template(0, template.name, template.timestamp, template.mode)
                            )
                        )

                        scope.launch {
                            SnackbarController.sendEvent(
                                event = SnackbarEvent(
                                    message = "Create a duplicate successfully"
                                )
                            )
                        }
                    }
                    4 -> {
                        selectedTemplate = template
                        showExportDialog = true
                    }
                }
            }
        }


        if (showDialog && selectedTemplate != null) {
            DeleteConfirmationDialog(
                onConfirm = {
                    viewModel.onEvents(TemplateEvents.DeleteTemplate(selectedTemplate!!))
                    showDialog = false
                    selectedTemplate = null

                    scope.launch {
                        SnackbarController.sendEvent(
                            event = SnackbarEvent(
                                message = "Deleted successfully"
                            )
                        )
                    }
                },
                onDismiss = {
                    showDialog = false
                    selectedTemplate = null
                }
            )
        }


        if (showRenameDialog && selectedTemplate != null) {
            selectedTemplate?.name?.let { it1 ->
                RenameTemplateDialog (
                    it1,
                    title = "Remame Script",
                    onConfirm = { name->
                        selectedTemplate?.let { template ->
                            viewModel.onEvents(TemplateEvents.UpdateTemplate(Template(template.id,name,template.timestamp, template.mode)))
                        }

                        showRenameDialog = false
                        selectedTemplate = null


                        scope.launch {
                            SnackbarController.sendEvent(
                                event = SnackbarEvent(
                                    message = "Edited successfully"
                                )
                            )
                        }
                    },
                    onDismiss = {
                        showRenameDialog = false
                        selectedTemplate = null
                    }
                )
            }
        }

        if (showExportDialog && selectedTemplate != null) {
            selectedTemplate?.name?.let { it1 ->
                SetNameDialog  (
                    it1,
                    onConfirm = { name->
                        selectedTemplate?.let { template ->
                            exportTemplate(context, template, name)
                        }

                        showExportDialog = false
                        selectedTemplate = null

                        scope.launch {
                            SnackbarController.sendEvent(
                                event = SnackbarEvent(
                                    message = "Exported successfully"
                                )
                            )
                        }


                    },
                    onDismiss = {
                        showRenameDialog = false
                        selectedTemplate = null
                    }
                )
            }
        }


    }
}



fun exportTemplate(context: Context, template: Template, fileName: String = "template_export.txt") {
    val content = buildString {
        appendLine("id: ${template.id}")
        appendLine("name: ${template.name}")
        appendLine("timestamp: ${template.timestamp}")
        appendLine("mode: ${template.mode}")
    }

    val fileBytes = content.toByteArray()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        // Android 10+ (Q and above)
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = resolver.insert(collection, values)

        itemUri?.let { uri ->
            resolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(fileBytes)
            }

            // Mark as not pending so it's visible
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    } else {
        // Android 9 and below
        val downloadsDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val file = File(downloadsDir, fileName)

        try {
            FileOutputStream(file).use { outputStream ->
                outputStream.write(fileBytes)
            }
            Toast.makeText(context, "File saved to Downloads", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to save file", Toast.LENGTH_SHORT).show()
        }
    }
}


