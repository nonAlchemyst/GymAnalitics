package ru.koldun.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.dateAsString(format: String = "EE dd.MM.yyyy HH:mm"): String =
    SimpleDateFormat(format, Locale.getDefault()).format(Date(this))