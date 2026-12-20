package com.example.tugas11.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object.
 * Isinya daftar perintah SQL (query) untuk ngambil / nambah / ubah / hapus data.
 * File ini ada 3 DAO, masing-masing buat 1 tabel.
 *
 * Catatan: tipe `Flow` artinya datanya "live" - kalau isi tabel berubah,
 * tampilan di layar otomatis ikut ke-update tanpa perlu refresh manual.
 */

// ===================== DAO TABEL `tugas` =====================
@Dao
interface TugasDao {

    // Ambil SEMUA tugas, digabung (JOIN) dengan tabel mata_kuliah
    // supaya sekalian dapat nama mata kuliah & dosennya. Urut dari yang terbaru (id paling besar).
    @Query(
        """
        SELECT t.*, m.nama AS nama_mata_kuliah, m.dosen AS dosen
        FROM tugas t INNER JOIN mata_kuliah m ON m.id = t.mata_kuliah_id
        ORDER BY t.id DESC
        """
    )
    fun amatiSemua(): Flow<List<TugasLengkap>>

    // Sama seperti di atas, tapi cuma yang BELUM selesai (selesai = 0). Dipakai saat filter aktif.
    @Query(
        """
        SELECT t.*, m.nama AS nama_mata_kuliah, m.dosen AS dosen
        FROM tugas t INNER JOIN mata_kuliah m ON m.id = t.mata_kuliah_id
        WHERE t.selesai = 0
        ORDER BY t.id DESC
        """
    )
    fun amatiBelumSelesai(): Flow<List<TugasLengkap>>

    // Hitung ada berapa tugas yang belum selesai (COUNT)
    @Query("SELECT COUNT(*) FROM tugas WHERE selesai = 0")
    fun amatiJumlahBelumSelesai(): Flow<Int>

    // CREATE -> INSERT: tambah tugas baru, hasilnya id baris yang baru dibuat
    @Insert
    suspend fun sisipkan(tugas: Tugas): Long

    // UPDATE: ubah data tugas (dicari berdasarkan primary key-nya)
    @Update
    suspend fun perbarui(tugas: Tugas)

    // DELETE: hapus tugas berdasarkan id
    @Query("DELETE FROM tugas WHERE id = :id")
    suspend fun hapusById(id: Long)
}

// ===================== DAO TABEL `mata_kuliah` =====================
@Dao
interface MataKuliahDao {

    // Ambil semua mata kuliah, diurutkan berdasarkan abjad nama
    @Query("SELECT * FROM mata_kuliah ORDER BY nama ASC")
    fun amatiSemua(): Flow<List<MataKuliah>>

    // INSERT: tambah mata kuliah baru
    @Insert
    suspend fun sisipkan(mataKuliah: MataKuliah): Long

    // DELETE: hapus mata kuliah (tugas & catatan di dalamnya ikut kehapus karena CASCADE)
    @Query("DELETE FROM mata_kuliah WHERE id = :id")
    suspend fun hapusById(id: Long)
}

// ===================== DAO TABEL `catatan` =====================
@Dao
interface CatatanDao {

    // Ambil semua catatan, yang terbaru di atas
    @Query("SELECT * FROM catatan ORDER BY id DESC")
    fun amatiSemua(): Flow<List<Catatan>>

    // INSERT: tambah catatan baru
    @Insert
    suspend fun sisipkan(catatan: Catatan): Long

    // DELETE: hapus 1 catatan
    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun hapusById(id: Long)
}
