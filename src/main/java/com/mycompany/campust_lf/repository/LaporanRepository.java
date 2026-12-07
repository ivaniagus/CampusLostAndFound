package com.mycompany.campust_lf.repository;

import com.mycompany.campust_lf.Barang;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Mengelola penyimpanan dan pemuatan laporan menggunakan Java Serialization. */
public class LaporanRepository {
    private final Path dataPath;

    /** Membuat repository dengan lokasi file data.
     * @param filePath lokasi file serialisasi
     */
    public LaporanRepository(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) throw new IllegalArgumentException("Path data tidak boleh kosong.");
        this.dataPath = Paths.get(filePath);
    }

    /** Membaca seluruh laporan dari file.
     * @return daftar laporan; daftar kosong jika file belum tersedia
     * @throws IOException jika file gagal dibaca
     */
    public List<Barang> loadAll() throws IOException {
        if (!Files.exists(dataPath)) return new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(dataPath))) {
            Object value = input.readObject();
            if (!(value instanceof List<?>)) throw new IOException("Format file laporan tidak dikenali.");
            List<Barang> result = new ArrayList<>();
            for (Object item : (List<?>) value) {
                if (!(item instanceof Barang)) throw new IOException("Terdapat data laporan yang tidak valid.");
                result.add((Barang) item);
            }
            return result;
        } catch (ClassNotFoundException ex) {
            throw new IOException("Kelas data laporan tidak ditemukan.", ex);
        }
    }

    /** Menyimpan daftar laporan ke file.
     * @param reports daftar laporan
     * @throws IOException jika penyimpanan gagal
     */
    public void saveAll(List<Barang> reports) throws IOException {
        Path parent = dataPath.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(dataPath))) {
            output.writeObject(new ArrayList<>(reports));
        }
    }
}
