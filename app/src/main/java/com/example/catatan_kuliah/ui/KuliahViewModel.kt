package com.example.catatan_kuliah.ui

import androidx.lifecycle.ViewModel
import com.example.catatan_kuliah.data.KuliahRepository
import com.example.catatan_kuliah.data.PrioritasTugas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel dengan pola MVI (Unidirectional Data Flow):
 * Menerima [KuliahEvent] lewat [onEvent], memproses ke [KuliahRepository],
 * dan memancarkan state terbaru melalui [uiState].
 */
class KuliahViewModel(
    private val repository: KuliahRepository = KuliahRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(KuliahUiState())
    val uiState: StateFlow<KuliahUiState> = _uiState.asStateFlow()

    init {
        muatUlangData()
    }

    fun onEvent(event: KuliahEvent) {
        when (event) {
            is KuliahEvent.PilihTab -> {
                _uiState.update {
                    it.copy(
                        tabAktif = event.tab,
                        errorMessage = null,
                        subTugasTargetTugasId = null,
                        inputNamaSubTugas = ""
                    )
                }
            }

            KuliahEvent.TutupError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }

            KuliahEvent.BukaDialogTambahSesuaiTab -> bukaDialogTambahSesuaiTab()

            KuliahEvent.TutupSemuaDialog -> {
                _uiState.update {
                    it.copy(
                        isDialogTambahTugasTerbuka = false,
                        isDialogTambahMatkulTerbuka = false,
                        isDialogTambahDosenTerbuka = false,
                        errorMessage = null
                    )
                }
            }

            // ---- Tugas ----
            is KuliahEvent.UbahJudulTugas -> {
                _uiState.update { it.copy(inputJudulTugas = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahDeskripsiTugas -> {
                _uiState.update { it.copy(inputDeskripsiTugas = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahDeadlineTugas -> {
                _uiState.update { it.copy(inputDeadlineTugas = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.PilihPrioritasTugas -> {
                _uiState.update { it.copy(inputPrioritasTugas = event.prioritas, errorMessage = null) }
            }

            is KuliahEvent.PilihMataKuliahTugas -> {
                _uiState.update { it.copy(inputMataKuliahIdTugas = event.mataKuliahId, errorMessage = null) }
            }

            KuliahEvent.SimpanTugas -> simpanTugas()

            is KuliahEvent.ToggleSelesaiTugas -> {
                repository.toggleTugasSelesai(event.tugasId)
                muatUlangData()
            }

            is KuliahEvent.HapusTugas -> {
                repository.hapusTugas(event.tugasId)
                _uiState.update { state ->
                    if (state.subTugasTargetTugasId == event.tugasId) {
                        state.copy(subTugasTargetTugasId = null, inputNamaSubTugas = "")
                    } else {
                        state
                    }
                }
                muatUlangData()
            }

            // ---- SubTugas ----
            is KuliahEvent.BukaInputSubTugas -> {
                _uiState.update {
                    it.copy(
                        subTugasTargetTugasId = event.tugasId,
                        inputNamaSubTugas = "",
                        errorMessage = null
                    )
                }
            }

            KuliahEvent.TutupInputSubTugas -> {
                _uiState.update {
                    it.copy(
                        subTugasTargetTugasId = null,
                        inputNamaSubTugas = "",
                        errorMessage = null
                    )
                }
            }

            is KuliahEvent.UbahNamaSubTugas -> {
                _uiState.update { it.copy(inputNamaSubTugas = event.nilai, errorMessage = null) }
            }

            KuliahEvent.SimpanSubTugas -> simpanSubTugas()

            is KuliahEvent.ToggleSelesaiSubTugas -> {
                repository.toggleSubTugasSelesai(event.subTugasId)
                muatUlangData()
            }

            is KuliahEvent.HapusSubTugas -> {
                repository.hapusSubTugas(event.subTugasId)
                muatUlangData()
            }

            // ---- Mata Kuliah ----
            is KuliahEvent.UbahKodeMatkul -> {
                _uiState.update { it.copy(inputKodeMatkul = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahNamaMatkul -> {
                _uiState.update { it.copy(inputNamaMatkul = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahSksMatkul -> {
                _uiState.update { it.copy(inputSksMatkul = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.PilihDosenMatkul -> {
                _uiState.update { it.copy(inputDosenIdMatkul = event.dosenId, errorMessage = null) }
            }

            KuliahEvent.SimpanMataKuliah -> simpanMataKuliah()

            is KuliahEvent.HapusMataKuliah -> {
                repository.hapusMataKuliah(event.mataKuliahId)
                muatUlangData()
            }

            // ---- Dosen ----
            is KuliahEvent.UbahNamaDosen -> {
                _uiState.update { it.copy(inputNamaDosen = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahEmailDosen -> {
                _uiState.update { it.copy(inputEmailDosen = event.nilai, errorMessage = null) }
            }

            is KuliahEvent.UbahNoHpDosen -> {
                _uiState.update { it.copy(inputNoHpDosen = event.nilai, errorMessage = null) }
            }

            KuliahEvent.SimpanDosen -> simpanDosen()

            is KuliahEvent.HapusDosen -> hapusDosen(event.dosenId)
        }
    }

    private fun bukaDialogTambahSesuaiTab() {
        val state = _uiState.value
        when (state.tabAktif) {
            KuliahTab.TUGAS -> {
                _uiState.update {
                    it.copy(
                        isDialogTambahTugasTerbuka = true,
                        inputJudulTugas = "",
                        inputDeskripsiTugas = "",
                        inputDeadlineTugas = "",
                        inputPrioritasTugas = PrioritasTugas.SEDANG,
                        inputMataKuliahIdTugas = it.daftarMataKuliah.firstOrNull()?.id,
                        subTugasTargetTugasId = null,
                        inputNamaSubTugas = "",
                        errorMessage = null
                    )
                }
            }

            KuliahTab.MATA_KULIAH -> {
                _uiState.update {
                    it.copy(
                        isDialogTambahMatkulTerbuka = true,
                        inputKodeMatkul = "",
                        inputNamaMatkul = "",
                        inputSksMatkul = "",
                        inputDosenIdMatkul = it.daftarDosen.firstOrNull()?.id,
                        errorMessage = null
                    )
                }
            }

            KuliahTab.DOSEN -> {
                _uiState.update {
                    it.copy(
                        isDialogTambahDosenTerbuka = true,
                        inputNamaDosen = "",
                        inputEmailDosen = "",
                        inputNoHpDosen = "",
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun simpanTugas() {
        val state = _uiState.value
        val mataKuliahId = state.inputMataKuliahIdTugas

        when {
            mataKuliahId == null || repository.getMataKuliahById(mataKuliahId) == null -> {
                _uiState.update {
                    it.copy(errorMessage = "Pilih Mata Kuliah terlebih dahulu. Jika belum ada, tambahkan di tab Mata Kuliah.")
                }
                return
            }

            state.inputJudulTugas.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Judul tugas tidak boleh kosong.") }
                return
            }

            state.inputDeadlineTugas.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Deadline tugas wajib diisi.") }
                return
            }
        }

        repository.tambahTugas(
            mataKuliahId = mataKuliahId,
            judul = state.inputJudulTugas,
            deskripsi = state.inputDeskripsiTugas,
            deadline = state.inputDeadlineTugas,
            prioritas = state.inputPrioritasTugas
        )

        _uiState.update {
            it.copy(
                isDialogTambahTugasTerbuka = false,
                inputJudulTugas = "",
                inputDeskripsiTugas = "",
                inputDeadlineTugas = "",
                inputPrioritasTugas = PrioritasTugas.SEDANG,
                errorMessage = null
            )
        }
        muatUlangData()
    }

    private fun simpanSubTugas() {
        val state = _uiState.value
        val tugasId = state.subTugasTargetTugasId

        when {
            tugasId == null || repository.getTugasById(tugasId) == null -> {
                _uiState.update { it.copy(errorMessage = "Tugas induk tidak ditemukan.") }
                return
            }

            state.inputNamaSubTugas.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nama langkah subtugas tidak boleh kosong.") }
                return
            }
        }

        repository.tambahSubTugas(
            tugasId = tugasId,
            namaLangkah = state.inputNamaSubTugas
        )

        _uiState.update {
            it.copy(
                inputNamaSubTugas = "",
                subTugasTargetTugasId = null,
                errorMessage = null
            )
        }
        muatUlangData()
    }

    private fun simpanMataKuliah() {
        val state = _uiState.value
        val dosenId = state.inputDosenIdMatkul
        val sks = state.inputSksMatkul.trim().toIntOrNull()

        when {
            dosenId == null || repository.getDosenById(dosenId) == null -> {
                _uiState.update {
                    it.copy(errorMessage = "Pilih Dosen pengampu terlebih dahulu. Jika belum ada, tambahkan di tab Dosen.")
                }
                return
            }

            state.inputKodeMatkul.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Kode mata kuliah tidak boleh kosong.") }
                return
            }

            state.inputNamaMatkul.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nama mata kuliah tidak boleh kosong.") }
                return
            }

            sks == null || sks !in 1..6 -> {
                _uiState.update { it.copy(errorMessage = "Jumlah SKS harus berupa angka antara 1 sampai 6.") }
                return
            }
        }

        repository.tambahMataKuliah(
            dosenId = dosenId,
            kodeMatkul = state.inputKodeMatkul,
            namaMatkul = state.inputNamaMatkul,
            sks = sks
        )

        _uiState.update {
            it.copy(
                isDialogTambahMatkulTerbuka = false,
                inputKodeMatkul = "",
                inputNamaMatkul = "",
                inputSksMatkul = "",
                errorMessage = null
            )
        }
        muatUlangData()
    }

    private fun simpanDosen() {
        val state = _uiState.value

        when {
            state.inputNamaDosen.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nama dosen tidak boleh kosong.") }
                return
            }

            state.inputEmailDosen.isBlank() || !state.inputEmailDosen.contains("@") -> {
                _uiState.update { it.copy(errorMessage = "Masukkan alamat email dosen yang valid.") }
                return
            }

            state.inputNoHpDosen.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nomor HP dosen tidak boleh kosong.") }
                return
            }
        }

        repository.tambahDosen(
            nama = state.inputNamaDosen,
            email = state.inputEmailDosen,
            noHp = state.inputNoHpDosen
        )

        _uiState.update {
            it.copy(
                isDialogTambahDosenTerbuka = false,
                inputNamaDosen = "",
                inputEmailDosen = "",
                inputNoHpDosen = "",
                errorMessage = null
            )
        }
        muatUlangData()
    }

    private fun hapusDosen(dosenId: Long) {
        val berhasil = repository.hapusDosen(dosenId)
        if (!berhasil) {
            val dosen = repository.getDosenById(dosenId)
            val jumlahMatkul = repository.getMataKuliahByDosenId(dosenId).size
            val namaDosen = dosen?.nama ?: "Dosen"
            _uiState.update {
                it.copy(
                    errorMessage = "$namaDosen tidak dapat dihapus karena masih mengampu $jumlahMatkul mata kuliah."
                )
            }
            return
        }
        _uiState.update { it.copy(errorMessage = null) }
        muatUlangData()
    }

    private fun muatUlangData() {
        val daftarDosen = repository.getAllDosen()
        val daftarMataKuliah = repository.getAllMataKuliah()
        val daftarTugas = repository.getAllTugas()
        val daftarSubTugas = repository.getAllSubTugas()

        val dosenById = daftarDosen.associateBy { it.id }
        val mataKuliahById = daftarMataKuliah.associateBy { it.id }
        val subTugasByTugasId = daftarTugas.associate { tugas ->
            tugas.id to repository.getSubTugasByTugasId(tugas.id)
        }
        val jumlahTugasByMataKuliahId = daftarMataKuliah.associate { matkul ->
            matkul.id to repository.getTugasByMataKuliahId(matkul.id).size
        }
        val jumlahMatkulByDosenId = daftarDosen.associate { dosen ->
            dosen.id to repository.getMataKuliahByDosenId(dosen.id).size
        }

        val totalTugas = daftarTugas.size
        val tugasSelesai = daftarTugas.count { it.isSelesai }
        val tugasBelumSelesai = totalTugas - tugasSelesai

        _uiState.update { state ->
            state.copy(
                daftarDosen = daftarDosen,
                daftarMataKuliah = daftarMataKuliah,
                daftarTugas = daftarTugas,
                daftarSubTugas = daftarSubTugas,
                dosenById = dosenById,
                mataKuliahById = mataKuliahById,
                subTugasByTugasId = subTugasByTugasId,
                jumlahTugasByMataKuliahId = jumlahTugasByMataKuliahId,
                jumlahMatkulByDosenId = jumlahMatkulByDosenId,
                totalTugas = totalTugas,
                tugasSelesai = tugasSelesai,
                tugasBelumSelesai = tugasBelumSelesai
            )
        }
    }
}
