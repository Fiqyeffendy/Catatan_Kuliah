package com.example.catatan_kuliah.data

/**
 * Tabel 2: MataKuliah
 * Berelasi ke [Dosen] melalui [dosenId] (Foreign Key -> Dosen.id).
 */
data class MataKuliah(
    val id: Long,
    val dosenId: Long,
    val kodeMatkul: String,
    val namaMatkul: String,
    val sks: Int
)
