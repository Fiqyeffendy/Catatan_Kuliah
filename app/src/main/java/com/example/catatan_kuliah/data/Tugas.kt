package com.example.catatan_kuliah.data

/**
 * Tingkat prioritas untuk setiap tugas kuliah.
 */
enum class PrioritasTugas(val label: String) {
    RENDAH("Rendah"),
    SEDANG("Sedang"),
    TINGGI("Tinggi")
}

/**
 * Tabel 3: Tugas
 * Berelasi ke [MataKuliah] melalui [mataKuliahId] (Foreign Key -> MataKuliah.id).
 */
data class Tugas(
    val id: Long,
    val mataKuliahId: Long,
    val judul: String,
    val deskripsi: String,
    val deadline: String,
    val prioritas: PrioritasTugas,
    val isSelesai: Boolean = false
)
