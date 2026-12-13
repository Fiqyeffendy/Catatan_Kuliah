package com.example.catatan_kuliah.data

/**
 * Tabel 1: Dosen
 * Menyimpan informasi dosen pengampu mata kuliah.
 */
data class Dosen(
    val id: Long,
    val nama: String,
    val email: String,
    val noHp: String
)
