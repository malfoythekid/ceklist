-- =====================================================================
-- CEKLIST - Data demo (untuk screenshot laporan & video demo)
-- =====================================================================
-- Semua tanggal dihitung RELATIF dari waktu file ini dijalankan
-- (NOW() / CURDATE()), jadi datanya selalu "segar" kapan pun di-import.
--
-- Cara import:
--   A. MySQL Workbench: File > Open SQL Script > pilih file ini > klik petir (Execute).
--   B. Terminal:  mysql -u root -p ceklist_db < seed-demo.sql
--
-- Catatan:
--   - Grafik Rekap hanya menghitung tugas yang selesai di TAHUN yang dipilih.
--     Data selesai paling lama ~11 bulan ke belakang, jadi kalau di-import
--     bulan Desember semuanya masih masuk tahun yang sama.
--   - Jalankan ulang kapan saja kalau mau data demo baru (hapus data lama dulu).
-- =====================================================================

USE ceklist_db;

-- (Opsional) Hapus data lama dulu. Hilangkan tanda "-- " di salah satu baris:
-- DELETE FROM tugas;
-- TRUNCATE TABLE tugas;   -- sekalian reset id ke 1

INSERT INTO tugas (judul, catatan, tenggat, urgensi, selesai, waktu_selesai, dibuat_pada) VALUES

-- ---------- Hari ini & beberapa hari ke depan (belum selesai) ----------
('Laporan Praktikum PAM Modul 6',
 'Bab hasil dan pembahasan, sertakan screenshot aplikasi.',
 TIMESTAMP(CURDATE(), '23:59:00'), 'tinggi', 0, NULL, NOW() - INTERVAL 5 DAY),

('Kuis Online Basis Data',
 'Materi normalisasi 1NF sampai 3NF di e-learning.',
 NOW() + INTERVAL 3 HOUR, 'sedang', 0, NULL, NOW() - INTERVAL 3 DAY),

('Upload Video Demo Final Project',
 'Durasi maksimal 10 menit, resolusi 1080p, link YouTube unlisted.',
 TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '23:59:00'), 'tinggi', 0, NULL, NOW() - INTERVAL 7 DAY),

('Presentasi Kelompok IMK',
 'Siapkan slide evaluasi heuristik, bagi tugas presenter.',
 TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '09:30:00'), 'sedang', 0, NULL, NOW() - INTERVAL 6 DAY),

('Tugas Statistika Bab Regresi',
 'Kerjakan soal nomor 1-10 dan lampirkan output Excel.',
 TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '16:00:00'), 'rendah', 0, NULL, NOW() - INTERVAL 2 DAY),

('Revisi Proposal PKM',
 'Perbaiki latar belakang sesuai catatan dosen pembimbing.',
 TIMESTAMP(CURDATE() + INTERVAL 9 DAY, '12:00:00'), 'sedang', 0, NULL, NOW() - INTERVAL 1 DAY),

-- ---------- Terlewat (tenggat sudah lewat, belum selesai) ----------
('Latihan Soal Jaringan Komputer',
 'Subnetting dan routing statis, kumpulkan lewat Google Classroom.',
 TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '23:59:00'), 'tinggi', 0, NULL, NOW() - INTERVAL 8 DAY),

('Resume Jurnal Kewarganegaraan',
 'Minimal 2 halaman, format PDF.',
 TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '20:00:00'), 'rendah', 0, NULL, NOW() - INTERVAL 10 DAY),

-- ---------- Selesai minggu ini ----------
('Mockup Figma Halaman Rekap',
 'Hi-fi untuk 3 halaman utama aplikasi.',
 TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '23:59:00'), 'sedang', 1,
 TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '21:15:00'), NOW() - INTERVAL 9 DAY),     -- tepat waktu

('Laporan Praktikum Basis Data',
 'Query JOIN dan subquery.',
 TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '23:59:00'), 'tinggi', 1,
 TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '10:40:00'), NOW() - INTERVAL 14 DAY),    -- terlambat

-- ---------- Selesai bulan-bulan sebelumnya (jumlah per bulan bervariasi untuk grafik Rekap) ----------
('Tugas Pemrograman Web', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL 0 DAY, 'tinggi', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL -3 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL -5 DAY),

('Kuis Basis Data', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL -8 DAY, 'sedang', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL -8 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL -13 DAY),

('Laporan Praktikum Jarkom', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL 6 DAY, 'sedang', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL 7 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL -5 DAY),  -- terlambat

('Resume Jurnal Ilmiah', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL -8 DAY, 'sedang', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL -5 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL -13 DAY),  -- terlambat

('Latihan Soal Statistika', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL 8 DAY, 'tinggi', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL 9 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL 3 DAY),  -- terlambat

