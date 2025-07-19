package com.example.autoclicker.Templates.Data.Data_rousource

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.autoclicker.Templates.Domain.Methods.Template
import kotlinx.coroutines.flow.Flow


@Dao
interface AutoClickerDao {

    @Query("SELECT * FROM Template")
    fun getAllTemplate(): Flow<List<Template>>

    @Insert
    suspend fun insertTemplate(note: Template)

    @Delete
    suspend fun deleteTemplate(note: Template)

    @Update
    suspend fun updateTemplate(note: Template)

    @Query("SELECT name FROM Template WHERE name LIKE 'Script%'")
    fun getTemplateNames(): Flow<List<String>>




}