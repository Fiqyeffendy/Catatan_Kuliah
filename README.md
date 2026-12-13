# Catatan Tugas Kuliah

Aplikasi Android sederhana untuk mencatat tugas kuliah beserta mata kuliah, dosen pengampu, dan daftar langkah pengerjaan (subtugas). Dibuat menggunakan Kotlin dan Jetpack Compose (Material 3) dengan pola MVI dan Repository Pattern.

Data disimpan di memory (`mutableListOf`) di dalam `KuliahRepository` dan sudah diisi data awal agar langsung bisa dicoba saat aplikasi dijalankan.

## Fitur

- Ringkasan di bagian atas untuk melihat jumlah total tugas, tugas belum selesai, dan tugas selesai.
- Tiga tab utama: Tugas, Mata Kuliah, dan Dosen, dengan tombol tambah sesuai tab yang sedang dibuka.
- Tambah, hapus, dan tandai selesai pada tugas maupun subtugas.
- Progress pengerjaan subtugas pada setiap kartu tugas.
- Validasi sederhana pada form sebelum data disimpan.
- Penanganan relasi saat hapus data:
  - Hapus tugas ikut menghapus subtugasnya.
  - Hapus mata kuliah ikut menghapus tugas dan subtugas di bawahnya.
  - Hapus dosen ditahan jika dosen tersebut masih dipakai di mata kuliah.

## Struktur Folder

```
com/example/catatan_kuliah/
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

## Relasi Data (4 Tabel)

1. `Dosen` (`id`, `nama`, `email`, `noHp`)
2. `MataKuliah` (`id`, `dosenId`, `kodeMatkul`, `namaMatkul`, `sks`) — terhubung ke `Dosen.id`
3. `Tugas` (`id`, `mataKuliahId`, `judul`, `deskripsi`, `deadline`, `prioritas`, `isSelesai`) — terhubung ke `MataKuliah.id`
4. `SubTugas` (`id`, `tugasId`, `namaLangkah`, `isSelesai`) — terhubung ke `Tugas.id`

## Cara Menjalankan

1. Buka folder project ini di Android Studio.
2. Tunggu proses Gradle sync selesai.
3. Jalankan aplikasi di emulator atau perangkat Android (minimal Android 7.0 / API 24).
