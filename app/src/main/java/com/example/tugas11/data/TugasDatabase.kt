package com.example.tugas11.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Ini "pintu utama" database SQLite-nya.
 * File database yang dibuat di HP namanya `tugas_kuliah.db`, isinya 3 tabel:
 * `mata_kuliah`, `tugas`, dan `catatan`.
 */
@Database(
    // Daftar semua tabel (entity) yang ada di database ini
    entities = [MataKuliah::class, Tugas::class, Catatan::class],
    // Versi database. Naik jadi 2 karena struktur tabel berubah (nambah tabel baru)
    version = 2,
    // Tidak perlu export file schema JSON
    exportSchema = false
)
abstract class TugasDatabase : RoomDatabase() {

    // Fungsi-fungsi di bawah ini buat ngambil DAO (alat buat ngirim query ke tiap tabel)
    abstract fun tugasDao(): TugasDao
    abstract fun mataKuliahDao(): MataKuliahDao
    abstract fun catatanDao(): CatatanDao

    companion object {
        // INSTANCE nyimpen database yang sudah dibuat, biar database cuma dibuat SEKALI (pola Singleton)
        @Volatile
        private var INSTANCE: TugasDatabase? = null

        fun getInstance(context: Context): TugasDatabase {
            // Kalau sudah ada langsung dipakai, kalau belum baru dibuat
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TugasDatabase::class.java,
                    "tugas_kuliah.db"   // nama file database SQLite di HP
                )
                    // Kalau versi database naik dan tidak ada migrasi, database lama dihapus lalu dibuat ulang.
                    // (Cukup buat tugas kuliah; kalau aplikasi beneran sebaiknya pakai migration)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
