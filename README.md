# SmartLiving: CampusLost & Found

Aplikasi desktop JavaFX untuk mencatat barang hilang dan barang temuan di lingkungan kampus. Pengguna dapat membuat laporan, melihat daftar laporan, memantau statistik, dan memperbarui status laporan.

## Teknologi dan prasyarat
- JDK 17 atau lebih baru (JavaFX 21 membutuhkan Java 17+).
- Apache Maven 3.8+.
- JavaFX 21.0.9 (dikelola melalui Maven).
- JUnit 5 untuk unit testing.

## Struktur arsitektur
- `model`: `Barang`, `BarangHilang`, dan `BarangDitemukan` sebagai representasi data.
- `view`: `CampusLostFoundView.java` membangun antarmuka JavaFX dan menampilkan hasil kepada pengguna.
- `Main.java`: titik masuk aplikasi.
- `controller`: `LaporanController` menjadi penghubung tampilan dengan layanan bisnis.
- `service`: `LaporanService` menjalankan validasi aturan bisnis, pembuatan ID, dan perubahan status.
- `repository`: `LaporanRepository` menangani baca/tulis file serialisasi.
- `util`: `Validator` berisi validasi input yang dapat digunakan ulang.

## Menjalankan aplikasi
Dari direktori yang berisi `pom.xml`, jalankan:

```bash
mvn clean javafx:run
```

Data disimpan pada `laporan_data.dat` di direktori kerja aplikasi. Jika file data tidak dapat dibaca, aplikasi menggunakan `laporan_data_recovery.dat` agar file lama tidak langsung tertimpa.

## Menjalankan unit test

```bash
mvn test
```

Pengujian berada di `src/test/java` dan mencakup pembuatan laporan, penyimpanan, validasi, perubahan status, kasus normal, kasus batas, dan exception.

## Catatan pengembangan
- Jangan menghapus `laporan_data.dat` jika ingin mempertahankan data laporan sebelumnya.
- Sebelum mengunggah ke GitHub, pastikan folder `target/` tidak disertakan.
