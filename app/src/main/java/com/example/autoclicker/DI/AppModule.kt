package com.example.autoclicker.DI


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.autoclicker.Commons.Data.Data_rousource.DataStoreManager
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Templates.Data.Data_rousource.AutoClickerDatabase
import com.example.autoclicker.Templates.Data.Repository.TemplateRepositoryImp
import com.example.autoclicker.Templates.Domain.Repository.TemplateRepository
import com.example.autoclicker.Templates.Domain.UseCases.DeleteTemplateUseCase
import com.example.autoclicker.Templates.Domain.UseCases.GetAllTemplateUseCase
import com.example.autoclicker.Templates.Domain.UseCases.GetTemplateNamesUseCase
import com.example.autoclicker.Templates.Domain.UseCases.InsertTemplateUseCase
import com.example.autoclicker.Templates.Domain.UseCases.TemplateUseCases
import com.example.autoclicker.Templates.Domain.UseCases.UpdateTemplateUseCase
import com.example.autoclicker.Templates.Presentation.TemplateViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module


object MyAppModule {


    val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

    fun getModule(ApplicationClass: MainApplication): Module {
        return module {
            // Database & DataStore
            single<DataStore<Preferences>> { androidContext().dataStore }

            // Provide Database
            single {
                Room.databaseBuilder(get(), AutoClickerDatabase::class.java, "app_database")
                    .fallbackToDestructiveMigration()
                    .build()
            }

            // Provide DAO
            single { get<AutoClickerDatabase>().autoClickerDao() }

            single<TemplateRepository> { TemplateRepositoryImp(get()) }

            single { GetAllTemplateUseCase(get()) }
            single { InsertTemplateUseCase(get()) }
            single { DeleteTemplateUseCase(get()) }
            single { UpdateTemplateUseCase(get()) }
            single { GetTemplateNamesUseCase(get()) }


            single { TemplateUseCases(get(), get(), get(), get(), get()) }

            viewModel { TemplateViewModel(get()) }
            viewModel { TemplateViewModel(get()) }
            single { DataStoreManager(androidContext()) }
            viewModel { SharedViewModel(get()) }
        }
    }
}




