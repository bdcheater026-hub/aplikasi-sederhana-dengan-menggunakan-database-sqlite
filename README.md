# 📚 Aplikasi Daftar Tugas Kuliah (Android + SQLite)

Halo! 👋 Ini project tugas kuliah (Android): bikin aplikasi sederhana pakai **database SQLite** dengan **minimal 2 tabel**. Di aplikasiku ini aku bikin **3 tabel** biar lebih mantap 😎

Aplikasinya buat nyatet tugas-tugas kuliah, lengkap sama mata kuliah, dosennya, dan catatan kecil di tiap tugas.

---

## ✨ Fitur Aplikasi

- ➕ **Tambah, lihat, hapus** mata kuliah (+ nama dosennya)
- ➕ **Tambah, lihat, ubah, hapus** tugas, mata kuliahnya dipilih lewat dropdown
- ✅ **Centang tugas** kalau sudah selesai (tulisannya jadi dicoret)
- 📝 **Catatan** di setiap tugas (tambah & hapus)
- 🔎 **Filter** "Hanya Belum Selesai" (saklar ON/OFF)
- 🔢 Hitung **jumlah tugas yang belum selesai**
- 👤 Simpan **nama mahasiswa** (disimpan pakai DataStore)

---

## 🗄️ Struktur Database (3 Tabel)

Database-nya SQLite, dipakai lewat library **Room**. Nama file database: `tugas_kuliah.db`

| Tabel | Kolom | Keterangan |
|---|---|---|
| `mata_kuliah` | `id` (PK), `nama`, `dosen` | Tabel induk |
| `tugas` | `id` (PK), `nama`, `mata_kuliah_id` (FK), `selesai`, `dibuat_pada` | Nyambung ke `mata_kuliah` |
| `catatan` | `id` (PK), `tugas_id` (FK), `isi`, `dibuat_pada` | Nyambung ke `tugas` |

> **PK** = Primary Key (id unik), **FK** = Foreign Key (kunci tamu buat nyambung ke tabel lain)

### Relasi antar tabel

```
mata_kuliah (1) ───< (banyak) tugas (1) ───< (banyak) catatan
```

- 1 mata kuliah punya **banyak tugas**
- 1 tugas punya **banyak catatan**
- Pakai `ON DELETE CASCADE`: kalau mata kuliah dihapus, tugas-tugasnya ikut kehapus. Kalau tugas dihapus, catatannya juga ikut kehapus. Jadi nggak ada data "yatim".

### Contoh query JOIN yang dipakai

Biar nama mata kuliah & dosen bisa muncul di kartu tugas, aku gabung tabel `tugas` dan `mata_kuliah`:

```sql
SELECT t.*, m.nama AS nama_mata_kuliah, m.dosen AS dosen
FROM tugas t INNER JOIN mata_kuliah m ON m.id = t.mata_kuliah_id
ORDER BY t.id DESC
```

---

## 🛠️ Teknologi yang Dipakai

| Teknologi | Buat apa |
|---|---|
| **Kotlin** | Bahasa pemrogramannya |
| **Jetpack Compose** | Bikin tampilan (UI) |
| **Room (SQLite)** | Database utama (3 tabel) |
| **DataStore** | Simpan pengaturan kecil (nama & filter) |
| **ViewModel + StateFlow** | Ngatur data biar layar otomatis update |
| **Coroutines / Flow** | Proses database di background |

---

## 📁 Struktur Folder

```
app/src/main/java/com/example/tugas11/
├── MainActivity.kt              -> halaman pertama aplikasi
├── data/
│   ├── MataKuliah.kt            -> Tabel 1: mata_kuliah
│   ├── Tugas.kt                 -> Tabel 2: tugas (+ class hasil JOIN)
│   ├── Catatan.kt               -> Tabel 3: catatan
│   ├── TugasDao.kt              -> Query SQL untuk ketiga tabel (3 DAO)
│   ├── TugasDatabase.kt         -> Pintu utama database SQLite
│   ├── TugasRepository.kt       -> Perantara ViewModel <-> database
│   └── PengaturanDataStore.kt   -> Simpan nama & filter
└── ui/
    ├── TugasScreen.kt           -> Tampilan layar (Compose)
    ├── TugasViewModel.kt        -> Otak layar (proses aksi user)
    ├── TugasUiState.kt          -> Data yang tampil di layar
    ├── TugasEvent.kt            -> Daftar aksi user (klik, ketik, dll)
    └── theme/                   -> Warna & tema
```

Semua file kodenya sudah aku kasih **komentar** biar gampang dipahami dan dijelasin pas presentasi 🙌

---

## 🔄 Alur Kerja Aplikasi (Singkatnya)

```
User klik tombol
      ↓
TugasScreen  (kirim Event)
      ↓
TugasViewModel  (proses aksi)
      ↓
TugasRepository
      ↓
DAO  →  SQLite (tugas_kuliah.db)
      ↓
Data berubah → Flow otomatis kirim data baru → layar ke-update ✅
```

Contoh: waktu klik **Simpan** tugas → `TugasEvent.Simpan` → `ViewModel.simpan()` → `repository.tambah()` → `dao.sisipkan()` (INSERT) → daftar tugas langsung muncul tanpa refresh manual.

---

## 🚀 Cara Menjalankan

1. **Clone** repo ini
   ```bash
   git clone https://github.com/bdcheater026-hub/aplikasi-sederhana-dengan-menggunakan-database-sqlite.git
   ```
2. Buka foldernya di **Android Studio**
3. Tunggu **Gradle Sync** selesai (pastikan internet nyala, soalnya download dependensi)
4. Sambungkan HP Android (aktifkan *USB debugging*) atau nyalakan **Emulator**
5. Klik tombol ▶️ **Run 'app'**

> ⚠️ **Penting:** Tambahkan **Mata Kuliah** dulu sebelum bikin tugas, karena tiap tugas harus nyambung ke satu mata kuliah.

**Minimal SDK:** Android 8.0 (API 26)

---

## 🧪 Cara Coba Fitur

1. Isi **nama mata kuliah** dan **dosen** → klik **Tambah Mata Kuliah**
2. Isi **nama tugas**, pilih mata kuliah di dropdown → klik **Simpan**
3. Centang kotak di kartu tugas kalau sudah selesai
4. Tulis catatan di bawah kartu tugas → klik **Tambah**
5. Geser saklar **Filter** buat nampilin yang belum selesai aja
6. Coba hapus mata kuliah → lihat tugas & catatannya ikut hilang (CASCADE)

---

## ✅ Kesesuaian dengan Ketentuan Tugas

| Ketentuan | Status |
|---|---|
| Aplikasi sederhana | ✅ Daftar tugas kuliah |
| Pakai database SQLite | ✅ Room (SQLite) |
| Minimal 2 tabel | ✅ Ada **3 tabel** (`mata_kuliah`, `tugas`, `catatan`) |
| Ada relasi antar tabel | ✅ Foreign key + JOIN |
| Operasi CRUD | ✅ Create, Read, Update, Delete |
| Dikumpulkan lewat link GitHub | ✅ Repo ini |

---

## 👨‍💻 Pembuat

**Rafli Achmad Nalisga**
Dibuat buat memenuhi tugas kuliah membuat aplikasi sederhana dengan database SQLite. Kalau ada yang salah atau mau kasih saran, boleh banget 🙏

Terima kasih sudah mampir! ⭐
