package com.example.autoclicker.Templates.Domain.UseCases

import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository
import kotlinx.coroutines.flow.Flow

class GetAllTemplateUseCase(private val repository: TemplateRepository) {
    operator fun invoke(): Flow<List<Template>> = repository.getAllTemplate()
}
