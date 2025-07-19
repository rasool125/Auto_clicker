package com.example.autoclicker.Templates.Domain.Methods

import androidx.core.text.util.LocalePreferences.HourCycle
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.autoclicker.Commons.Domain.Methods.StopAfterOptions

@Entity
data class Template(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String,
    val timestamp :Long,
    val unit : String,
    val mode : String = "Multi Mode",
    val swipeIntervalMs: Long = 1000L,
    val StopAfter: String = StopAfterOptions.NEVERSTOP.label,
    val duration : Long =10000,
    val cycle: Int = 10
)


