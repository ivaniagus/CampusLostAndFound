package com.mycompany.campust_lf.service;

import com.mycompany.campust_lf.*;
import com.mycompany.campust_lf.repository.LaporanRepository;
import com.mycompany.campust_lf.util.Validator;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/** Menangani aturan bisnis pembuatan, pencarian, dan perubahan laporan. */
public class LaporanService {
    public static final String STATUS_HILANG_AKTIF = "Hilang - Menunggu";
    public static final String STATUS_HILANG_SELESAI = "Sudah Ditemukan";
    public static final String STATUS_TEMUAN_AKTIF = "Ditemukan - Tersedia";
    public static final String STATUS_TEMUAN_SELESAI = "Sudah Diklaim";
    private static final String PREFIX_HILANG = "HL-";
    private static final String PREFIX_TEMUAN = "TM-";
    private static final int ID_WIDTH = 3;

    private final LaporanRepository repository;
    private final List<Barang> reports = new ArrayList<>();
    private int lostSequence;
    private int foundSequence;

    /** Membuat service dan memuat data tersimpan.
     * @param repository penyimpanan laporan
     * @throws IOException jika data yang ada gagal dibaca
     */
    public LaporanService(LaporanRepository repository) throws IOException {
        this.repository = Objects.requireNonNull(repository, "Repository wajib tersedia.");
        reports.addAll(repository.loadAll());
        updateSequences();
    }

    /** Mengembalikan salinan daftar seluruh laporan.
     * @return daftar laporan
     */
    public List<Barang> getAll() { return new ArrayList<>(reports); }

    /** Menambahkan laporan kehilangan setelah seluruh input tervalidasi.
     * @param nama nama barang
     * @param kategori kategori barang
     * @param ciri ciri khusus barang
     * @param lokasi lokasi kehilangan
     * @param waktu waktu kehilangan
     * @param pelapor nama pelapor
     * @param phone nomor telepon pelapor
     * @param email email pelapor
     * @return laporan kehilangan yang berhasil dibuat
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IOException jika laporan gagal disimpan
     */
    public BarangHilang addLost(String nama, String kategori, String ciri, String lokasi, String waktu,
                                String pelapor, String phone, String email) throws IOException {
        Validator.validateCommon(nama, kategori, ciri, lokasi, waktu);
        Validator.requireText(pelapor, "Nama pelapor");
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        String id = PREFIX_HILANG + String.format("%0" + ID_WIDTH + "d", lostSequence + 1);
        BarangHilang report = new BarangHilang(id, clean(nama), clean(kategori), clean(ciri), clean(lokasi), clean(waktu),
                STATUS_HILANG_AKTIF, clean(pelapor), clean(phone), clean(email));
        reports.add(report);
        try { persist(); } catch (IOException ex) { reports.remove(report); throw ex; }
        lostSequence++;
        return report;
    }

    /** Menambahkan laporan barang temuan setelah input tervalidasi.
     * @param nama nama barang
     * @param kategori kategori barang
     * @param ciri ciri khusus barang
     * @param lokasi lokasi penemuan
     * @param waktu waktu penemuan
     * @param penemu nama penemu
     * @param opsiTitip pilihan POS atau BAWA SENDIRI
     * @return laporan temuan yang berhasil dibuat
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IOException jika laporan gagal disimpan
     */
    public BarangDitemukan addFound(String nama, String kategori, String ciri, String lokasi, String waktu,
                                    String penemu, String opsiTitip) throws IOException {
        Validator.validateCommon(nama, kategori, ciri, lokasi, waktu);
        Validator.requireText(penemu, "Nama penemu");
        if (!"POS".equals(opsiTitip) && !"BAWA SENDIRI".equals(opsiTitip))
            throw new IllegalArgumentException("Opsi titip harus POS atau BAWA SENDIRI.");
        String id = PREFIX_TEMUAN + String.format("%0" + ID_WIDTH + "d", foundSequence + 1);
        BarangDitemukan report = new BarangDitemukan(id, clean(nama), clean(kategori), clean(ciri), clean(lokasi), clean(waktu),
                STATUS_TEMUAN_AKTIF, clean(penemu), opsiTitip);
        reports.add(report);
        try { persist(); } catch (IOException ex) { reports.remove(report); throw ex; }
        foundSequence++;
        return report;
    }

    /** Mengubah status laporan berdasarkan ID.
     * @param id ID laporan
     * @param newStatus status tujuan
     * @throws IllegalArgumentException jika ID tidak ditemukan atau status tidak sesuai jenis
     * @throws IOException jika perubahan gagal disimpan
     */
    public void updateStatus(String id, String newStatus) throws IOException {
        Validator.requireText(id, "ID laporan");
        Barang report = reports.stream().filter(item -> item.getIdBarang().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Laporan tidak ditemukan."));
        boolean validLost = report instanceof BarangHilang && STATUS_HILANG_SELESAI.equals(newStatus);
        boolean validFound = report instanceof BarangDitemukan && STATUS_TEMUAN_SELESAI.equals(newStatus);
        if (!validLost && !validFound) throw new IllegalArgumentException("Status tidak sesuai dengan jenis laporan.");
        String previous = report.getStatus();
        report.setStatus(newStatus);
        try { persist(); } catch (IOException ex) { report.setStatus(previous); throw ex; }
    }

    /** Mengambil laporan berdasarkan jenis class.
     * @param type tipe laporan
     * @param <T> turunan Barang
     * @return daftar laporan sesuai tipe
     */
    public <T extends Barang> List<T> getByType(Class<T> type) {
        return reports.stream().filter(type::isInstance).map(type::cast).collect(Collectors.toList());
    }

    /** Memeriksa apakah laporan masih aktif.
     * @param report laporan
     * @return true jika status belum selesai
     */
    public boolean isActive(Barang report) {
        return report instanceof BarangHilang ? STATUS_HILANG_AKTIF.equals(report.getStatus())
                : report instanceof BarangDitemukan && STATUS_TEMUAN_AKTIF.equals(report.getStatus());
    }

    private String clean(String value) { return value.trim(); }
    private void persist() throws IOException { repository.saveAll(reports); }

    private void updateSequences() {
        for (Barang report : reports) {
            String id = report.getIdBarang();
            if (id == null) continue;
            if (id.startsWith(PREFIX_HILANG)) lostSequence = Math.max(lostSequence, parseSequence(id, PREFIX_HILANG));
            if (id.startsWith(PREFIX_TEMUAN)) foundSequence = Math.max(foundSequence, parseSequence(id, PREFIX_TEMUAN));
        }
    }
    private int parseSequence(String id, String prefix) {
        try { return Integer.parseInt(id.substring(prefix.length())); }
        catch (NumberFormatException ex) { return 0; }
    }
}
