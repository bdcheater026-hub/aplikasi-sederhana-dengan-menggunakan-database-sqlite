package com.example.tugas11.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas11.data.PengaturanDataStore
import com.example.tugas11.data.Tugas
import com.example.tugas11.data.TugasDatabase
import com.example.tugas11.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel = "otak" dari layar.
 * Tugasnya: terima aksi dari layar (event), proses ke database lewat Repository,
 * lalu update state supaya layar ikut berubah.
 * Keuntungannya: data tidak hilang walaupun HP diputar (rotate).
 */
class TugasViewModel(application: Application) : AndroidViewModel(application) {

    // Buat objek database, lalu bungkus dalam Repository
    private val db = TugasDatabase.getInstance(application)
    private val repository = TugasRepository(
        tugasDao = db.tugasDao(),
        mataKuliahDao = db.mataKuliahDao(),
        catatanDao = db.catatanDao(),
        pengaturan = PengaturanDataStore(application)
    )

    // _uiState = state yang bisa diubah (private), uiState = versi baca-saja yang dilihat layar
    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    // Penanda: kolom nama mahasiswa baru diisi dari data tersimpan satu kali saja di awal
    private var namaInputDisiapkan = false

    // Blok init jalan otomatis saat ViewModel dibuat.
    // Di sini kita "pantau" (collect) data dari database. Tiap data berubah, state ikut diperbarui.
    init {
        // Pantau daftar tugas
        viewModelScope.launch {
            repository.tugas.collect { daftar ->
                _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
            }
        }
        // Pantau jumlah tugas yang belum selesai
        viewModelScope.launch {
            repository.jumlahBelumSelesai.collect { jumlah ->
                _uiState.update { it.copy(jumlahBelumSelesai = jumlah) }
            }
        }
        // Pantau daftar mata kuliah
        viewModelScope.launch {
            repository.mataKuliah.collect { daftarMk ->
                _uiState.update { state ->
                    // Kalau mata kuliah yang dipilih sudah tidak ada (dihapus), pilih yang pertama
                    val dipilih = state.mataKuliahDipilihId
                        ?.takeIf { id -> daftarMk.any { it.id == id } }
                        ?: daftarMk.firstOrNull()?.id
                    state.copy(daftarMataKuliah = daftarMk, mataKuliahDipilihId = dipilih)
                }
            }
        }
        // Pantau catatan, lalu kelompokkan berdasarkan id tugasnya
        viewModelScope.launch {
            repository.catatan.collect { semua ->
                _uiState.update { it.copy(catatanPerTugas = semua.groupBy { c -> c.tugasId }) }
            }
        }
        // Pantau nama mahasiswa yang tersimpan
        viewModelScope.launch {
            repository.namaPengguna.collect { nama ->
                _uiState.update { state ->
                    val namaInput = if (namaInputDisiapkan) state.namaMahasiswaInput else nama
                    namaInputDisiapkan = true
                    state.copy(namaMahasiswaTersimpan = nama, namaMahasiswaInput = namaInput)
                }
            }
        }
        // Pantau status saklar filter
        viewModelScope.launch {
            repository.hanyaBelumSelesai.collect { hanyaBelum ->
                _uiState.update { it.copy(hanyaBelumSelesai = hanyaBelum) }
            }
        }
    }

    // Pintu masuk semua aksi dari layar. `when` memilih fungsi sesuai jenis event-nya.
    fun onEvent(event: TugasEvent) {
        when (event) {
            // --- Tugas ---
            is TugasEvent.NamaTugasBerubah ->
                _uiState.update { it.copy(namaTugasInput = event.nilai, pesan = null) }
            is TugasEvent.MataKuliahDipilih ->
                _uiState.update { it.copy(mataKuliahDipilihId = event.id, pesan = null) }
            TugasEvent.Simpan -> simpan()
            is TugasEvent.ToggleSelesai -> toggleSelesai(event.tugas)
            is TugasEvent.Hapus -> hapus(event.id)
            // Mode edit: isi form dengan data tugas yang mau diubah
            is TugasEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    tugasYangDiedit = event.tugas,
                    namaTugasInput = event.tugas.nama,
                    mataKuliahDipilihId = event.tugas.mataKuliahId,
                    pesan = null
                )
            }
            TugasEvent.BatalUbah -> bersihkanForm()

            // --- Mata kuliah ---
            is TugasEvent.NamaMkBerubah ->
                _uiState.update { it.copy(namaMkInput = event.nilai, pesan = null) }
            is TugasEvent.DosenMkBerubah ->
                _uiState.update { it.copy(dosenMkInput = event.nilai, pesan = null) }
            TugasEvent.SimpanMataKuliah -> simpanMataKuliah()
            is TugasEvent.HapusMataKuliah -> hapusMataKuliah(event.id)

