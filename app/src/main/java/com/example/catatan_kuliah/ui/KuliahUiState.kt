package com.example.catatan_kuliah.ui

import com.example.catatan_kuliah.data.Dosen
import com.example.catatan_kuliah.data.MataKuliah
import com.example.catatan_kuliah.data.PrioritasTugas
import com.example.catatan_kuliah.data.SubTugas
import com.example.catatan_kuliah.data.Tugas

/**
 * Daftar tab utama pada aplikasi Catatan Tugas Kuliah.
 */
enum class KuliahTab(val label: String) {
    TUGAS("Tugas"),
    MATA_KULIAH("Mata Kuliah"),
    DOSEN("Dosen")
}

/**
 * Single Source of Truth (State) untuk tampilan [KuliahScreen] dalam arsitektur MVI.
 */
data class KuliahUiState(
    // 4 Tabel Data Utama
    val daftarDosen: List<Dosen> = emptyList(),
    val daftarMataKuliah: List<MataKuliah> = emptyList(),
    val daftarTugas: List<Tugas> = emptyList(),
    val daftarSubTugas: List<SubTugas> = emptyList(),

    // Peta relasi siap pakai untuk tampilan UI
    val dosenById: Map<Long, Dosen> = emptyMap(),
    val mataKuliahById: Map<Long, MataKuliah> = emptyMap(),
    val subTugasByTugasId: Map<Long, List<SubTugas>> = emptyMap(),
    val jumlahTugasByMataKuliahId: Map<Long, Int> = emptyMap(),
    val jumlahMatkulByDosenId: Map<Long, Int> = emptyMap(),

    // Tab aktif & statistik dashboard
    val tabAktif: KuliahTab = KuliahTab.TUGAS,
    val totalTugas: Int = 0,
    val tugasSelesai: Int = 0,
    val tugasBelumSelesai: Int = 0,

    // Flag dialog tambah sesuai tab
    val isDialogTambahTugasTerbuka: Boolean = false,
    val isDialogTambahMatkulTerbuka: Boolean = false,
    val isDialogTambahDosenTerbuka: Boolean = false,

    // Form input Tambah Tugas
    val inputJudulTugas: String = "",
    val inputDeskripsiTugas: String = "",
    val inputDeadlineTugas: String = "",
    val inputPrioritasTugas: PrioritasTugas = PrioritasTugas.SEDANG,
    val inputMataKuliahIdTugas: Long? = null,

    // Form inline Tambah SubTugas (per kartu Tugas)
    val subTugasTargetTugasId: Long? = null,
    val inputNamaSubTugas: String = "",

    // Form input Tambah Mata Kuliah
    val inputKodeMatkul: String = "",
    val inputNamaMatkul: String = "",
    val inputSksMatkul: String = "",
    val inputDosenIdMatkul: Long? = null,

    // Form input Tambah Dosen
    val inputNamaDosen: String = "",
    val inputEmailDosen: String = "",
    val inputNoHpDosen: String = "",

    // Pesan error validasi / pelanggaran integritas relasi
    val errorMessage: String? = null
)
