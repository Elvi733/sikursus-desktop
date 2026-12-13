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

## UAS III - Modul Kehadiran
- Menu **Transaksi > Kehadiran** di Dashboard (Admin maupun Operator). Mencatat kehadiran peserta pada setiap pertemuan kelas.
- Form: **Peserta/Pendaftaran**, **Pertemuan** (1-16), **Tanggal** (yyyy-MM-dd), **Status** (HADIR / IZIN / SAKIT / ALPA), **Keterangan**; tombol **Simpan, Ubah, Hapus, Reset**, plus kolom **Cari** dan tabel data (klik baris untuk mengubah/menghapus).
- Validasi: peserta wajib dipilih, tanggal harus valid, pertemuan 1-16, dan satu pendaftaran hanya boleh punya satu catatan per pertemuan (duplikat ditolak dengan pesan jelas; juga dijaga UNIQUE KEY di database).
- Database: tabel baru `kehadiran` (`id_kehadiran`, `id_pendaftaran`, `pertemuan`, `tanggal`, `status`, `keterangan`) dengan foreign key ke `pendaftaran`.
  - Database baru: import `Database/db_sikursus.sql` (sudah termasuk tabel + data contoh).
  - Database lama yang sudah berisi data: jalankan `Database/uas3_kehadiran.sql`.
- Kode: `model/Kehadiran`, `dao/KehadiranDAO` (semua SQL), `view/KehadiranFrame`, menu di `view/DashboardFrame`. Desain mengikuti `ViewUtil` (header ungu, tombol & tabel sama seperti halaman lain).
- Tambahan tampilan: kartu ringkasan (Total, Hadir, Izin, Sakit, Alpa) di atas form yang ikut berubah mengikuti filter, status berwarna pada tabel, serta filter **Kelas** dan **Pertemuan** di samping kolom Cari. Palet warna tetap palet SIKURSUS.
