package com.example.tugas11.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * TABEL 1: `mata_kuliah`
 *
 * Entity = class Kotlin yang otomatis jadi tabel di SQLite (lewat library Room).
 * Tabel ini jadi "induk" karena tabel `tugas` nyambung ke sini (relasi 1 mata kuliah : banyak tugas).
 */
// @Entity artinya class ini dibuat jadi tabel, nama tabelnya "mata_kuliah"
@Entity(tableName = "mata_kuliah")
data class MataKuliah(
    // Primary key (id unik tiap baris), autoGenerate = id naik sendiri (1, 2, 3, ...)
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Kolom nama mata kuliah, contoh: "Pemrograman Mobile"
    val nama: String,

    // Kolom nama dosen pengampu, contoh: "Pak Budi"
    val dosen: String
)
