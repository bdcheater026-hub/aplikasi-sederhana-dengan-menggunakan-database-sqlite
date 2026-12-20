package com.example.tugas11.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TABEL 2: `tugas`
 *
 * Menyimpan daftar tugas kuliah.
 * Kolom [mataKuliahId] adalah FOREIGN KEY (kunci tamu) yang nyambung ke tabel `mata_kuliah`.
 * onDelete = CASCADE artinya: kalau mata kuliahnya dihapus, semua tugas di mata kuliah itu ikut kehapus.
 */
@Entity(
    tableName = "tugas",
    // Bagian ini yang bikin relasi antar tabel (foreign key)
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,          // tabel induknya = mata_kuliah
            parentColumns = ["id"],              // kolom di tabel induk
            childColumns = ["mata_kuliah_id"],   // kolom di tabel ini yang nyambung
            onDelete = ForeignKey.CASCADE        // hapus induk -> anak ikut kehapus
        )
    ],
    // Index biar pencarian berdasarkan mata_kuliah_id lebih cepat
    indices = [Index("mata_kuliah_id")]
)
data class Tugas(
    // id unik, naik otomatis
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Nama tugas, contoh: "Bikin aplikasi SQLite"
    val nama: String,

    // Menyimpan id dari tabel mata_kuliah (foreign key)
    // @ColumnInfo dipakai buat ngatur nama kolom di database jadi "mata_kuliah_id"
    @ColumnInfo(name = "mata_kuliah_id")
    val mataKuliahId: Long,

    // Status tugas: false = belum selesai, true = sudah selesai
    val selesai: Boolean = false,

    // Waktu tugas dibuat (disimpan berupa teks), default = waktu sekarang
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: String = formatWaktuSekarang()
)

/**
 * Class bantu (BUKAN tabel) buat nampung hasil query JOIN antara tabel `tugas` dan `mata_kuliah`.
 * Jadi satu baris hasil query isinya data tugas + nama mata kuliah + nama dosen.
 */
data class TugasLengkap(
    // @Embedded = semua kolom dari tabel tugas "ditempel" ke class ini
    @Embedded val tugas: Tugas,

    // Kolom hasil JOIN dari tabel mata_kuliah (nama kolomnya harus sama dengan alias di query SQL)
    @ColumnInfo(name = "nama_mata_kuliah") val namaMataKuliah: String,
    @ColumnInfo(name = "dosen") val dosen: String
)

// Fungsi buat ngambil tanggal & jam sekarang dengan format "20 Des 2026, 18:00"
fun formatWaktuSekarang(): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date())
}
