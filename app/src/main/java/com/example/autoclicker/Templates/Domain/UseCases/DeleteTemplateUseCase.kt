package com.example.autoclicker.Templates.Domain.UseCases

import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository

class DeleteTemplateUseCase(val templateRepository: TemplateRepository) {
    suspend operator fun invoke(template: Template) = templateRepository.deleteTemplate(template)
}