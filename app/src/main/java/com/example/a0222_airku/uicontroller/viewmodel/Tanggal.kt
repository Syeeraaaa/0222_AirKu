package com.example.a0222_airku.uicontroller.viewmodel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Format tanggal yang diminta backend: YYYY-MM-DD
private const val POLA_TANGGAL = "yyyy-MM-dd"

fun hariIniIso(): String = SimpleDateFormat(POLA_TANGGAL, Locale.US).format(Date())

// DatePicker Material 3 memberi milidetik dalam zona UTC
fun millisKeIso(millis: Long): String =
    SimpleDateFormat(POLA_TANGGAL, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(millis))