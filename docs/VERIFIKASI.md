# Catatan Code Review dan Debugging

Dokumen ini menjadi checklist verifikasi manual sebelum UAP. Jangan menandai pemeriksaan selesai sebelum benar-benar dilakukan di IDE.

## Code review
- [ ] Form kehilangan menolak kolom wajib yang kosong.
- [ ] Form kehilangan menolak nomor telepon yang bukan digit atau panjangnya di luar rentang.
- [ ] Form kehilangan menolak email dengan format tidak valid.
- [ ] Form temuan hanya menerima opsi `POS` atau `BAWA SENDIRI`.
- [ ] ID laporan dibuat berurutan dan tidak bertambah ketika validasi gagal.
- [ ] Status laporan kehilangan hanya dapat diubah menjadi `Sudah Ditemukan`.
- [ ] Status laporan temuan hanya dapat diubah menjadi `Sudah Diklaim`.
- [ ] Kegagalan penyimpanan ditampilkan kepada pengguna dan tidak menelan exception.
- [ ] Data yang sudah ada tetap dapat dibaca dari `laporan_data.dat`.

## Skenario debugging di NetBeans / IntelliJ
1. Pasang breakpoint pada `LaporanService.addLost()` sebelum validasi dan setelah ID dibuat.
2. Jalankan aplikasi dalam mode Debug, isi form kehilangan dengan data valid.
3. Gunakan Step Over untuk memeriksa validasi, pembentukan ID, penambahan data, dan penyimpanan.
4. Ulangi dengan nomor telepon tidak valid; pastikan exception ditangkap oleh event handler dan laporan tidak ditambahkan.
5. Pasang breakpoint pada `LaporanService.updateStatus()` dan periksa jenis laporan serta status tujuan.
6. Periksa panel Variables/Watch untuk `lostSequence`, `foundSequence`, `reports`, dan `newStatus`.

## Unit test
Jalankan `mvn test`. Seluruh test harus berstatus `Tests run` tanpa failure/error. Screenshot hasil pengujian dan aplikasi JavaFX disimpan untuk bukti pengumpulan.
