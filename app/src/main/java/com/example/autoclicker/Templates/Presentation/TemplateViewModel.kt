package com.example.autoclicker.Templates.Presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoclicker.Commons.Domain.Utils.SnackbarAction
import com.example.autoclicker.Commons.Domain.Utils.SnackbarController
import com.example.autoclicker.Commons.Domain.Utils.SnackbarEvent
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.UseCases.TemplateUseCases
import com.example.autoclicker.Templates.Domain.Utils.TemplateEvents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TemplateViewModel(val templateUseCases: TemplateUseCases) : ViewModel() {


    private val _templates = MutableStateFlow<List<Template>>(emptyList())
    val templates: StateFlow<List<Template>> get() = _templates

    private val _name = MutableStateFlow<List<String>>(emptyList())
    val name : StateFlow<List<String>> get() = _name






    private fun fetchTemplates() {
        viewModelScope.launch {
            templateUseCases.getAllTemplate()
                .collect { templateList ->
                    _templates.value = templateList
                }
        }
    }

    private fun fetchTemplateName() {
        viewModelScope.launch {
            templateUseCases.getTemplateNamesUseCase()
                .collect { templateList ->
                    _name.value = templateList
                }
        }
    }

//    fun showSnackbar() {
//        viewModelScope.launch {
//            SnackbarController.sendEvent(
//                event = SnackbarEvent(
//                    message = "Hello from ViewModel",
//                    action = SnackbarAction(
//                        name = "Click me!",
//                        action = {
//                            SnackbarController.sendEvent(
//                                event = SnackbarEvent(
//                                    message = "Action pressed!"
//                                )
//                            )
//                        }
//                    )
//                )
//            )
//        }
//    }



     suspend fun parseTemplateFromTxt(context: Context, uri: Uri): Template? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val lines = inputStream?.bufferedReader()?.readLines() ?: return null

            val map = lines.associate {
                val (key, value) = it.split(":", limit = 2)
                key.trim().lowercase() to value.trim()
            }

            Template(
                id = 0,
                name = map["name"] ?: return null,
                timestamp = map["timestamp"]?.toLongOrNull() ?: System.currentTimeMillis(),
                mode = map["mode"] ?: "",
                unit = map["unit"] ?: "",
            )


        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

