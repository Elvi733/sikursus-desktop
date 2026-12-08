# sikursus-desktop

## UAS II - Kuitansi Jasper Per Pembayaran
- Halaman **Transaksi Pembayaran** punya tombol **Cetak Kuitansi**.
- Cara pakai: pilih satu baris pada JTable, klik **Cetak Kuitansi**; `id_pembayaran` dikirim ke JasperReports lewat parameter `P_ID_PEMBAYARAN`.
- Report: `src/main/resources/report/laporan_kuitansi_pembayaran.jrxml` (hanya menampilkan satu pembayaran).
- Isi: No. Transaksi, Nama, NIM, Kursus, Kelas, Tanggal, Metode, Total Bayar, Status.
- Kode: `PembayaranFrame.printKuitansi()` -> `ReportService.showKuitansiPembayaran(...)`.

## UAS I - Profil Pengguna (Profil Saya)
- Menu **Akun > Profil Saya** di Dashboard (bisa dibuka Admin maupun Operator).
- Fitur: lihat & ubah **Nama Lengkap, Email, No. HP**, pilih/hapus **foto profil** (PNG/JPG, maks. 2 MB), dan **ganti password** (wajib mengisi password lama, minimal 6 karakter, konfirmasi harus sama, dengan centang **Tampilkan kata sandi** untuk melihat isi kolom).
- Username dan role hanya-baca; perubahan langsung memperbarui sesi (nama di Dashboard ikut berubah).
- Database: kolom `nama_lengkap`, `email`, `no_hp`, `foto_profil` pada tabel `users` (sudah ada di `Database/db_sikursus.sql`; import ulang file tersebut jika database lama belum punya kolom ini).
- Foto disalin ke folder `foto_profil/` di direktori kerja aplikasi; yang disimpan di database hanya path-nya.
- Kode: `view/ProfilFrame`, `dao/UserDAO` (`findById`, `updateProfil`, `changePassword`), `model/User`.
- Akun demo: `admin` / `Admin@123`, `operator` / `Operator@123`.
