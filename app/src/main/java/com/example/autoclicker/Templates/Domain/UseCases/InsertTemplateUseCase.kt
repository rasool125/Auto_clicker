package com.example.autoclicker.Templates.Domain.UseCases

import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository

class InsertTemplateUseCase(val templateRepository: TemplateRepository) {
    suspend operator fun invoke(template: Template) = templateRepository.insertTemplate(template)
}