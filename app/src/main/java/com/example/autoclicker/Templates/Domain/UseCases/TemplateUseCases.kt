package com.example.autoclicker.Templates.Domain.UseCases

data class TemplateUseCases(
    val getAllTemplate: GetAllTemplateUseCase,
    val insertTemplateUseCase: InsertTemplateUseCase,
    val deleteTemplateUseCase: DeleteTemplateUseCase,
    val updateTemplateUseCase: UpdateTemplateUseCase,
    val getTemplateNamesUseCase: GetTemplateNamesUseCase
)
