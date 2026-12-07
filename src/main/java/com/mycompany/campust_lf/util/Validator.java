package com.mycompany.campust_lf.util;

/** Kumpulan validasi input untuk laporan CampusLost & Found. */
public final class Validator {
    private static final int MIN_PHONE_LENGTH = 10;
    private static final int MAX_PHONE_LENGTH = 15;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private Validator() { }

    /** Memastikan teks wajib tidak kosong.
     * @param value nilai yang diperiksa
     * @param fieldName nama kolom untuk pesan kesalahan
     * @throws IllegalArgumentException jika nilai kosong
     */
    public static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
    }

    /** Memvalidasi nomor telepon berisi digit dengan panjang wajar.
     * @param phone nomor telepon
     * @throws IllegalArgumentException jika format tidak valid
     */
    public static void validatePhone(String phone) {
        requireText(phone, "Nomor telepon");
        if (!phone.matches("\\d{" + MIN_PHONE_LENGTH + "," + MAX_PHONE_LENGTH + "}")) {
            throw new IllegalArgumentException("Nomor telepon harus terdiri dari " + MIN_PHONE_LENGTH + " sampai " + MAX_PHONE_LENGTH + " digit.");
        }
    }

    /** Memvalidasi alamat email.
     * @param email alamat email
     * @throws IllegalArgumentException jika format tidak valid
     */
    public static void validateEmail(String email) {
        requireText(email, "Email");
        if (!email.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
    }

    /** Memastikan semua atribut umum laporan terisi.
     * @param nama nama barang
     * @param kategori kategori barang
     * @param ciri ciri barang
     * @param lokasi lokasi kejadian
     * @param waktu waktu kejadian
     */
    public static void validateCommon(String nama, String kategori, String ciri, String lokasi, String waktu) {
        requireText(nama, "Nama barang");
        requireText(kategori, "Kategori");
        requireText(ciri, "Ciri-ciri barang");
        requireText(lokasi, "Lokasi");
        requireText(waktu, "Waktu");
    }
}
