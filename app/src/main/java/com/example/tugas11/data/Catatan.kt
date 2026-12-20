package com.example.tugas11.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * TABEL 3: `catatan`
 *
 * Catatan kecil yang nempel di sebuah tugas (misal: "kumpul hari Senin", "tanya dosen dulu").
 * Satu tugas bisa punya banyak catatan (relasi 1 : banyak).
 * Kolom [tugasId] adalah FOREIGN KEY ke tabel `tugas`.
 */
@Entity(
    tableName = "catatan",
    foreignKeys = [
        ForeignKey(
            entity = Tugas::class,            // tabel induknya = tugas
            parentColumns = ["id"],
            childColumns = ["tugas_id"],
            onDelete = ForeignKey.CASCADE     // tugas dihapus -> catatannya ikut kehapus
        )
    ],
    indices = [Index("tugas_id")]
)
data class Catatan(
    // id unik, naik otomatis
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // id tugas pemilik catatan ini (foreign key)
    @ColumnInfo(name = "tugas_id")
    val tugasId: Long,

    // Isi catatannya
    val isi: String,

    // Waktu catatan dibuat
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: String = formatWaktuSekarang()
)
