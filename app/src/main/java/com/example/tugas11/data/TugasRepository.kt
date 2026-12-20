package com.example.tugas11.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Repository = perantara antara ViewModel dan sumber data.
 * Jadi ViewModel tidak perlu tahu data diambil dari mana (SQLite atau DataStore),
 * tinggal minta ke Repository.
 */
class TugasRepository(
    private val tugasDao: TugasDao,            // akses tabel tugas
    private val mataKuliahDao: MataKuliahDao,  // akses tabel mata_kuliah
    private val catatanDao: CatatanDao,        // akses tabel catatan
    private val pengaturan: PengaturanDataStore // akses pengaturan (nama & filter)
) {
    // Data yang "live" (Flow) -> otomatis update kalau isi database berubah
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val hanyaBelumSelesai: Flow<Boolean> = pengaturan.hanyaBelumSelesai
    val jumlahBelumSelesai: Flow<Int> = tugasDao.amatiJumlahBelumSelesai()
    val mataKuliah: Flow<List<MataKuliah>> = mataKuliahDao.amatiSemua()
    val catatan: Flow<List<Catatan>> = catatanDao.amatiSemua()

    // Daftar tugas: pilih query sesuai saklar filter.
    // Switch ON  -> hanya tugas yang belum selesai
    // Switch OFF -> semua tugas
    // flatMapLatest = tiap saklar berubah, langsung pindah ke query yang sesuai
    @OptIn(ExperimentalCoroutinesApi::class)
    val tugas: Flow<List<TugasLengkap>> = pengaturan.hanyaBelumSelesai.flatMapLatest { hanyaBelum ->
        if (hanyaBelum) tugasDao.amatiBelumSelesai() else tugasDao.amatiSemua()
    }

    // ---------- Operasi untuk tabel tugas ----------

    // Tambah tugas baru
    suspend fun tambah(nama: String, mataKuliahId: Long) {
        tugasDao.sisipkan(Tugas(nama = nama, mataKuliahId = mataKuliahId))
    }

    // Ubah tugas (dipakai saat tombol "Ubah")
    suspend fun ubah(tugas: Tugas) = tugasDao.perbarui(tugas)

    // Balik status selesai: belum -> selesai, selesai -> belum (dipakai checkbox)
    suspend fun toggleSelesai(tugas: Tugas) {
        tugasDao.perbarui(tugas.copy(selesai = !tugas.selesai))
    }

    // Hapus tugas
    suspend fun hapus(id: Long) = tugasDao.hapusById(id)

    // ---------- Operasi untuk tabel mata_kuliah ----------

    suspend fun tambahMataKuliah(nama: String, dosen: String) {
        mataKuliahDao.sisipkan(MataKuliah(nama = nama, dosen = dosen))
    }

    suspend fun hapusMataKuliah(id: Long) = mataKuliahDao.hapusById(id)

    // ---------- Operasi untuk tabel catatan ----------

    suspend fun tambahCatatan(tugasId: Long, isi: String) {
        catatanDao.sisipkan(Catatan(tugasId = tugasId, isi = isi))
    }

    suspend fun hapusCatatan(id: Long) = catatanDao.hapusById(id)

    // ---------- Pengaturan (disimpan di DataStore, bukan SQLite) ----------

    suspend fun simpanNama(nama: String) = pengaturan.simpanNama(nama)

    suspend fun simpanHanyaBelumSelesai(hanyaBelum: Boolean) =
        pengaturan.simpanHanyaBelumSelesai(hanyaBelum)
}
