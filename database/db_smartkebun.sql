-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 05, 2026 at 10:31 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_smartkebun`
--

-- --------------------------------------------------------

--
-- Table structure for table `riwayat_analisis`
--

CREATE TABLE `riwayat_analisis` (
  `id_riwayat` varchar(20) NOT NULL,
  `waktu_analisis` varchar(30) NOT NULL,
  `id_tanaman` varchar(20) NOT NULL,
  `nama_tanaman` varchar(100) NOT NULL,
  `jenis_tanaman` varchar(30) NOT NULL,
  `kelembapan_tanah` double NOT NULL,
  `suhu_udara` double NOT NULL,
  `kebutuhan_air` double NOT NULL,
  `jadwal_penyiraman` varchar(100) NOT NULL,
  `pemupukan` varchar(150) NOT NULL,
  `rekomendasi` text NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `tanaman`
--

CREATE TABLE `tanaman` (
  `id_tanaman` varchar(20) NOT NULL,
  `nama_tanaman` varchar(100) NOT NULL,
  `jenis_tanaman` varchar(30) NOT NULL,
  `umur_hari` int(11) NOT NULL,
  `luas_lahan` double NOT NULL,
  `kelembapan_tanah` double NOT NULL,
  `suhu_udara` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tanaman`
--

INSERT INTO `tanaman` (`id_tanaman`, `nama_tanaman`, `jenis_tanaman`, `umur_hari`, `luas_lahan`, `kelembapan_tanah`, `suhu_udara`) VALUES
('TNM-003', 'cabai', 'Tanaman Sayur', 30, 5, 55.8, 29.4),
('TNM-004', 'Sawi Hijau', 'Tanaman Sayur', 0, 20, 55.8, 29.4),
('TNM-005', 'Kangkung', 'Tanaman Sayur', 0, 20, 55.8, 29.4),
('TNM-006', 'Kangkung', 'Tanaman Sayur', 0, 2, 55.8, 29.4),
('TNM-007', 'Bayam', 'Tanaman Sayur', 0, 2, 55.8, 29.4);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `riwayat_analisis`
--
ALTER TABLE `riwayat_analisis`
  ADD PRIMARY KEY (`id_riwayat`);

--
-- Indexes for table `tanaman`
--
ALTER TABLE `tanaman`
  ADD PRIMARY KEY (`id_tanaman`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
