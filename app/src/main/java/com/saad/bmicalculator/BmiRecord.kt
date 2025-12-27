package com.saad.bmicalculator

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BmiRecord(
    val bmi: String,
    val category: String,
    val date: String = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
)