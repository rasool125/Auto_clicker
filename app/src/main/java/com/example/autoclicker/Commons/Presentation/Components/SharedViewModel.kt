package com.example.autoclicker.Commons.Presentation.Components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoclicker.Commons.Data.Data_rousource.DataStoreManager
import com.example.autoclicker.Templates.Domain.Methods.Template
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SharedViewModel(private val dataStoreManager: DataStoreManager): ViewModel() {

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    private val _selectedMode = MutableStateFlow<Template?>(null)
    val selectedMode: StateFlow<Template?> = _selectedMode.asStateFlow()



    private val _isStarted = MutableStateFlow(true)
    val isStarted: StateFlow<Boolean> = _isStarted.asStateFlow()


    init {
        viewModelScope.launch {
            dataStoreManager.isDarkTheme.collect { isDark ->
                _isDarkTheme.value = isDark
            }

            dataStoreManager.getCurrentTemplate().collect { template ->
                _selectedMode.value = template
            }
        }
    }

     fun getTemplate() {
         viewModelScope.launch {
             dataStoreManager.getCurrentTemplate().collect { template ->
                 _selectedMode.value = template
             }
         }
    }

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setDarkTheme(isDark)
        }
    }

    fun setMode(template: Template) {
        viewModelScope.launch {
            dataStoreManager.saveCurrentTemplate(template)
        }
    }

    fun getStarted() {
        viewModelScope.launch {
            dataStoreManager.getStarted().collect { isStarted ->
                _isStarted.value = isStarted
            }
        }
    }

    fun setStarted(isStarded: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setStarted(isStarded)
        }
    }

    fun startClicker() {
        // Your logic here
        _isStarted.value = true
    }

    fun stopClicker() {
        // Your logic here
        _isStarted.value = false
    }
}




