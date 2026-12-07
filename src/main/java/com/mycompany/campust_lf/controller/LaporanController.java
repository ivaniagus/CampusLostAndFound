package com.mycompany.campust_lf.controller;

import com.mycompany.campust_lf.*;
import com.mycompany.campust_lf.service.LaporanService;
import java.io.IOException;
import java.util.List;

/** Controller penghubung antarmuka JavaFX dengan aturan bisnis laporan. */
public class LaporanController {
    private final LaporanService service;

    /** Membuat controller.
     * @param service layanan bisnis laporan
     */
    public LaporanController(LaporanService service) { this.service = service; }

    /** Mengambil seluruh laporan. @return daftar laporan */
    public List<Barang> getAll() { return service.getAll(); }
    /** Mengambil laporan sesuai jenis. @param type kelas laporan @param <T> tipe laporan @return daftar laporan */
    public <T extends Barang> List<T> getByType(Class<T> type) { return service.getByType(type); }
    /** Meminta service membuat laporan kehilangan.
     * @param n nama barang @param k kategori @param c ciri barang @param l lokasi
     * @param w waktu @param p nama pelapor @param phone nomor telepon @param email email
     * @return laporan yang dibuat
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IOException jika penyimpanan gagal
     */
    public BarangHilang addLost(String n, String k, String c, String l, String w, String p, String phone, String email) throws IOException {
        return service.addLost(n, k, c, l, w, p, phone, email);
    }
    /** Meminta service membuat laporan temuan.
     * @param n nama barang @param k kategori @param c ciri barang @param l lokasi
     * @param w waktu @param p nama penemu @param opsi opsi penitipan
     * @return laporan yang dibuat
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IOException jika penyimpanan gagal
     */
    public BarangDitemukan addFound(String n, String k, String c, String l, String w, String p, String opsi) throws IOException {
        return service.addFound(n, k, c, l, w, p, opsi);
    }
    /** Meminta service memperbarui status laporan.
     * @param id ID laporan
     * @param status status tujuan
     * @throws IllegalArgumentException jika ID atau status tidak sesuai
     * @throws IOException jika penyimpanan gagal
     */
    public void updateStatus(String id, String status) throws IOException { service.updateStatus(id, status); }
    /** Memeriksa status aktif. */
    public boolean isActive(Barang report) { return service.isActive(report); }
}