('Presentasi IMK', NULL,
 NOW() - INTERVAL 1 MONTH + INTERVAL 8 DAY, 'rendah', 1,
 NOW() - INTERVAL 1 MONTH + INTERVAL 8 DAY, NOW() - INTERVAL 1 MONTH + INTERVAL 3 DAY),

('Desain ERD Perpustakaan', NULL,
 NOW() - INTERVAL 2 MONTH + INTERVAL 7 DAY, 'sedang', 1,
 NOW() - INTERVAL 2 MONTH + INTERVAL 5 DAY, NOW() - INTERVAL 2 MONTH + INTERVAL 0 DAY),

('Esai Bahasa Inggris', NULL,
 NOW() - INTERVAL 2 MONTH + INTERVAL 7 DAY, 'tinggi', 1,
 NOW() - INTERVAL 2 MONTH + INTERVAL 9 DAY, NOW() - INTERVAL 2 MONTH + INTERVAL 0 DAY),  -- terlambat

('Tugas Besar Algoritma', NULL,
 NOW() - INTERVAL 2 MONTH + INTERVAL -7 DAY, 'sedang', 1,
 NOW() - INTERVAL 2 MONTH + INTERVAL -8 DAY, NOW() - INTERVAL 2 MONTH + INTERVAL -13 DAY),

('Kuis Matematika Diskrit', NULL,
 NOW() - INTERVAL 2 MONTH + INTERVAL 7 DAY, 'tinggi', 1,
 NOW() - INTERVAL 2 MONTH + INTERVAL 7 DAY, NOW() - INTERVAL 2 MONTH + INTERVAL -1 DAY),

('Makalah Etika Profesi', NULL,
 NOW() - INTERVAL 3 MONTH + INTERVAL 5 DAY, 'sedang', 1,
 NOW() - INTERVAL 3 MONTH + INTERVAL 2 DAY, NOW() - INTERVAL 3 MONTH + INTERVAL -7 DAY),

('Review Paper Sistem Informasi', NULL,
 NOW() - INTERVAL 3 MONTH + INTERVAL 8 DAY, 'sedang', 1,
 NOW() - INTERVAL 3 MONTH + INTERVAL 6 DAY, NOW() - INTERVAL 3 MONTH + INTERVAL 0 DAY),

('Diagram UML Use Case', NULL,
 NOW() - INTERVAL 3 MONTH + INTERVAL -5 DAY, 'rendah', 1,
 NOW() - INTERVAL 3 MONTH + INTERVAL -6 DAY, NOW() - INTERVAL 3 MONTH + INTERVAL -14 DAY),

('Laporan Kunjungan Industri', NULL,
 NOW() - INTERVAL 4 MONTH + INTERVAL 6 DAY, 'tinggi', 1,
 NOW() - INTERVAL 4 MONTH + INTERVAL 4 DAY, NOW() - INTERVAL 4 MONTH + INTERVAL -6 DAY),

('Mockup Aplikasi Mobile', NULL,
 NOW() - INTERVAL 4 MONTH + INTERVAL -1 DAY, 'rendah', 1,
 NOW() - INTERVAL 4 MONTH + INTERVAL -1 DAY, NOW() - INTERVAL 4 MONTH + INTERVAL -12 DAY),

('Analisis Kebutuhan Sistem', NULL,
 NOW() - INTERVAL 4 MONTH + INTERVAL -5 DAY, 'sedang', 1,
 NOW() - INTERVAL 4 MONTH + INTERVAL -6 DAY, NOW() - INTERVAL 4 MONTH + INTERVAL -16 DAY),

('Tugas Manajemen Proyek', NULL,
 NOW() - INTERVAL 4 MONTH + INTERVAL -9 DAY, 'tinggi', 1,
 NOW() - INTERVAL 4 MONTH + INTERVAL -9 DAY, NOW() - INTERVAL 4 MONTH + INTERVAL -19 DAY),

('Kuis Kewarganegaraan', NULL,
 NOW() - INTERVAL 4 MONTH + INTERVAL 0 DAY, 'tinggi', 1,
 NOW() - INTERVAL 4 MONTH + INTERVAL -3 DAY, NOW() - INTERVAL 4 MONTH + INTERVAL -12 DAY),

('Studi Kasus E-Business', NULL,
 NOW() - INTERVAL 5 MONTH + INTERVAL -8 DAY, 'sedang', 1,
 NOW() - INTERVAL 5 MONTH + INTERVAL -10 DAY, NOW() - INTERVAL 5 MONTH + INTERVAL -14 DAY),

('Laporan Akhir Praktikum', NULL,
 NOW() - INTERVAL 5 MONTH + INTERVAL -9 DAY, 'tinggi', 1,
 NOW() - INTERVAL 5 MONTH + INTERVAL -11 DAY, NOW() - INTERVAL 5 MONTH + INTERVAL -21 DAY),

