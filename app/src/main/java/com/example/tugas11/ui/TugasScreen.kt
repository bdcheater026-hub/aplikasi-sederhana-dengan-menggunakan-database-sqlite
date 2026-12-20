package com.example.tugas11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas11.data.Catatan
import com.example.tugas11.data.TugasLengkap

/**
 * Layar utama. Fungsi ini yang "menyambungkan" ViewModel dengan tampilan:
 * - ambil state dari ViewModel (collectAsStateWithLifecycle -> layar otomatis update kalau state berubah)
 * - kirim semua aksi user ke ViewModel lewat onEvent
 */
@Composable
fun TugasScreen(viewModel: TugasViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TugasContent(state = state, onEvent = viewModel::onEvent)
}

// Isi layar: disusun dari atas ke bawah (Column) dan bisa di-scroll
@Composable
fun TugasContent(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Judul aplikasi
        Text("Daftar Tugas Kuliah", style = MaterialTheme.typography.headlineSmall)

        KartuPengaturan(state = state, onEvent = onEvent) // nama mahasiswa + filter
        KartuMataKuliah(state = state, onEvent = onEvent) // kelola tabel mata_kuliah
        FormTugas(state = state, onEvent = onEvent)       // form tambah/ubah tugas

        // Pesan info/error (merah kalau mengandung kata "wajib", hijau-teal kalau berhasil)
        state.pesan?.let { pesan ->
            val error = pesan.contains("wajib", ignoreCase = true)
            Text(
                text = pesan,
                color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider() // garis pemisah
        // Tampilkan jumlah tugas yang belum selesai (hasil query COUNT)
        Text(
            if (state.sedangMemuat) "Memuat..."
            else "Jumlah Tugas Belum Selesai: ${state.jumlahBelumSelesai}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        // Daftar semua tugas (hasil query JOIN)
        DaftarTugas(state = state, onEvent = onEvent)
    }
}

// Kartu pengaturan: simpan nama mahasiswa & saklar filter (disimpan di DataStore)
@Composable
private fun KartuPengaturan(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Kalau nama belum pernah disimpan, tampilkan teks "belum diatur"
            val nama = state.namaMahasiswaTersimpan.ifBlank { "belum diatur" }
            Text("Nama Mahasiswa: $nama", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = state.namaMahasiswaInput,
                onValueChange = { onEvent(TugasEvent.NamaMahasiswaBerubah(it)) },
                label = { Text("Nama Mahasiswa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onEvent(TugasEvent.SimpanNamaMahasiswa) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Nama Mahasiswa")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter: Hanya Belum Selesai", modifier = Modifier.weight(1f))
                // Saklar ON -> cuma tampil tugas yang belum selesai (query WHERE selesai = 0)
                Switch(
                    checked = state.hanyaBelumSelesai,
                    onCheckedChange = { onEvent(TugasEvent.HanyaBelumSelesaiBerubah(it)) }
                )
            }
        }
    }
}

/**
 * Kartu untuk mengelola tabel `mata_kuliah`:
 * isi nama + dosen lalu tekan tombol tambah (INSERT), atau tekan Hapus (DELETE).
 */
@Composable
private fun KartuMataKuliah(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Mata Kuliah", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.namaMkInput,
                onValueChange = { onEvent(TugasEvent.NamaMkBerubah(it)) },
                label = { Text("Nama Mata Kuliah") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = state.dosenMkInput,
                onValueChange = { onEvent(TugasEvent.DosenMkBerubah(it)) },
                label = { Text("Dosen Pengampu") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onEvent(TugasEvent.SimpanMataKuliah) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambah Mata Kuliah")
            }
            // Kalau belum ada mata kuliah, kasih petunjuk ke user
            if (state.daftarMataKuliah.isEmpty()) {
                Text("Belum ada mata kuliah. Tambahkan dulu sebelum membuat tugas.")
            }
            // Tampilkan tiap mata kuliah sebagai satu baris (looping dengan forEach)
            state.daftarMataKuliah.forEach { mk ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mk.nama, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Dosen: ${mk.dosen}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { onEvent(TugasEvent.HapusMataKuliah(mk.id)) }) {
                        Text("Hapus")
                    }
                }
            }
        }
    }
}

