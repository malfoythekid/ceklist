# CEKLIST

Aplikasi Android untuk mencatat tugas beserta tenggat dan urgensinya, memantau status penyelesaiannya (belum, selesai, overdue), dan melihat rekap produktivitas bulanan.

Dibangun dengan **Jetpack Compose + Retrofit** (client) yang terhubung ke **REST API Node.js + Express** dan **database MySQL**.

Project Akhir Pemrograman Aplikasi Mobile – Kelompok 4.

## Use Case

| Use Case | Package | Penanggung Jawab |
|---|---|---|
| UC-1 Mencatat dan menjadwalkan tugas | `fitur_catat_tugas` | Nanda Varesa Ramadhani |
| UC-2 Memantau status penyelesaian tugas | `fitur_pantau_status` | Zaskia Nasywa Ramdhani Abqoriyah |
| UC-3 Merekap produktivitas bulanan | `fitur_rekap_produktivitas` | Ardian Akbar Rahmadi |

## Struktur Repositori

```
ceklist/
├── database/ceklist.sql      # skrip database dan data contoh
├── backend/                  # REST API (Express)
│   ├── config/               # koneksi MySQL
│   ├── controllers/          # logika endpoint
│   ├── routes/               # daftar URL API
│   ├── server.js
│   └── .env.example
└── android/                  # project Android Studio
    └── app/src/main/java/id/ac/ub/ceklist/
        ├── data/                       # model, interface API, Retrofit (dipakai bersama)
        ├── fitur_catat_tugas/          # UC-1
        ├── fitur_pantau_status/        # UC-2
        ├── fitur_rekap_produktivitas/  # UC-3
        ├── ui/theme/
        └── MainActivity.kt             # navigasi
```

Setiap folder fitur berisi `viewmodel/` (state dan akses data) dan `screen/` (tampilan Compose).

## Cara Menjalankan

**Prasyarat:** MySQL 8, Node.js 18+, Android Studio, dan emulator Android.

1. **Database.** Jalankan `database/ceklist.sql` di MySQL Workbench.
2. **Backend**
   ```bash
   cd backend
   npm install
   copy .env.example .env   # lalu isi DB_PASSWORD
   node server.js
   ```
   API berjalan di `http://localhost:3000/api`.
3. **Android**
   - Buka folder `android/` di Android Studio.
   - Setelah emulator menyala, jalankan di Terminal:
     ```bash
     adb reverse tcp:3000 tcp:3000
     ```
     Ulangi perintah ini setiap kali emulator dinyalakan ulang.
   - Klik Run.

## Endpoint API

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/api/tugas` | Menambah tugas (UC-1) |
| GET | `/api/tugas?status=` | Daftar tugas, filter `belum` / `selesai` / `overdue` (UC-2) |
| GET | `/api/tugas/:id` | Detail tugas (UC-2) |
| PATCH | `/api/tugas/:id/status` | Mengubah status selesai (UC-2) |
| GET | `/api/rekap?tahun=` | Jumlah tugas selesai per bulan (UC-3) |

## Aturan Kerja Tim

- Kerjakan fitur di folder use case masing-masing dan di branch terpisah. Merge ke `main` setelah build berhasil.
- Gunakan komponen bersama di `data/` dan jangan membuat duplikatnya.
- Jika menambah endpoint atau variabel `.env`, perbarui juga README ini dan `.env.example`.