('UTS Take Home Pemrograman Web', NULL,
 NOW() - INTERVAL 6 MONTH + INTERVAL -1 DAY, 'rendah', 1,
 NOW() - INTERVAL 6 MONTH + INTERVAL -3 DAY, NOW() - INTERVAL 6 MONTH + INTERVAL -13 DAY),

('Proposal Penelitian', NULL,
 NOW() - INTERVAL 6 MONTH + INTERVAL 1 DAY, 'sedang', 1,
 NOW() - INTERVAL 6 MONTH + INTERVAL 2 DAY, NOW() - INTERVAL 6 MONTH + INTERVAL -4 DAY),  -- terlambat

('Rangkuman Materi Data Mining', NULL,
 NOW() - INTERVAL 6 MONTH + INTERVAL -4 DAY, 'tinggi', 1,
 NOW() - INTERVAL 6 MONTH + INTERVAL -5 DAY, NOW() - INTERVAL 6 MONTH + INTERVAL -12 DAY),

('Tugas Kelompok ERP', NULL,
 NOW() - INTERVAL 7 MONTH + INTERVAL 2 DAY, 'rendah', 1,
 NOW() - INTERVAL 7 MONTH + INTERVAL -1 DAY, NOW() - INTERVAL 7 MONTH + INTERVAL -5 DAY),

('Laporan Praktikum Basis Data Modul 3', NULL,
 NOW() - INTERVAL 8 MONTH + INTERVAL 4 DAY, 'rendah', 1,
 NOW() - INTERVAL 8 MONTH + INTERVAL 2 DAY, NOW() - INTERVAL 8 MONTH + INTERVAL -7 DAY),

('Kuis Sistem Operasi', NULL,
 NOW() - INTERVAL 8 MONTH + INTERVAL 7 DAY, 'sedang', 1,
 NOW() - INTERVAL 8 MONTH + INTERVAL 4 DAY, NOW() - INTERVAL 8 MONTH + INTERVAL -4 DAY),

('Wireframe Website Toko', NULL,
 NOW() - INTERVAL 8 MONTH + INTERVAL -3 DAY, 'rendah', 1,
 NOW() - INTERVAL 8 MONTH + INTERVAL -2 DAY, NOW() - INTERVAL 8 MONTH + INTERVAL -11 DAY),  -- terlambat

('Analisis SWOT Startup', NULL,
 NOW() - INTERVAL 8 MONTH + INTERVAL -3 DAY, 'rendah', 1,
 NOW() - INTERVAL 8 MONTH + INTERVAL 0 DAY, NOW() - INTERVAL 8 MONTH + INTERVAL -12 DAY),  -- terlambat

('Tugas Akuntansi Dasar', NULL,
 NOW() - INTERVAL 9 MONTH + INTERVAL -1 DAY, 'tinggi', 1,
 NOW() - INTERVAL 9 MONTH + INTERVAL 1 DAY, NOW() - INTERVAL 9 MONTH + INTERVAL -11 DAY),  -- terlambat

('Peta Konsep Kecerdasan Bisnis', NULL,
 NOW() - INTERVAL 9 MONTH + INTERVAL 9 DAY, 'tinggi', 1,
 NOW() - INTERVAL 9 MONTH + INTERVAL 8 DAY, NOW() - INTERVAL 9 MONTH + INTERVAL 4 DAY),

('Laporan Magang Mingguan', NULL,
 NOW() - INTERVAL 10 MONTH + INTERVAL 4 DAY, 'sedang', 1,
 NOW() - INTERVAL 10 MONTH + INTERVAL 1 DAY, NOW() - INTERVAL 10 MONTH + INTERVAL -7 DAY),

('Kuis Pengantar Sains Data', NULL,
 NOW() - INTERVAL 10 MONTH + INTERVAL 2 DAY, 'sedang', 1,
 NOW() - INTERVAL 10 MONTH + INTERVAL 5 DAY, NOW() - INTERVAL 10 MONTH + INTERVAL -3 DAY),  -- terlambat

('Normalisasi Database', NULL,
 NOW() - INTERVAL 10 MONTH + INTERVAL -4 DAY, 'sedang', 1,
 NOW() - INTERVAL 10 MONTH + INTERVAL -3 DAY, NOW() - INTERVAL 10 MONTH + INTERVAL -11 DAY),  -- terlambat

('Video Pitching Ide Bisnis', NULL,
 NOW() - INTERVAL 11 MONTH + INTERVAL -7 DAY, 'rendah', 1,
 NOW() - INTERVAL 11 MONTH + INTERVAL -7 DAY, NOW() - INTERVAL 11 MONTH + INTERVAL -12 DAY);
