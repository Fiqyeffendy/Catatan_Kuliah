package com.example.catatan_kuliah.data

/**
 * Tabel 4: SubTugas
 * Menyimpan langkah-langkah kecil dari sebuah [Tugas] melalui [tugasId] (Foreign Key -> Tugas.id).
 */
data class SubTugas(
    val id: Long,
    val tugasId: Long,
    val namaLangkah: String,
    val isSelesai: Boolean = false
)
