# Catatan Tugas Kuliah

Aplikasi Android untuk mengelola **Dosen**, **Mata Kuliah**, **Tugas**, dan **SubTugas (Langkah Pengerjaan)** menggunakan **Kotlin**, **Jetpack Compose (Material 3)**, arsitektur **MVI (Model-View-Intent / Unidirectional Data Flow)**, serta **Repository Pattern** dengan penyimpanan in-memory (`mutableListOf`).

## Fitur Utama

- **Dashboard Ringkasan**: Menampilkan statistik **Total Tugas**, **Belum Selesai**, dan **Selesai** secara real-time.
- **Navigasi 3 Tab + FAB Adaptif**:
  - **Tab Tugas**: Menampilkan daftar tugas beserta Mata Kuliah & Dosen pengampu (hasil relasi), deadline, badge prioritas (`Rendah`, `Sedang`, `Tinggi`), checkbox status selesai, tombol hapus, serta daftar **SubTugas** lengkap dengan progress bar (`x/y langkah selesai`), checkbox langkah, tombol hapus subtugas, dan input tambah langkah baru.
  - **Tab Mata Kuliah**: Menampilkan kode mata kuliah, jumlah SKS, dosen pengampu (hasil relasi), jumlah tugas terkait, serta form tambah mata kuliah dengan pilihan dosen.
  - **Tab Dosen**: Menampilkan informasi dosen (nama, email, no HP, jumlah mata kuliah yang diampu) serta form tambah dosen.
- **Validasi Input**: Memvalidasi field wajib, format email, rentang SKS (1–6), dan pilihan relasi Mata Kuliah / Dosen sebelum menyimpan data.
- **Integritas Relasi & Cascade Delete**:
  - Menghapus `Tugas` otomatis menghapus seluruh `SubTugas` yang terkait.
  - Menghapus `MataKuliah` otomatis menghapus seluruh `Tugas` dan `SubTugas` yang terkait.
  - Menghapus `Dosen` dicegah selama dosen masih mengampu minimal satu `MataKuliah` agar relasi tidak rusak, disertai pesan peringatan di UI.

## Struktur Folder

```text
app/src/main/java/com/example/catatan_kuliah/
├── MainActivity.kt
├── data/
│   ├── Dosen.kt
│   ├── MataKuliah.kt
│   ├── Tugas.kt
│   ├── SubTugas.kt
│   └── KuliahRepository.kt
└── ui/
    ├── KuliahUiState.kt
    ├── KuliahEvent.kt
    ├── KuliahViewModel.kt
    ├── KuliahScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Skema Relasi 4 Tabel (In-Memory)

```text
Dosen (1) ────────< MataKuliah (N) ────────< Tugas (N) ────────< SubTugas (N)
```

| Tabel | Primary Key | Foreign Key | Field Lainnya |
| :--- | :--- | :--- | :--- |
| **`Dosen`** | `id: Long` | - | `nama`, `email`, `noHp` |
| **`MataKuliah`** | `id: Long` | `dosenId -> Dosen.id` | `kodeMatkul`, `namaMatkul`, `sks` |
| **`Tugas`** | `id: Long` | `mataKuliahId -> MataKuliah.id` | `judul`, `deskripsi`, `deadline`, `prioritas`, `isSelesai` |
| **`SubTugas`** | `id: Long` | `tugasId -> Tugas.id` | `namaLangkah`, `isSelesai` |

## Alur Arsitektur MVI

1. **Intent (`KuliahEvent`)**: Setiap interaksi pengguna di `KuliahScreen` (ganti tab, isi form, simpan, hapus, centang selesai) dikirim sebagai `KuliahEvent` ke `KuliahViewModel.onEvent(...)`.
2. **Model / Business Logic (`KuliahViewModel` + `KuliahRepository`)**: `KuliahViewModel` memvalidasi input, memperbarui data di `KuliahRepository`, lalu memuat ulang keempat list data beserta peta relasi dan statistik dashboard ke `StateFlow<KuliahUiState>`.
3. **View (`KuliahScreen`)**: Mengamati `uiState` lewat `collectAsState()` dan merender ulang tampilan secara reaktif tanpa menyimpan logika bisnis di Composable.
