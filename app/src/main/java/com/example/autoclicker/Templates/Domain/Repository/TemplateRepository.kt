package com.example.autoclicker.Templates.Domain.Repository

import com.example.autoclicker.Templates.Domain.Methods.Template
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {
    fun getAllTemplate(): Flow<List<Template>>

    fun getTemplateName(): Flow<List<String>>

    suspend fun insertTemplate(tem: Template)

    suspend fun deleteTemplate(tem: Template)

    suspend fun updateTemplate(tem: Template)
}