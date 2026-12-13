-- ============================================================
-- SIKURSUS Desktop - db_sikursus (LENGKAP, termasuk UAS I User Profile + UAS III Kehadiran)
-- Cara pakai: phpMyAdmin > tab Import > pilih file ini > Go.
-- File ini membuat database, menghapus tabel lama (jika ada), lalu
-- membuat ulang semua tabel + data contoh + relasi.
-- Akun demo: admin / Admin@123 , operator / Operator@123
-- ============================================================

CREATE DATABASE IF NOT EXISTS `db_sikursus` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_sikursus`;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `kehadiran`;
DROP TABLE IF EXISTS `pembayaran`;
DROP TABLE IF EXISTS `pendaftaran`;
DROP TABLE IF EXISTS `kelas`;
DROP TABLE IF EXISTS `kursus`;
DROP TABLE IF EXISTS `instruktur`;
DROP TABLE IF EXISTS `peserta`;
DROP TABLE IF EXISTS `users`;
SET FOREIGN_KEY_CHECKS = 1;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET AUTOCOMMIT = 0;
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_sikursus`
--

-- --------------------------------------------------------

--
-- Table structure for table `instruktur`
--

CREATE TABLE `instruktur` (
  `id_instruktur` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `keahlian` varchar(100) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `instruktur`
--

INSERT INTO `instruktur` (`id_instruktur`, `nama`, `keahlian`, `no_hp`, `email`) VALUES
(1, 'Hendra Wijaya, M.Kom', 'Pemrograman Java & OOP', '082170441101', 'hendra.wijaya@sikursus.id'),
(2, 'Nadia Safitri, S.T', 'Basis Data & UI/UX Design', '082170441102', 'nadia.safitri@sikursus.id'),
(3, 'Fajar Ramadhan, M.T', 'Web & Mobile Development', '082170441103', 'fajar.ramadhan@sikursus.id');

-- --------------------------------------------------------

--
-- Table structure for table `kehadiran` (UAS III)
--

CREATE TABLE `kehadiran` (
  `id_kehadiran` int(11) NOT NULL,
  `id_pendaftaran` int(11) NOT NULL,
  `pertemuan` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `status` enum('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
  `keterangan` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `kehadiran`
--

INSERT INTO `kehadiran` (`id_kehadiran`, `id_pendaftaran`, `pertemuan`, `tanggal`, `status`, `keterangan`) VALUES
(1, 1, 1, '2026-11-02', 'HADIR', ''),
(2, 1, 2, '2026-11-09', 'HADIR', ''),
(3, 2, 1, '2026-11-06', 'HADIR', ''),
(4, 2, 2, '2026-11-13', 'SAKIT', 'Surat dokter menyusul'),
(5, 3, 1, '2026-11-02', 'IZIN', 'Keperluan keluarga'),
(6, 3, 2, '2026-11-09', 'HADIR', ''),
(7, 4, 1, '2026-11-12', 'ALPA', 'Tanpa keterangan'),
(8, 5, 1, '2026-11-06', 'HADIR', '');

-- --------------------------------------------------------

--
-- Table structure for table `kelas`
--

CREATE TABLE `kelas` (
  `id_kelas` int(11) NOT NULL,
  `id_kursus` int(11) NOT NULL,
  `id_instruktur` int(11) NOT NULL,
  `nama_kelas` varchar(50) NOT NULL,
  `tanggal_mulai` date DEFAULT NULL,
  `kapasitas` int(11) DEFAULT 20
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `kelas`
--

INSERT INTO `kelas` (`id_kelas`, `id_kursus`, `id_instruktur`, `nama_kelas`, `tanggal_mulai`, `kapasitas`) VALUES
(1, 1, 1, 'PBO-Pagi-A', '2026-11-02', 30),
(2, 2, 2, 'DB-Siang-B', '2026-11-06', 25),
(3, 3, 3, 'ENT-Sore-C', '2026-11-12', 20);

-- --------------------------------------------------------

--
-- Table structure for table `kursus`
--

CREATE TABLE `kursus` (
  `id_kursus` int(11) NOT NULL,
  `kode_kursus` varchar(20) NOT NULL,
  `nama_kursus` varchar(100) NOT NULL,
  `level` varchar(30) NOT NULL,
  `biaya` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `kursus`
--

INSERT INTO `kursus` (`id_kursus`, `kode_kursus`, `nama_kursus`, `level`, `biaya`) VALUES
(1, 'KRS-101', 'Pemrograman Java Swing & JDBC', 'BASIC', '450000.00'),
(2, 'KRS-102', 'Administrasi Database & JasperReport', 'INTERMEDIATE', '600000.00'),
(3, 'KRS-103', 'Arsitektur Aplikasi Enterprise', 'ADVANCED', '850000.00');

-- --------------------------------------------------------

--
-- Table structure for table `pembayaran`
--

CREATE TABLE `pembayaran` (
  `id_pembayaran` int(11) NOT NULL,
  `id_pendaftaran` int(11) NOT NULL,
  `tanggal_bayar` date NOT NULL,
  `nominal` decimal(12,2) NOT NULL,
  `metode` varchar(30) NOT NULL,
  `status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `pembayaran`
--

INSERT INTO `pembayaran` (`id_pembayaran`, `id_pendaftaran`, `tanggal_bayar`, `nominal`, `metode`, `status`) VALUES
(1, 1, '2026-11-02', '450000.00', 'TRANSFER', 'LUNAS'),
(2, 2, '2026-11-05', '600000.00', 'QRIS', 'LUNAS'),
(3, 3, '2026-11-09', '450000.00', 'TUNAI', 'LUNAS'),
(4, 4, '2026-11-12', '400000.00', 'TRANSFER', 'MENUNGGU'),
(5, 5, '2026-11-15', '600000.00', 'QRIS', 'LUNAS');

-- --------------------------------------------------------

--
-- Table structure for table `pendaftaran`
--

CREATE TABLE `pendaftaran` (
  `id_pendaftaran` int(11) NOT NULL,
  `id_peserta` int(11) NOT NULL,
  `id_kelas` int(11) NOT NULL,
  `tanggal_daftar` date NOT NULL,
  `status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `pendaftaran`
--

INSERT INTO `pendaftaran` (`id_pendaftaran`, `id_peserta`, `id_kelas`, `tanggal_daftar`, `status`) VALUES
(1, 1, 1, '2026-11-01', 'AKTIF'),
(2, 2, 2, '2026-11-04', 'AKTIF'),
(3, 3, 1, '2026-11-08', 'AKTIF'),
(4, 4, 3, '2026-11-11', 'AKTIF'),
(5, 5, 2, '2026-11-14', 'AKTIF'),
(6, 5, 2, '2026-11-21', 'DAFTAR'),
(7, 1, 2, '2026-11-21', 'DAFTAR');

-- --------------------------------------------------------

--
-- Table structure for table `peserta`
--

CREATE TABLE `peserta` (
  `id_peserta` int(11) NOT NULL,
  `nim` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `jenis_kelamin` varchar(15) NOT NULL,
  `prodi` varchar(100) NOT NULL,
  `no_hp` varchar(20) NOT NULL,
  `email` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `peserta`
--

INSERT INTO `peserta` (`id_peserta`, `nim`, `nama`, `jenis_kelamin`, `prodi`, `no_hp`, `email`) VALUES
(1, '2924011', 'Rizka Aulia Putri', 'P', 'Informatika', '085263119901', 'rizka.aulia@mhs.ac.id'),
(2, '2924012', 'Farhan Alamsyah', 'L', 'Sistem Informasi', '085263119902', 'farhan.alamsyah@mhs.ac.id'),
(3, '2924013', 'Nabila Khairunnisa', 'P', 'Informatika', '085263119903', 'nabila.khairunnisa@mhs.ac.id'),
(4, '2924014', 'Dimas Pratama Putra', 'L', 'Teknik Komputer', '085263119904', 'dimas.pratama@mhs.ac.id'),
(5, '2924015', 'Annisa Rahma Sari', 'P', 'Informatika', '085263119905', 'annisa.rahma@mhs.ac.id');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('ADMIN','OPERATOR') NOT NULL DEFAULT 'OPERATOR',
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  `nama_lengkap` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `foto_profil` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id_user`, `username`, `password_hash`, `role`, `aktif`, `nama_lengkap`, `email`, `no_hp`, `foto_profil`) VALUES
(1, 'admin_demo', '120000:dFTA8SeqTcD13JGcbo7SVA==:1pU4RkK/sOZrrR+cJ2iwV+suHoxfOoImlqXkLHSbsPA=', 'ADMIN', 1, 'Admin Demo', 'admin_demo@gmail.com', '08123456780', NULL),
(2, 'operator_demo', '120000:i7sHmYAJTXJDp2qE0sktzg==:o88QZ7K9Hw0y2vIcH2KIri8QBom2ZFTsX/FrQSKjtXc=', 'OPERATOR', 1, 'Operator Demo', 'operator_demo@gmail.com', '08123456781', NULL),
(3, 'admin', '120000:ID/GhbtQCcydj6S4tXBcJQ==:b+5n3hE+jLHmEbtoR7VDjusPUpI42Kznz2GGQgedW40=', 'ADMIN', 1, 'Administrator SIKURSUS', 'admin@gmail.com', '08123456788', NULL),
(4, 'operator', '120000:CmseS7+OTh5AaZ9BHQnEmA==:susv1hpuVSBbbKYQeV5JB/XISX41LDnCKb4Ih+0pXzI=', 'OPERATOR', 1, 'Operator SIKURSUS', 'operator@gmail.com', '08123456789', NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `instruktur`
--
ALTER TABLE `instruktur`
  ADD PRIMARY KEY (`id_instruktur`);

--
-- Indexes for table `kehadiran`
--
ALTER TABLE `kehadiran`
  ADD PRIMARY KEY (`id_kehadiran`),
  ADD UNIQUE KEY `uq_kehadiran_pendaftaran_pertemuan` (`id_pendaftaran`,`pertemuan`);

--
-- Indexes for table `kelas`
--
ALTER TABLE `kelas`
  ADD PRIMARY KEY (`id_kelas`),
  ADD KEY `fk_kelas_kursus` (`id_kursus`),
  ADD KEY `fk_kelas_instruktur` (`id_instruktur`);

--
-- Indexes for table `kursus`
--
ALTER TABLE `kursus`
  ADD PRIMARY KEY (`id_kursus`),
  ADD UNIQUE KEY `uq_kursus_kode` (`kode_kursus`);

--
-- Indexes for table `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`),
  ADD KEY `fk_pembayaran_pendaftaran` (`id_pendaftaran`);

--
-- Indexes for table `pendaftaran`
--
ALTER TABLE `pendaftaran`
  ADD PRIMARY KEY (`id_pendaftaran`),
  ADD KEY `fk_pendaftaran_peserta` (`id_peserta`),
  ADD KEY `fk_pendaftaran_kelas` (`id_kelas`);

--
-- Indexes for table `peserta`
--
ALTER TABLE `peserta`
  ADD PRIMARY KEY (`id_peserta`),
  ADD UNIQUE KEY `uq_peserta_nim` (`nim`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `uq_users_username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `instruktur`
--
ALTER TABLE `instruktur`
  MODIFY `id_instruktur` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `kehadiran`
--
ALTER TABLE `kehadiran`
  MODIFY `id_kehadiran` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `kelas`
--
ALTER TABLE `kelas`
  MODIFY `id_kelas` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `kursus`
--
ALTER TABLE `kursus`
  MODIFY `id_kursus` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `pembayaran`
--
ALTER TABLE `pembayaran`
  MODIFY `id_pembayaran` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `pendaftaran`
--
ALTER TABLE `pendaftaran`
  MODIFY `id_pendaftaran` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `peserta`
--
ALTER TABLE `peserta`
  MODIFY `id_peserta` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `kehadiran`
--
ALTER TABLE `kehadiran`
  ADD CONSTRAINT `fk_kehadiran_pendaftaran` FOREIGN KEY (`id_pendaftaran`) REFERENCES `pendaftaran` (`id_pendaftaran`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `kelas`
--
ALTER TABLE `kelas`
  ADD CONSTRAINT `fk_kelas_instruktur` FOREIGN KEY (`id_instruktur`) REFERENCES `instruktur` (`id_instruktur`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_kelas_kursus` FOREIGN KEY (`id_kursus`) REFERENCES `kursus` (`id_kursus`) ON UPDATE CASCADE;

--
-- Constraints for table `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD CONSTRAINT `fk_pembayaran_pendaftaran` FOREIGN KEY (`id_pendaftaran`) REFERENCES `pendaftaran` (`id_pendaftaran`) ON UPDATE CASCADE;

--
-- Constraints for table `pendaftaran`
--
ALTER TABLE `pendaftaran`
  ADD CONSTRAINT `fk_pendaftaran_kelas` FOREIGN KEY (`id_kelas`) REFERENCES `kelas` (`id_kelas`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_pendaftaran_peserta` FOREIGN KEY (`id_peserta`) REFERENCES `peserta` (`id_peserta`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
