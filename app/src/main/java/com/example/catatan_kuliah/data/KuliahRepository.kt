package com.example.catatan_kuliah.data

/**
 * Repository penyimpanan in-memory (tanpa Room/SQLite) yang mengelola 4 tabel berelasi:
 * Dosen -> MataKuliah -> Tugas -> SubTugas.
 */
class KuliahRepository {

    private var nextDosenId = 4L
    private var nextMataKuliahId = 4L
    private var nextTugasId = 4L
    private var nextSubTugasId = 7L

    private val daftarDosen = mutableListOf(
        Dosen(
            id = 1L,
            nama = "Dr. Budi Santoso, M.Kom.",
            email = "budi.santoso@kampus.ac.id",
            noHp = "0812-3456-7890"
        ),
        Dosen(
            id = 2L,
            nama = "Siti Rahmawati, S.T., M.T.",
            email = "siti.rahmawati@kampus.ac.id",
            noHp = "0813-9876-5432"
        ),
        Dosen(
            id = 3L,
            nama = "Ahmad Fauzi, M.Cs.",
            email = "ahmad.fauzi@kampus.ac.id",
            noHp = "0856-1122-3344"
        )
    )

    private val daftarMataKuliah = mutableListOf(
        MataKuliah(
            id = 1L,
            dosenId = 1L,
            kodeMatkul = "IF301",
            namaMatkul = "Pemrograman Mobile",
            sks = 3
        ),
        MataKuliah(
            id = 2L,
            dosenId = 2L,
            kodeMatkul = "IF302",
            namaMatkul = "Basis Data Lanjut",
            sks = 3
        ),
        MataKuliah(
            id = 3L,
            dosenId = 3L,
            kodeMatkul = "IF305",
            namaMatkul = "Rekayasa Perangkat Lunak",
            sks = 4
        )
    )

    private val daftarTugas = mutableListOf(
        Tugas(
            id = 1L,
            mataKuliahId = 1L,
            judul = "Aplikasi Catatan Tugas Compose",
            deskripsi = "Implementasikan arsitektur MVI dan Repository Pattern menggunakan Jetpack Compose Material 3.",
            deadline = "20 Des 2026",
            prioritas = PrioritasTugas.TINGGI,
            isSelesai = false
        ),
        Tugas(
            id = 2L,
            mataKuliahId = 2L,
            judul = "Normalisasi & Optimasi Query SQL",
            deskripsi = "Rancang skema 3NF dan lakukan analisis execution plan untuk 5 query relasional.",
            deadline = "23 Des 2026",
            prioritas = PrioritasTugas.SEDANG,
            isSelesai = false
        ),
        Tugas(
            id = 3L,
            mataKuliahId = 3L,
            judul = "Dokumen SRS & Diagram UML",
            deskripsi = "Susun spesifikasi kebutuhan perangkat lunak beserta Use Case dan Activity Diagram.",
            deadline = "15 Des 2026",
            prioritas = PrioritasTugas.RENDAH,
            isSelesai = true
        )
    )

    private val daftarSubTugas = mutableListOf(
        SubTugas(
            id = 1L,
            tugasId = 1L,
            namaLangkah = "Buat 4 model data berelasi (Dosen, MataKuliah, Tugas, SubTugas)",
            isSelesai = true
        ),
        SubTugas(
            id = 2L,
            tugasId = 1L,
            namaLangkah = "Implementasi ViewModel dengan StateFlow dan pola MVI",
            isSelesai = true
        ),
        SubTugas(
            id = 3L,
            tugasId = 1L,
            namaLangkah = "Susun tampilan antarmuka Material 3 untuk 3 tab",
            isSelesai = false
        ),
        SubTugas(
            id = 4L,
            tugasId = 2L,
            namaLangkah = "Gambar ERD dari studi kasus akademik",
            isSelesai = true
        ),
        SubTugas(
            id = 5L,
            tugasId = 2L,
            namaLangkah = "Uji perbandingan performa index pada tabel transaksi",
            isSelesai = false
        ),
        SubTugas(
            id = 6L,
            tugasId = 3L,
            namaLangkah = "Finalisasi revisi dokumen bersama anggota kelompok",
            isSelesai = true
        )
    )

    // ==================== READ (Ambil Semua) ====================

    fun getAllDosen(): List<Dosen> = daftarDosen.toList()

    fun getAllMataKuliah(): List<MataKuliah> = daftarMataKuliah.toList()

    fun getAllTugas(): List<Tugas> = daftarTugas.toList()

    fun getAllSubTugas(): List<SubTugas> = daftarSubTugas.toList()

    // ==================== LOOKUP RELASI ====================

    fun getDosenById(id: Long): Dosen? = daftarDosen.find { it.id == id }

