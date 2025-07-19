package com.example.autoclicker.Templates.Domain.Utils

import android.content.Context
import android.net.Uri
import com.example.autoclicker.Templates.Domain.Methods.Template

sealed class TemplateEvents {

    object GetAllTemplate : TemplateEvents()
    data class ExportTemplate(val context: Context, val uri : Uri) : TemplateEvents()
    data class DeleteTemplate(val template: Template) : TemplateEvents()
    data class InsertTemplate(val template: Template) : TemplateEvents()
    data class UpdateTemplate(val template: Template) : TemplateEvents()
    object GetTemplateNames : TemplateEvents()
}