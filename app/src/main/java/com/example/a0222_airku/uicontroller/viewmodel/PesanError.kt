package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import com.example.airku.R

// Aturan validasi (sama dengan backend).
// Mengembalikan id pesan error di strings.xml, atau null kalau valid.
object PesanError {
    private val POLA_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val POLA_NO_HP = Regex("^[0-9]{10,15}$")
    private const val PASSWORD_MIN = 8

    @StringRes
    fun wajib(nilai: String, @StringRes pesan: Int): Int? = if (nilai.isBlank()) pesan else null

    @StringRes
    fun email(nilai: String): Int? = when {
        nilai.isBlank() -> R.string.error_email_wajib
        !POLA_EMAIL.matches(nilai.trim()) -> R.string.error_email_format
        else -> null
    }

    @StringRes
    fun noHp(nilai: String): Int? = when {
        nilai.isBlank() -> R.string.error_nohp_wajib
        !POLA_NO_HP.matches(nilai.trim()) -> R.string.error_nohp_format
        else -> null
    }

    // wajib = false dipakai saat ubah password (kosong = tidak diganti)
    @StringRes
    fun password(nilai: String, wajib: Boolean = true): Int? = when {
        nilai.isEmpty() -> if (wajib) R.string.error_password_wajib else null
        nilai.length < PASSWORD_MIN -> R.string.error_password_min
        else -> null
    }
}