package com.example.autoclicker.Templates.Domain.UseCases


import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository
import kotlinx.coroutines.flow.Flow

class GetTemplateNamesUseCase(val repository: TemplateRepository) {
    operator fun invoke(): Flow<List<String>> = repository.getTemplateName()
}