            // --- Catatan ---
            is TugasEvent.TambahCatatan -> tambahCatatan(event.tugasId, event.isi)
            is TugasEvent.HapusCatatan -> viewModelScope.launch { repository.hapusCatatan(event.id) }

            // --- Pengaturan ---
            is TugasEvent.NamaMahasiswaBerubah ->
                _uiState.update { it.copy(namaMahasiswaInput = event.nilai) }
            TugasEvent.SimpanNamaMahasiswa -> simpanNama()
            is TugasEvent.HanyaBelumSelesaiBerubah -> ubahFilter(event.nilai)
        }
    }

    // Simpan tugas: kalau lagi mode edit -> UPDATE, kalau tidak -> INSERT (tambah baru)
    private fun simpan() {
        val sekarang = _uiState.value
        val mataKuliahId = sekarang.mataKuliahDipilihId

        // Validasi: nama tugas tidak boleh kosong & harus sudah pilih mata kuliah
        if (sekarang.namaTugasInput.isBlank() || mataKuliahId == null) {
            _uiState.update {
                it.copy(pesan = "Nama tugas wajib diisi dan Mata Kuliah wajib dipilih!")
            }
            return
        }
        val nama = sekarang.namaTugasInput.trim()
        val yangDiedit = sekarang.tugasYangDiedit

        // launch = jalankan di background (tidak boleh akses database di thread utama)
        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambah(nama, mataKuliahId)   // INSERT
                _uiState.update { it.copy(namaTugasInput = "", pesan = "Tugas berhasil ditambahkan") }
            } else {
                repository.ubah(yangDiedit.copy(nama = nama, mataKuliahId = mataKuliahId)) // UPDATE
                _uiState.update {
                    it.copy(namaTugasInput = "", tugasYangDiedit = null, pesan = "Tugas berhasil diperbarui")
                }
            }
        }
    }

    // Balik status selesai/belum selesai
    private fun toggleSelesai(tugas: Tugas) {
        viewModelScope.launch { repository.toggleSelesai(tugas) }
    }

    // Hapus tugas (DELETE)
    private fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapus(id)
            _uiState.update { state ->
                // Kalau tugas yang dihapus lagi diedit, form edit ikut dibersihkan
                if (state.tugasYangDiedit?.id == id) {
                    state.copy(tugasYangDiedit = null, namaTugasInput = "", pesan = "Tugas dihapus")
                } else {
                    state.copy(pesan = "Tugas dihapus")
                }
            }
        }
    }

    // Tambah mata kuliah baru (INSERT ke tabel mata_kuliah)
    private fun simpanMataKuliah() {
        val state = _uiState.value
        // Validasi: nama mata kuliah & dosen wajib diisi
        if (state.namaMkInput.isBlank() || state.dosenMkInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama mata kuliah dan dosen wajib diisi!") }
            return
        }
        viewModelScope.launch {
            repository.tambahMataKuliah(state.namaMkInput.trim(), state.dosenMkInput.trim())
            _uiState.update {
                it.copy(namaMkInput = "", dosenMkInput = "", pesan = "Mata kuliah berhasil ditambahkan")
            }
        }
    }

    // Hapus mata kuliah (DELETE). Tugas milik mata kuliah ini ikut terhapus karena ON DELETE CASCADE
    private fun hapusMataKuliah(id: Long) {
        viewModelScope.launch {
            repository.hapusMataKuliah(id)
            _uiState.update { state ->
                if (state.tugasYangDiedit?.mataKuliahId == id) {
                    state.copy(
                        tugasYangDiedit = null,
                        namaTugasInput = "",
                        pesan = "Mata kuliah beserta tugasnya dihapus"
                    )
                } else {
                    state.copy(pesan = "Mata kuliah beserta tugasnya dihapus")
                }
            }
        }
    }

    // Tambah catatan ke sebuah tugas (kalau isinya kosong, abaikan)
    private fun tambahCatatan(tugasId: Long, isi: String) {
        if (isi.isBlank()) return
        viewModelScope.launch { repository.tambahCatatan(tugasId, isi.trim()) }
    }

    // Simpan nama mahasiswa ke DataStore
    private fun simpanNama() {
        viewModelScope.launch { repository.simpanNama(_uiState.value.namaMahasiswaInput) }
    }

    // Simpan status saklar filter ke DataStore
    private fun ubahFilter(hanyaBelum: Boolean) {
        viewModelScope.launch { repository.simpanHanyaBelumSelesai(hanyaBelum) }
    }

    // Kosongkan form tugas & keluar dari mode edit
    private fun bersihkanForm() {
        _uiState.update { it.copy(namaTugasInput = "", tugasYangDiedit = null, pesan = null) }
    }
}
