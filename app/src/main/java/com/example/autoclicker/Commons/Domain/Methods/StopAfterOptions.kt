package com.example.autoclicker.Commons.Domain.Methods




enum class StopAfterOptions(val label: String) {
    NEVERSTOP("neverStop"),
    STOPAFTERTIME("stopAfterTime"),
    CYClE("cycle");

    override fun toString(): String = label
}