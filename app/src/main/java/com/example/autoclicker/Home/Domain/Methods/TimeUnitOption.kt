package com.example.autoclicker.Home.Domain.Methods

enum class TimeUnitOption(val label: String) {
    MILLISECOND("Mili Second"),
    SECOND("Second"),
    MINUTE("Minute");

    override fun toString(): String = label
}
