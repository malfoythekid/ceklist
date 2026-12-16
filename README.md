# CEKLIST

Aplikasi Android untuk mencatat tugas beserta tenggat dan urgensinya, memantau status penyelesaiannya (belum selesai, selesai, terlewat), dan melihat rekap produktivitas bulanan.

Dibangun dengan **Jetpack Compose, ViewModel + StateFlow, Coroutine, dan Retrofit** (client) yang terhubung ke **REST API Node.js + Express** dan **database MySQL**.

Project Akhir Pemrograman Aplikasi Mobile – Kelompok 4.

## Use Case

| Use Case | Package | Penanggung Jawab |
|---|---|---|
| UC-1 Mencatat dan menjadwalkan tugas (termasuk Beranda, edit, hapus) | `fitur_catat_tugas`, `Screen/` | Nanda Varesa Ramadhani |
| UC-2 Memantau status penyelesaian tugas | `fitur_pantau_status` | Zaskia Nasywa Ramdhani Abqoriyah |
| UC-3 Merekap produktivitas bulanan | `fitur_rekap_produktivitas` | Ardian Akbar Rahmadi |

## Struktur Repositori

```
ceklist/
├── database/
│   ├── ceklist.sql.txt       # skrip pembuatan database dan tabel
│   └── seed-demo.sql         # data demo (opsional)
├── backend/                  # REST API (Express)
│   ├── config/db.js          # koneksi MySQL
│   ├── controllers/          # logika endpoint
│   ├── routes/               # daftar URL API
│   ├── server.js
│   └── .env.example
└── android/                  # project Android Studio
    └── app/src/main/java/id/ac/ub/ceklist/
        ├── data/                       # model, interface API, Retrofit (dipakai bersama)
        ├── Screen/                     # Beranda (UC-1)
        ├── fitur_catat_tugas/          # UC-1
        ├── fitur_pantau_status/        # UC-2
        ├── fitur_rekap_produktivitas/  # UC-3
        ├── ui/komponen/                # komponen bersama (bar navigasi, gaya kaca, bayangan)
        ├── ui/theme/                   # warna dan tipografi (font Nunito)
        └── MainActivity.kt             # navigasi antarhalaman
```

Setiap folder fitur berisi `viewmodel/` (state dan akses data) dan `screen/` (tampilan Compose).

## Cara Menjalankan

**Prasyarat:** MySQL 8, Node.js 18+, Android Studio, dan emulator Android.

### 1. Database

1. Buka MySQL Workbench, lalu **File > Open SQL Script** dan pilih `database/ceklist.sql.txt`.
2. Klik ikon petir (Execute). Database `ceklist_db` dan tabel `tugas` akan dibuat.
3. *(Opsional)* Untuk data demo, buka dan jalankan `database/seed-demo.sql` dengan cara yang sama.
   Isinya 16 tugas kuliah dengan tanggal yang dihitung relatif dari waktu import: ada yang tenggatnya hari ini, minggu ini, terlewat, selesai tepat waktu, selesai terlambat, dan selesai di bulan-bulan sebelumnya (untuk grafik rekap).
   Untuk mengosongkan data lama terlebih dahulu, hapus tanda `-- ` di depan baris `TRUNCATE TABLE tugas;` di bagian atas file.

   Lewat terminal:
   ```bash
   mysql -u root -p < database/ceklist.sql.txt
   mysql -u root -p ceklist_db < database/seed-demo.sql
   ```

### 2. Backend

```bash
cd backend
npm install
copy .env.example .env     # Windows  (macOS/Linux: cp .env.example .env)
node server.js
```

Isi file `.env`:

| Variabel | Contoh | Keterangan |
|---|---|---|
| `PORT` | `3000` | Port API |
| `DB_HOST` | `localhost` | Host MySQL |
| `DB_PORT` | `3306` | Opsional, bawaan 3306 |
| `DB_USER` | `root` | User MySQL |
| `DB_PASSWORD` | *(password MySQL kamu)* | |
| `DB_NAME` | `ceklist_db` | Nama database |

Jika berhasil, terminal menampilkan `CEKLIST API jalan di http://localhost:3000/api`.

> **Catatan MySQL 8:** jika muncul error `RSA public key is not available client side` atau `Public Key Retrieval is not allowed`, pastikan `backend/config/db.js` berisi opsi `allowPublicKeyRetrieval: true` (sudah ada di repo ini).

### 3. Android

1. Buka folder `android/` di Android Studio dan tunggu Gradle sync selesai.
2. Nyalakan emulator, lalu jalankan perintah ini di Terminal Android Studio agar aplikasi bisa mengakses `localhost:3000` milik laptop:
   ```bash
   adb reverse tcp:3000 tcp:3000
   ```
   Jika `adb` tidak dikenali, pakai path lengkapnya:
   ```bash
   # Windows
   %LOCALAPPDATA%\Android\Sdk\platform-tools\adb reverse tcp:3000 tcp:3000
   # macOS
   ~/Library/Android/sdk/platform-tools/adb reverse tcp:3000 tcp:3000
   ```
   Ulangi perintah ini setiap kali emulator dinyalakan ulang.
3. Klik **Run**. Pastikan backend masih berjalan.

## Endpoint API

Base URL: `http://localhost:3000/api`

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/tugas` | Menambah tugas (UC-1) |
| PUT | `/tugas/:id` | Mengedit tugas (UC-1) |
| DELETE | `/tugas/:id` | Menghapus tugas (UC-1) |
| GET | `/tugas?status=` | Daftar tugas, filter `belum` / `selesai` / `overdue` (UC-2) |
| GET | `/tugas/:id` | Detail tugas (UC-2) |
| PATCH | `/tugas/:id/status` | Mengubah status selesai / belum selesai (UC-2) |
| GET | `/rekap?tahun=` | Jumlah tugas selesai per bulan pada tahun tertentu (UC-3) |

## Aturan Kerja Tim

- Kerjakan fitur di folder use case masing-masing dan di branch terpisah. Merge ke `main` lewat pull request setelah build berhasil.
- Jangan mengubah halaman atau logika use case milik anggota lain. Perubahan yang menyangkut halaman orang lain diusulkan ke pemiliknya.
- Gunakan komponen bersama di `data/` dan `ui/komponen/`, jangan membuat duplikatnya.
- Jika menambah endpoint atau variabel `.env`, perbarui juga README ini dan `.env.example`.
