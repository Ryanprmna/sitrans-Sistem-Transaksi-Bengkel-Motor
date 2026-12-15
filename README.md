# SITRANS: Sistem Informasi Transaksi Bengkel Sepeda Motor

Aplikasi desktop berbasis Java untuk mencatat transaksi servis dan penjualan sparepart pada bengkel motor skala UMKM. Dibuat sebagai proyek mata kuliah **Pemrograman Desktop (TINFCW242108)**, Program Studi S1 Teknik Informatika, Universitas Kuningan.

Mitra penelitian: **Bengkel Kramat Motor**, Kuningan, Jawa Barat.

![Java](https://img.shields.io/badge/Java-25_LTS-orange)
![Swing](https://img.shields.io/badge/GUI-Java_Swing-blue)
![MariaDB](https://img.shields.io/badge/Database-MariaDB_10.11-003545)
![Platform](https://img.shields.io/badge/Platform-Windows_10%2F11-lightgrey)

![LOGIN FORM SITRANS](docs/screenshots/login-form.png)
![DASHBOARD OWNER](docs/screenshots/dashboard-owner.png)
![DASHBOARD KASIR](docs/screenshots/dashboard-kasir.png)

---

## Latar Belakang

Bengkel Kramat Motor masih mencatat transaksi pada nota kertas dan stok pada buku stok. Kondisi ini menimbulkan beberapa masalah:

- Rekap penjualan harus menghitung tumpukan nota satu per satu, sehingga lama dan rawan salah hitung.
- Stok pada buku tidak selalu sama dengan stok fisik di gudang.
- Barang keluar tidak dicatat saat transaksi terjadi.
- Riwayat servis kendaraan tidak tercatat.

SITRANS dibuat untuk menyelesaikan masalah tersebut. Aplikasi ini terkait dengan **SDG 8.3** (mendukung pertumbuhan UMKM).

## Fitur

**Autentikasi dan hak akses**

- Login dengan dua peran: **Pemilik** dan **Kasir**
- Kata sandi disimpan sebagai hash **SHA-256**
- Tiga kali gagal login berturut-turut menutup aplikasi
- Dashboard dan menu berbeda untuk setiap peran

**Pemilik**

- Kelola sparepart dan kategori (tambah, ubah, hapus, cari, filter kategori dan status stok)
- Catat stok masuk
- Kelola layanan dan tarif
- Kelola data mekanik
- Kelola akun kasir
- Cetak laporan rekap pendapatan dan laporan stok sparepart
- Dashboard: jumlah transaksi, pendapatan servis, pendapatan penjualan sparepart, daftar stok menipis

**Kasir**

- Catat transaksi servis dan/atau penjualan sparepart dengan beberapa item (master-detail)
- Subtotal dan total dihitung otomatis
- Stok berkurang otomatis, dan jumlah yang melebihi stok ditolak
- Cari kendaraan berdasarkan plat nomor, kelola data kendaraan dan pelanggan
- Lihat riwayat servis per kendaraan
- Cetak nota transaksi (pratinjau dan ekspor PDF)

**Keandalan data**

- Penyimpanan transaksi memakai transaksi basis data (`commit` dan `rollback`), sehingga stok tidak pernah berkurang tanpa transaksi yang sah
- Seluruh query memakai `PreparedStatement` untuk mencegah SQL injection

## Teknologi

| Komponen        | Versi                        |
| --------------- | ---------------------------- |
| Sistem operasi  | Windows 11                   |
| JDK             | 25.0.2 LTS                   |
| IDE             | Apache NetBeans 29           |
| GUI             | Java Swing                   |
| Basis data      | MariaDB 10.11.19 (via XAMPP) |
| JDBC driver     | MySQL Connector/J 9.4.0      |
| Laporan         | JasperReports 6.21.3         |
| Version control | Git 2.52.0                   |

## Arsitektur

Proyek memakai pemisahan lapisan **Model-DAO-View**, dengan controller pada modul login dan pengelolaan sparepart.

```
SITRANS-SistemTransaksiBengkelMotor/
├── Config/        Koneksi.java (membaca config.properties)
├── Main/          Main.java (titik masuk aplikasi)
├── controller/    Logika untuk modul login dan sparepart
├── dao/           Akses basis data dengan PreparedStatement
├── model/         Kelas entitas; Kasir dan Pemilik mewarisi Pengguna
├── util/          Hash kata sandi, penyimpan sesi, format, pembantu laporan
├── view/          Form login dan form bersama
├── view.admin/    Tampilan untuk Pemilik
└── view.kasir/    Tampilan untuk Kasir
```

Konsep OOP yang diterapkan:

- **Pewarisan dan polimorfisme**: `Kasir` dan `Pemilik` mewarisi `Pengguna`. Pemeriksaan `instanceof` menentukan dashboard yang dibuka.
- **Enkapsulasi**: atribut `private` dengan getter dan setter pada kelas model.

## Basis Data

Nama basis data: `db_sitrans`, terdiri atas 10 tabel yang dinormalisasi sampai 3NF.

`pengguna`, `mekanik`, `pelanggan`, `kendaraan`, `kategori_sparepart`, `sparepart`, `layanan`, `transaksi`, `transaksi_detail`, `stok_masuk`

Relasi utama:

- `transaksi` 1 ke N `transaksi_detail` (master-detail)
- `kendaraan` dan `mekanik` pada `transaksi` bersifat opsional, karena penjualan sparepart tanpa servis tidak memerlukannya
- Setiap baris `transaksi_detail` berisi tepat satu item, sparepart atau layanan

## Instalasi dan Menjalankan

### Prasyarat

- JDK terpasang (proyek dikembangkan dengan JDK 25)
- XAMPP (MariaDB) atau MySQL/MariaDB lain yang kompatibel
- Apache NetBeans (disarankan)

### Langkah

1. **Clone repositori**

   ```bash
   git clone https://github.com/Ryanprmna/sitrans-Sistem-Transaksi-Bengkel-Motor.git
   ```

2. **Siapkan basis data**
   - Jalankan MySQL/MariaDB dari XAMPP Control Panel
   - Buka phpMyAdmin dan buat basis data `db_sitrans`
   - Impor skrip SQL dari repositori `database/db_sitrans.sql`

3. **Atur koneksi**

   Buat atau sesuaikan berkas `config.properties` di folder root proyek:

   ```properties
   db.url=jdbc:mysql://localhost:3306/db_sitrans?useSSL=false&serverTimezone=Asia/Jakarta
   db.user=root
   db.password=
   ```

   Sesuaikan `db.user` dan `db.password` dengan pengaturan MariaDB kamu.

4. **Buka proyek di NetBeans**
   - File, lalu Open Project, pilih folder proyek
   - Pastikan library terpasang: MySQL Connector/J dan JasperReports beserta dependensinya
   - Jalankan `Main.java` (Shift+F6)

5. **Login**

   Gunakan akun uji yang ada pada data awal basis data.
   1. Owner
      Username : Owner
      Password : Owner123
   2. Kasir
      Username : Coswara
      Password : Coswara123

## Pengujian

Fungsi diuji secara mandiri untuk KF-01 sampai KF-16 pada Tahap 2. Detail hasil ada pada laporan Tahap 2.

## Status Pengembangan

| Tahap   | Cakupan                                                        | Status        |
| ------- | -------------------------------------------------------------- | ------------- |
| Tahap 1 | Analisis kebutuhan, ERD, normalisasi, DDL, rancangan antarmuka | Selesai       |
| Tahap 2 | Implementasi aplikasi: login, CRUD, transaksi, laporan         | Selesai       |
| Tahap 3 | Pengujian black-box, pengemasan JAR, laporan akhir             | Dalam rencana |

## Batasan

- Berjalan luring pada satu komputer
- Tidak menghitung laba atau pembukuan lengkap
- Tidak menangani pemesanan barang ke pemasok
- Tidak ada antarmuka untuk pelanggan
- Belum terhubung dengan printer thermal atau pembayaran digital

## Pengembang

**Ryan Permana**
NIM 20250810033, TINFC-2025-03
Program Studi S1 Teknik Informatika, Fakultas Ilmu Komputer, Universitas Kuningan

Dosen pengampu: Rio Andriyat Krisdiawan, S.Kom., M.Kom.

---

_Proyek ini dibuat untuk keperluan akademik._
