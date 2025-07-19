package com.example.autoclicker.Templates.Data.Repository

import com.example.autoclicker.Templates.Data.Data_rousource.AutoClickerDao
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository
import kotlinx.coroutines.flow.Flow

class TemplateRepositoryImp (val autoClickerDao: AutoClickerDao): TemplateRepository {
    override fun getAllTemplate(): Flow<List<Template>> {
       return autoClickerDao.getAllTemplate()
    }

    override fun getTemplateName(): Flow<List<String>> {
        return autoClickerDao.getTemplateNames()
    }


    override suspend fun insertTemplate(tem: Template) {
       autoClickerDao.insertTemplate(tem)
    }

    override suspend fun deleteTemplate(tem: Template) {
        autoClickerDao.deleteTemplate(tem)
    }

    override suspend fun updateTemplate(tem: Template) {
        autoClickerDao.updateTemplate(tem)
    }
}