// untuk daftar alamat endpoint API
const router = require('express').Router();
const c = require('../controllers/tugasController');

router.get('/tugas', c.daftarTugas);
router.get('/tugas/:id', c.detailTugas);
router.post('/tugas', c.tambahTugas);
router.patch('/tugas/:id/status', c.ubahStatus);
router.put('/tugas/:id', c.editTugas);
router.delete('/tugas/:id', c.hapusTugas);
router.get('/rekap', c.rekapBulanan);

module.exports = router;