// untuk logika API UC-1, UC-2, UC-3
const db = require('../config/db');

// status dihitung: selesai / overdue / belum
const KOLOM = `*, CASE WHEN selesai = 1 THEN 'selesai'
  WHEN tenggat < NOW() THEN 'overdue' ELSE 'belum' END AS status`;

// UC-2: daftar tugas, bisa difilter ?status=belum|selesai|overdue
exports.daftarTugas = async (req, res) => {
  try {
    const [rows] = await db.query(`SELECT ${KOLOM} FROM tugas ORDER BY tenggat`);
    const { status } = req.query;
    res.json(status ? rows.filter(t => t.status === status) : rows);
  } catch (e) { res.status(500).json({ pesan: e.message }); }
};

// UC-2: detail satu tugas
exports.detailTugas = async (req, res) => {
  try {
    const [rows] = await db.query(`SELECT ${KOLOM} FROM tugas WHERE id = ?`, [req.params.id]);
    if (!rows.length) return res.status(404).json({ pesan: 'Tugas tidak ditemukan' });
    res.json(rows[0]);
  } catch (e) { res.status(500).json({ pesan: e.message }); }
};

// UC-2: tandai selesai / batal selesai
exports.ubahStatus = async (req, res) => {
  try {
    const selesai = req.body.selesai ? 1 : 0;
    await db.query(
      'UPDATE tugas SET selesai = ?, waktu_selesai = IF(? = 1, NOW(), NULL) WHERE id = ?',
      [selesai, selesai, req.params.id]);
    res.json({ pesan: 'Status diperbarui' });
  } catch (e) { res.status(500).json({ pesan: e.message }); }
};

// UC-1: tambah tugas
exports.tambahTugas = async (req, res) => {
  try {
    const { judul, catatan, tenggat, urgensi } = req.body;
    if (!judul || !tenggat) return res.status(400).json({ pesan: 'Judul dan tenggat wajib diisi' });
    const [hasil] = await db.query(
      'INSERT INTO tugas (judul, catatan, tenggat, urgensi) VALUES (?, ?, ?, ?)',
      [judul, catatan || null, tenggat, urgensi || 'sedang']);
    res.status(201).json({ id: hasil.insertId, pesan: 'Tugas ditambahkan' });
  } catch (e) { res.status(500).json({ pesan: e.message }); }
};

// UC-3: rekap jumlah tugas selesai per bulan dalam satu tahun
exports.rekapBulanan = async (req, res) => {
  try {
    const tahun = req.query.tahun || new Date().getFullYear();
    const [rows] = await db.query(
      `SELECT MONTH(waktu_selesai) AS bulan, COUNT(*) AS jumlah_selesai
       FROM tugas WHERE selesai = 1 AND YEAR(waktu_selesai) = ?
       GROUP BY bulan ORDER BY bulan`, [tahun]);
    res.json(rows);
  } catch (e) { res.status(500).json({ pesan: e.message }); }
};