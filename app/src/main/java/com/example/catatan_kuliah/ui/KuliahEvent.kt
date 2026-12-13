package com.example.catatan_kuliah.ui

import com.example.catatan_kuliah.data.PrioritasTugas

/**
 * Seluruh aksi/intent pengguna yang dikirim dari UI ke [KuliahViewModel] (MVI).
 */
sealed interface KuliahEvent {
    // Navigasi Tab & Feedback
    data class PilihTab(val tab: KuliahTab) : KuliahEvent
    data object TutupError : KuliahEvent

    // Kontrol Dialog Tambah
    data object BukaDialogTambahSesuaiTab : KuliahEvent
    data object TutupSemuaDialog : KuliahEvent

    // Aksi Tabel Tugas
    data class UbahJudulTugas(val nilai: String) : KuliahEvent
    data class UbahDeskripsiTugas(val nilai: String) : KuliahEvent
    data class UbahDeadlineTugas(val nilai: String) : KuliahEvent
    data class PilihPrioritasTugas(val prioritas: PrioritasTugas) : KuliahEvent
    data class PilihMataKuliahTugas(val mataKuliahId: Long) : KuliahEvent
    data object SimpanTugas : KuliahEvent
    data class ToggleSelesaiTugas(val tugasId: Long) : KuliahEvent
    data class HapusTugas(val tugasId: Long) : KuliahEvent

    // Aksi Tabel SubTugas
    data class BukaInputSubTugas(val tugasId: Long) : KuliahEvent
    data object TutupInputSubTugas : KuliahEvent
    data class UbahNamaSubTugas(val nilai: String) : KuliahEvent
    data object SimpanSubTugas : KuliahEvent
    data class ToggleSelesaiSubTugas(val subTugasId: Long) : KuliahEvent
    data class HapusSubTugas(val subTugasId: Long) : KuliahEvent

    // Aksi Tabel MataKuliah
    data class UbahKodeMatkul(val nilai: String) : KuliahEvent
    data class UbahNamaMatkul(val nilai: String) : KuliahEvent
    data class UbahSksMatkul(val nilai: String) : KuliahEvent
    data class PilihDosenMatkul(val dosenId: Long) : KuliahEvent
    data object SimpanMataKuliah : KuliahEvent
    data class HapusMataKuliah(val mataKuliahId: Long) : KuliahEvent

    // Aksi Tabel Dosen
    data class UbahNamaDosen(val nilai: String) : KuliahEvent
    data class UbahEmailDosen(val nilai: String) : KuliahEvent
    data class UbahNoHpDosen(val nilai: String) : KuliahEvent
    data object SimpanDosen : KuliahEvent
    data class HapusDosen(val dosenId: Long) : KuliahEvent
}