// Form untuk menambah tugas baru, atau mengubah tugas (kalau tombol Ubah ditekan)
@Composable
private fun FormTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    // Menyimpan apakah dropdown mata kuliah sedang terbuka atau tertutup
    var menuTerbuka by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Judul form berubah sesuai mode: tambah atau ubah
        Text(
            if (state.sedangMengedit) "Ubah Tugas Kuliah" else "Tambah Tugas Baru",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = state.namaTugasInput,
            onValueChange = { onEvent(TugasEvent.NamaTugasBerubah(it)) },
            label = { Text("Nama Tugas") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        // Dropdown pilih mata kuliah (nilai yang dipilih disimpan sebagai foreign key mata_kuliah_id)
        Box {
            OutlinedButton(
                onClick = { menuTerbuka = true },
                // Tombol dimatikan kalau belum ada mata kuliah sama sekali
                enabled = state.daftarMataKuliah.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    state.mataKuliahDipilih?.let { "Mata Kuliah: ${it.nama}" }
                        ?: "Pilih Mata Kuliah"
                )
            }
            DropdownMenu(expanded = menuTerbuka, onDismissRequest = { menuTerbuka = false }) {
                state.daftarMataKuliah.forEach { mk ->
                    DropdownMenuItem(
                        text = { Text("${mk.nama} - ${mk.dosen}") },
                        onClick = {
                            onEvent(TugasEvent.MataKuliahDipilih(mk.id))
                            menuTerbuka = false
                        }
                    )
                }
            }
        }
        // Tombol Simpan (mode tambah) / Perbarui (mode ubah), dan tombol Batal saat mode ubah
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onEvent(TugasEvent.Simpan) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.sedangMengedit) "Perbarui" else "Simpan")
            }
            if (state.sedangMengedit) {
                TextButton(onClick = { onEvent(TugasEvent.BatalUbah) }) {
                    Text("Batal")
                }
            }
        }
    }
}

// Menampilkan daftar tugas: loading -> kosong -> atau list kartu tugas
@Composable
private fun DaftarTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftar.isEmpty() -> Text("Tidak ada tugas.")
        else -> state.daftar.forEach { item ->
            KartuTugas(
                item = item,
                catatan = state.catatanPerTugas[item.tugas.id].orEmpty(),
                onEvent = onEvent
            )
        }
    }
}

/**
 * Satu kartu tugas. Isinya: checkbox selesai, nama tugas, mata kuliah + dosen (hasil JOIN),
 * tombol Ubah/Hapus, serta daftar catatan milik tugas ini (tabel catatan) dan form tambah catatan.
 */
@Composable
private fun KartuTugas(
    item: TugasLengkap,
    catatan: List<Catatan>,
    onEvent: (TugasEvent) -> Unit
) {
    val tugas = item.tugas
    // Isi kolom "catatan baru" (tiap kartu punya input sendiri)
    var catatanBaru by remember(tugas.id) { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = tugas.selesai,
                    onCheckedChange = { onEvent(TugasEvent.ToggleSelesai(tugas)) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tugas.nama,
                        fontWeight = FontWeight.SemiBold,
                        // Kalau sudah selesai, tulisan dicoret
                    textDecoration = if (tugas.selesai) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = "Mata Kuliah: ${item.namaMataKuliah} (${item.dosen})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = tugas.dibuatPada,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    TextButton(onClick = { onEvent(TugasEvent.MulaiUbah(tugas)) }) {
                        Text("Ubah")
                    }
                    TextButton(onClick = { onEvent(TugasEvent.Hapus(tugas.id)) }) {
                        Text("Hapus")
                    }
                }
            }

            HorizontalDivider()
            // Bagian catatan (data dari tabel `catatan`)
            Text("Catatan (${catatan.size})", fontWeight = FontWeight.Medium)
            catatan.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.isi)
                        Text(
                            c.dibuatPada,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { onEvent(TugasEvent.HapusCatatan(c.id)) }) {
                        Text("x")
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = catatanBaru,
                    onValueChange = { catatanBaru = it },
                    label = { Text("Catatan baru") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                // Tombol tambah catatan: kirim ke ViewModel lalu kosongkan kolom input
                Button(onClick = {
                    onEvent(TugasEvent.TambahCatatan(tugas.id, catatanBaru))
                    catatanBaru = ""
                }) {
                    Text("Tambah")
                }
            }
        }
    }
}
