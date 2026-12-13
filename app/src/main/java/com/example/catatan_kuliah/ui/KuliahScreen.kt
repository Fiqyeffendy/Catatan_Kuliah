package com.example.catatan_kuliah.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatan_kuliah.data.Dosen
import com.example.catatan_kuliah.data.MataKuliah
import com.example.catatan_kuliah.data.PrioritasTugas
import com.example.catatan_kuliah.data.SubTugas
import com.example.catatan_kuliah.data.Tugas
import com.example.catatan_kuliah.ui.theme.Catatan_kuliahTheme

/**
 * Entry point Composable yang menghubungkan [KuliahViewModel] dengan [KuliahContent].
 */
@Composable
fun KuliahScreen(
    viewModel: KuliahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    KuliahContent(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun KuliahContent(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    val adaDialogTerbuka = uiState.isDialogTambahTugasTerbuka ||
        uiState.isDialogTambahMatkulTerbuka ||
        uiState.isDialogTambahDosenTerbuka

    val labelFab = when (uiState.tabAktif) {
        KuliahTab.TUGAS -> "Tambah Tugas"
        KuliahTab.MATA_KULIAH -> "Tambah Matkul"
        KuliahTab.DOSEN -> "Tambah Dosen"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Catatan Tugas Kuliah",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kelola tugas, mata kuliah, dan dosen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (uiState.subTugasTargetTugasId == null) {
                ExtendedFloatingActionButton(
                    onClick = { onEvent(KuliahEvent.BukaDialogTambahSesuaiTab) },
                    icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                    text = { Text(text = labelFab) }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dashboard Ringkasan ikut ter-scroll agar area daftar lebih lega
            item(key = "dashboard_ringkasan") {
                DashboardRingkasan(
                    totalTugas = uiState.totalTugas,
                    tugasBelumSelesai = uiState.tugasBelumSelesai,
                    tugasSelesai = uiState.tugasSelesai,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                )
            }

            // Navigasi 3 Tab menempel (sticky) saat daftar di-scroll
            stickyHeader(key = "navigasi_tab") {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    PrimaryTabRow(selectedTabIndex = uiState.tabAktif.ordinal) {
                        KuliahTab.entries.forEach { tab ->
                            Tab(
                                selected = uiState.tabAktif == tab,
                                onClick = { onEvent(KuliahEvent.PilihTab(tab)) },
                                text = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (uiState.tabAktif == tab) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Banner Error Umum (misal gagal hapus dosen yang masih mengampu matkul)
            if (!adaDialogTerbuka && uiState.subTugasTargetTugasId == null && uiState.errorMessage != null) {
                item(key = "error_banner") {
                    ErrorBanner(
                        pesan = uiState.errorMessage,
                        onTutup = { onEvent(KuliahEvent.TutupError) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }
            }

            // Konten sesuai Tab Aktif dalam satu LazyColumn terpadu
            when (uiState.tabAktif) {
                KuliahTab.TUGAS -> daftarTugasItems(
                    uiState = uiState,
                    onEvent = onEvent
                )

                KuliahTab.MATA_KULIAH -> daftarMataKuliahItems(
                    uiState = uiState,
                    onEvent = onEvent
                )

                KuliahTab.DOSEN -> daftarDosenItems(
                    uiState = uiState,
                    onEvent = onEvent
                )
            }
        }
    }

    // Dialog Tambah sesuai Tab
    if (uiState.isDialogTambahTugasTerbuka) {
        DialogTambahTugas(uiState = uiState, onEvent = onEvent)
    }

    if (uiState.isDialogTambahMatkulTerbuka) {
        DialogTambahMataKuliah(uiState = uiState, onEvent = onEvent)
    }

    if (uiState.isDialogTambahDosenTerbuka) {
        DialogTambahDosen(uiState = uiState, onEvent = onEvent)
    }
}

// ==================== DASHBOARD & KOMPONEN UMUM ====================

@Composable
private fun DashboardRingkasan(
    totalTugas: Int,
    tugasBelumSelesai: Int,
    tugasSelesai: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatistikCard(
            judul = "Total Tugas",
            jumlah = totalTugas,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f)
        )
        StatistikCard(
            judul = "Belum Selesai",
            jumlah = tugasBelumSelesai,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1f)
        )
        StatistikCard(
            judul = "Selesai",
            jumlah = tugasSelesai,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatistikCard(
    judul: String,
    jumlah: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = judul,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    pesan: String,
    onTutup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onTutup) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup pesan error",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    judul: String,
    deskripsi: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = deskripsi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==================== TAB 1: TUGAS & SUBTUGAS ====================

private fun LazyListScope.daftarTugasItems(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    if (uiState.daftarTugas.isEmpty()) {
        item(key = "empty_tugas") {
            EmptyState(
                judul = "Belum ada tugas kuliah",
                deskripsi = "Tekan tombol Tambah Tugas untuk mencatat tugas baru."
            )
        }
        return
    }

    items(items = uiState.daftarTugas, key = { "tugas_${it.id}" }) { tugas ->
        val mataKuliah = uiState.mataKuliahById[tugas.mataKuliahId]
        val dosen = mataKuliah?.let { uiState.dosenById[it.dosenId] }
        val subTugasList = uiState.subTugasByTugasId[tugas.id].orEmpty()
        val sedangInputSubTugas = uiState.subTugasTargetTugasId == tugas.id

        TugasCard(
            tugas = tugas,
            mataKuliah = mataKuliah,
            dosen = dosen,
            subTugasList = subTugasList,
            sedangInputSubTugas = sedangInputSubTugas,
            inputNamaSubTugas = if (sedangInputSubTugas) uiState.inputNamaSubTugas else "",
            errorSubTugas = if (sedangInputSubTugas) uiState.errorMessage else null,
            onEvent = onEvent,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun TugasCard(
    tugas: Tugas,
    mataKuliah: MataKuliah?,
    dosen: Dosen?,
    subTugasList: List<SubTugas>,
    sedangInputSubTugas: Boolean,
    inputNamaSubTugas: String,
    errorSubTugas: String?,
    onEvent: (KuliahEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val subSelesaiCount = subTugasList.count { it.isSelesai }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (tugas.isSelesai) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Baris Header: Checkbox, Judul, Badge Prioritas, Hapus
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = tugas.isSelesai,
                    onCheckedChange = { onEvent(KuliahEvent.ToggleSelesaiTugas(tugas.id)) }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp, end = 4.dp)
                ) {
                    Text(
                        text = tugas.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (tugas.isSelesai) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                        color = if (tugas.isSelesai) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrioritasBadge(prioritas = tugas.prioritas)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tugas.deadline,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(onClick = { onEvent(KuliahEvent.HapusTugas(tugas.id)) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus tugas",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Informasi Relasi Mata Kuliah & Dosen
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (mataKuliah != null) {
                            "${mataKuliah.kodeMatkul} • ${mataKuliah.namaMatkul}"
                        } else {
                            "Mata kuliah tidak ditemukan"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Dosen: ${dosen?.nama ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (tugas.deskripsi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tugas.deskripsi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Bagian Tabel ke-4: SubTugas / Langkah Pengerjaan
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Langkah Pengerjaan",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (subTugasList.isEmpty()) {
                        "Belum ada langkah"
                    } else {
                        "$subSelesaiCount/${subTugasList.size} langkah selesai"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            if (subTugasList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { subSelesaiCount.toFloat() / subTugasList.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                subTugasList.forEach { subTugas ->
                    SubTugasRow(
                        subTugas = subTugas,
                        onToggle = { onEvent(KuliahEvent.ToggleSelesaiSubTugas(subTugas.id)) },
                        onHapus = { onEvent(KuliahEvent.HapusSubTugas(subTugas.id)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (sedangInputSubTugas) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = inputNamaSubTugas,
                        onValueChange = { onEvent(KuliahEvent.UbahNamaSubTugas(it)) },
                        label = { Text("Langkah baru") },
                        placeholder = { Text("Contoh: Buat slide presentasi") },
                        singleLine = true,
                        isError = errorSubTugas != null,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorSubTugas != null) {
                        Text(
                            text = errorSubTugas,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onEvent(KuliahEvent.TutupInputSubTugas) }) {
                            Text("Batal")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { onEvent(KuliahEvent.SimpanSubTugas) }) {
                            Text("Simpan")
                        }
                    }
                }
            } else {
                TextButton(
                    onClick = { onEvent(KuliahEvent.BukaInputSubTugas(tugas.id)) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Tambah Langkah")
                }
            }
        }
    }
}

@Composable
private fun SubTugasRow(
    subTugas: SubTugas,
    onToggle: () -> Unit,
    onHapus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = subTugas.isSelesai,
            onCheckedChange = { onToggle() }
        )
        Text(
            text = subTugas.namaLangkah,
            style = MaterialTheme.typography.bodySmall,
            textDecoration = if (subTugas.isSelesai) {
                TextDecoration.LineThrough
            } else {
                TextDecoration.None
            },
            color = if (subTugas.isSelesai) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onHapus,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Hapus subtugas",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrioritasBadge(prioritas: PrioritasTugas) {
    val (bgColor, textColor) = when (prioritas) {
        PrioritasTugas.TINGGI -> Pair(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )

        PrioritasTugas.SEDANG -> Pair(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )

        PrioritasTugas.RENDAH -> Pair(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
    }

    Surface(
        color = bgColor,
        contentColor = textColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = prioritas.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// ==================== TAB 2: MATA KULIAH ====================

private fun LazyListScope.daftarMataKuliahItems(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    if (uiState.daftarMataKuliah.isEmpty()) {
        item(key = "empty_matkul") {
            EmptyState(
                judul = "Belum ada mata kuliah",
                deskripsi = "Tekan tombol Tambah Matkul untuk mendaftarkan mata kuliah baru."
            )
        }
        return
    }

    items(items = uiState.daftarMataKuliah, key = { "matkul_${it.id}" }) { matkul ->
        val dosen = uiState.dosenById[matkul.dosenId]
        val jumlahTugas = uiState.jumlahTugasByMataKuliahId[matkul.id] ?: 0

        MataKuliahCard(
            mataKuliah = matkul,
            namaDosen = dosen?.nama ?: "Dosen tidak ditemukan",
            jumlahTugas = jumlahTugas,
            onHapus = { onEvent(KuliahEvent.HapusMataKuliah(matkul.id)) },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun MataKuliahCard(
    mataKuliah: MataKuliah,
    namaDosen: String,
    jumlahTugas: Int,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = mataKuliah.kodeMatkul,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${mataKuliah.sks} SKS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$jumlahTugas tugas",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = mataKuliah.namaMatkul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = namaDosen,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus mata kuliah",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ==================== TAB 3: DOSEN ====================

private fun LazyListScope.daftarDosenItems(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    if (uiState.daftarDosen.isEmpty()) {
        item(key = "empty_dosen") {
            EmptyState(
                judul = "Belum ada data dosen",
                deskripsi = "Tekan tombol Tambah Dosen untuk menambahkan dosen pengampu."
            )
        }
        return
    }

    items(items = uiState.daftarDosen, key = { "dosen_${it.id}" }) { dosen ->
        val jumlahMatkul = uiState.jumlahMatkulByDosenId[dosen.id] ?: 0
        DosenCard(
            dosen = dosen,
            jumlahMatkul = jumlahMatkul,
            onHapus = { onEvent(KuliahEvent.HapusDosen(dosen.id)) },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun DosenCard(
    dosen: Dosen,
    jumlahMatkul: Int,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = dosen.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dosen.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dosen.noHp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mengampu $jumlahMatkul mata kuliah",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus dosen",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ==================== DIALOG FORM TAMBAH ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogTambahTugas(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    var dropdownTerbuka by remember { mutableStateOf(false) }
    val matkulTerpilih = uiState.daftarMataKuliah.find { it.id == uiState.inputMataKuliahIdTugas }

    AlertDialog(
        onDismissRequest = { onEvent(KuliahEvent.TutupSemuaDialog) },
        title = { Text(text = "Tambah Tugas Baru", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pilihan Mata Kuliah (Relasi ke Tabel MataKuliah)
                ExposedDropdownMenuBox(
                    expanded = dropdownTerbuka,
                    onExpandedChange = {
                        if (uiState.daftarMataKuliah.isNotEmpty()) {
                            dropdownTerbuka = !dropdownTerbuka
                        }
                    }
                ) {
                    OutlinedTextField(
                        value = if (matkulTerpilih != null) {
                            "${matkulTerpilih.kodeMatkul} - ${matkulTerpilih.namaMatkul}"
                        } else {
                            "Belum ada mata kuliah"
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mata Kuliah") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownTerbuka)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownTerbuka,
                        onDismissRequest = { dropdownTerbuka = false }
                    ) {
                        uiState.daftarMataKuliah.forEach { matkul ->
                            DropdownMenuItem(
                                text = {
                                    Text("${matkul.kodeMatkul} - ${matkul.namaMatkul}")
                                },
                                onClick = {
                                    onEvent(KuliahEvent.PilihMataKuliahTugas(matkul.id))
                                    dropdownTerbuka = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.inputJudulTugas,
                    onValueChange = { onEvent(KuliahEvent.UbahJudulTugas(it)) },
                    label = { Text("Judul Tugas *") },
                    placeholder = { Text("Contoh: Laporan Praktikum 4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputDeskripsiTugas,
                    onValueChange = { onEvent(KuliahEvent.UbahDeskripsiTugas(it)) },
                    label = { Text("Deskripsi (Opsional)") },
                    placeholder = { Text("Catatan singkat mengenai tugas") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputDeadlineTugas,
                    onValueChange = { onEvent(KuliahEvent.UbahDeadlineTugas(it)) },
                    label = { Text("Deadline *") },
                    placeholder = { Text("Contoh: 28 Des 2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Prioritas",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrioritasTugas.entries.forEach { prioritas ->
                        FilterChip(
                            selected = uiState.inputPrioritasTugas == prioritas,
                            onClick = { onEvent(KuliahEvent.PilihPrioritasTugas(prioritas)) },
                            label = { Text(prioritas.label) }
                        )
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onEvent(KuliahEvent.SimpanTugas) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(KuliahEvent.TutupSemuaDialog) }) {
                Text("Batal")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogTambahMataKuliah(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    var dropdownTerbuka by remember { mutableStateOf(false) }
    val dosenTerpilih = uiState.daftarDosen.find { it.id == uiState.inputDosenIdMatkul }

    AlertDialog(
        onDismissRequest = { onEvent(KuliahEvent.TutupSemuaDialog) },
        title = { Text(text = "Tambah Mata Kuliah", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pilihan Dosen Pengampu (Relasi ke Tabel Dosen)
                ExposedDropdownMenuBox(
                    expanded = dropdownTerbuka,
                    onExpandedChange = {
                        if (uiState.daftarDosen.isNotEmpty()) {
                            dropdownTerbuka = !dropdownTerbuka
                        }
                    }
                ) {
                    OutlinedTextField(
                        value = dosenTerpilih?.nama ?: "Belum ada dosen",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dosen Pengampu") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownTerbuka)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownTerbuka,
                        onDismissRequest = { dropdownTerbuka = false }
                    ) {
                        uiState.daftarDosen.forEach { dosen ->
                            DropdownMenuItem(
                                text = { Text(dosen.nama) },
                                onClick = {
                                    onEvent(KuliahEvent.PilihDosenMatkul(dosen.id))
                                    dropdownTerbuka = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.inputKodeMatkul,
                    onValueChange = { onEvent(KuliahEvent.UbahKodeMatkul(it)) },
                    label = { Text("Kode Mata Kuliah *") },
                    placeholder = { Text("Contoh: IF401") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputNamaMatkul,
                    onValueChange = { onEvent(KuliahEvent.UbahNamaMatkul(it)) },
                    label = { Text("Nama Mata Kuliah *") },
                    placeholder = { Text("Contoh: Kecerdasan Buatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputSksMatkul,
                    onValueChange = { onEvent(KuliahEvent.UbahSksMatkul(it)) },
                    label = { Text("Jumlah SKS (1-6) *") },
                    placeholder = { Text("Contoh: 3") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onEvent(KuliahEvent.SimpanMataKuliah) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(KuliahEvent.TutupSemuaDialog) }) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun DialogTambahDosen(
    uiState: KuliahUiState,
    onEvent: (KuliahEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(KuliahEvent.TutupSemuaDialog) },
        title = { Text(text = "Tambah Dosen Baru", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.inputNamaDosen,
                    onValueChange = { onEvent(KuliahEvent.UbahNamaDosen(it)) },
                    label = { Text("Nama Lengkap & Gelar *") },
                    placeholder = { Text("Contoh: Dr. Rina Wijaya, M.Kom.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputEmailDosen,
                    onValueChange = { onEvent(KuliahEvent.UbahEmailDosen(it)) },
                    label = { Text("Email *") },
                    placeholder = { Text("Contoh: rina.wijaya@kampus.ac.id") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.inputNoHpDosen,
                    onValueChange = { onEvent(KuliahEvent.UbahNoHpDosen(it)) },
                    label = { Text("Nomor HP *") },
                    placeholder = { Text("Contoh: 0812-3456-7890") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onEvent(KuliahEvent.SimpanDosen) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(KuliahEvent.TutupSemuaDialog) }) {
                Text("Batal")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun KuliahScreenPreview() {
    val previewViewModel = remember { KuliahViewModel() }
    val state by previewViewModel.uiState.collectAsState()
    Catatan_kuliahTheme {
        KuliahContent(
            uiState = state,
            onEvent = {}
        )
    }
}