    fun getMataKuliahById(id: Long): MataKuliah? = daftarMataKuliah.find { it.id == id }

    fun getTugasById(id: Long): Tugas? = daftarTugas.find { it.id == id }

    fun getMataKuliahByDosenId(dosenId: Long): List<MataKuliah> =
        daftarMataKuliah.filter { it.dosenId == dosenId }

    fun getTugasByMataKuliahId(mataKuliahId: Long): List<Tugas> =
        daftarTugas.filter { it.mataKuliahId == mataKuliahId }

    fun getSubTugasByTugasId(tugasId: Long): List<SubTugas> =
        daftarSubTugas.filter { it.tugasId == tugasId }

    // ==================== CREATE (Tambah) ====================

    fun tambahDosen(nama: String, email: String, noHp: String): Dosen {
        val dosenBaru = Dosen(
            id = nextDosenId++,
            nama = nama.trim(),
            email = email.trim(),
            noHp = noHp.trim()
        )
        daftarDosen.add(dosenBaru)
        return dosenBaru
    }

    fun tambahMataKuliah(
        dosenId: Long,
        kodeMatkul: String,
        namaMatkul: String,
        sks: Int
    ): MataKuliah {
        val matkulBaru = MataKuliah(
            id = nextMataKuliahId++,
            dosenId = dosenId,
            kodeMatkul = kodeMatkul.trim().uppercase(),
            namaMatkul = namaMatkul.trim(),
            sks = sks
        )
        daftarMataKuliah.add(matkulBaru)
        return matkulBaru
    }

    fun tambahTugas(
        mataKuliahId: Long,
        judul: String,
        deskripsi: String,
        deadline: String,
        prioritas: PrioritasTugas
    ): Tugas {
        val tugasBaru = Tugas(
            id = nextTugasId++,
            mataKuliahId = mataKuliahId,
            judul = judul.trim(),
            deskripsi = deskripsi.trim(),
            deadline = deadline.trim(),
            prioritas = prioritas,
            isSelesai = false
        )
        daftarTugas.add(0, tugasBaru)
        return tugasBaru
    }

    fun tambahSubTugas(tugasId: Long, namaLangkah: String): SubTugas {
        val subTugasBaru = SubTugas(
            id = nextSubTugasId++,
            tugasId = tugasId,
            namaLangkah = namaLangkah.trim(),
            isSelesai = false
        )
        daftarSubTugas.add(subTugasBaru)
        return subTugasBaru
    }

    // ==================== UPDATE (Toggle Selesai) ====================

    fun toggleTugasSelesai(tugasId: Long) {
        val index = daftarTugas.indexOfFirst { it.id == tugasId }
        if (index != -1) {
            val tugasLama = daftarTugas[index]
            daftarTugas[index] = tugasLama.copy(isSelesai = !tugasLama.isSelesai)
        }
    }

    fun toggleSubTugasSelesai(subTugasId: Long) {
        val index = daftarSubTugas.indexOfFirst { it.id == subTugasId }
        if (index != -1) {
            val subLama = daftarSubTugas[index]
            daftarSubTugas[index] = subLama.copy(isSelesai = !subLama.isSelesai)
        }
    }

    // ==================== DELETE & CASCADE DELETE ====================

    /**
     * Menghapus satu SubTugas berdasarkan ID.
     */
    fun hapusSubTugas(subTugasId: Long) {
        daftarSubTugas.removeAll { it.id == subTugasId }
    }

    /**
     * Menghapus Tugas beserta seluruh SubTugas terkait (cascade delete).
     */
    fun hapusTugas(tugasId: Long) {
        daftarSubTugas.removeAll { it.tugasId == tugasId }
        daftarTugas.removeAll { it.id == tugasId }
    }

    /**
     * Menghapus MataKuliah beserta seluruh Tugas dan SubTugas terkait (cascade delete).
     */
    fun hapusMataKuliah(mataKuliahId: Long) {
        val tugasTerkaitIds = daftarTugas
            .filter { it.mataKuliahId == mataKuliahId }
            .map { it.id }
            .toSet()

        daftarSubTugas.removeAll { it.tugasId in tugasTerkaitIds }
        daftarTugas.removeAll { it.mataKuliahId == mataKuliahId }
        daftarMataKuliah.removeAll { it.id == mataKuliahId }
    }

    /**
     * Menghapus Dosen hanya jika tidak lagi mengampu MataKuliah apa pun
     * agar integritas relasi tetap terjaga.
     *
     * @return true jika berhasil dihapus, false jika masih mengampu mata kuliah.
     */
    fun hapusDosen(dosenId: Long): Boolean {
        val masihMengampu = daftarMataKuliah.any { it.dosenId == dosenId }
        if (masihMengampu) {
            return false
        }
        return daftarDosen.removeAll { it.id == dosenId }
    }
}
