package com.example.autoclicker.Templates.Data.Data_rousource

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.autoclicker.Templates.Domain.Methods.Template

@Database(entities = [Template::class], version = 1, exportSchema = false)
abstract class AutoClickerDatabase : RoomDatabase() {
    abstract fun autoClickerDao(): AutoClickerDao
}