package com.example.tugas11.ui

import com.example.tugas11.data.Catatan
import com.example.tugas11.data.MataKuliah
import com.example.tugas11.data.Tugas
import com.example.tugas11.data.TugasLengkap

/**
 * UiState = "kumpulan data yang sedang tampil di layar".
 * Kalau ada isi yang berubah, layar otomatis digambar ulang (Compose).
 */
data class TugasUiState(
    // Daftar tugas yang ditampilkan (sudah digabung dengan nama mata kuliah)
    val daftar: List<TugasLengkap> = emptyList(),

    // Daftar mata kuliah (buat dropdown & daftar mata kuliah)
    val daftarMataKuliah: List<MataKuliah> = emptyList(),

    // Catatan dikelompokkan per tugas: key = id tugas, value = daftar catatannya
    val catatanPerTugas: Map<Long, List<Catatan>> = emptyMap(),

    // Jumlah tugas yang belum selesai
    val jumlahBelumSelesai: Int = 0,

    // Isi kolom input "Nama Tugas"
    val namaTugasInput: String = "",

    // id mata kuliah yang sedang dipilih di dropdown
    val mataKuliahDipilihId: Long? = null,

    // Isi kolom input form tambah mata kuliah
    val namaMkInput: String = "",
    val dosenMkInput: String = "",

    // true = data masih loading
    val sedangMemuat: Boolean = true,

    // Pesan info/error yang muncul di layar (null = tidak ada pesan)
    val pesan: String? = null,

    // Tugas yang sedang diedit (null = lagi mode tambah, bukan edit)
    val tugasYangDiedit: Tugas? = null,

    // Nama mahasiswa: yang lagi diketik vs yang sudah tersimpan
    val namaMahasiswaInput: String = "",
    val namaMahasiswaTersimpan: String = "",

    // Status saklar filter "Hanya Belum Selesai"
    val hanyaBelumSelesai: Boolean = false
) {
    // true kalau sedang mode edit
    val sedangMengedit: Boolean get() = tugasYangDiedit != null

    // Mata kuliah yang sedang dipilih (dicari dari daftar berdasarkan id)
    val mataKuliahDipilih: MataKuliah?
        get() = daftarMataKuliah.firstOrNull { it.id == mataKuliahDipilihId }
}
