package com.example.umarmasjid.core.model

data class HijriDate(
    val day: Int,
    val monthName: String,
    val year: Int
) {
    val formatted: String
        get() = "$day $monthName $year"
}