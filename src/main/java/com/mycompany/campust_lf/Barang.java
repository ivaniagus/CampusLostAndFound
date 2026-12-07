package com.mycompany.campust_lf;

import java.io.Serializable;

/** Model dasar yang menyimpan informasi umum barang dalam laporan. */
public class Barang implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idBarang, namaBarang, kategori, ciriKhusus, lokasi, waktu, status;

    /** Membuat objek barang.
     * @param idBarang ID unik laporan
     * @param namaBarang nama barang
     * @param kategori kategori barang
     * @param ciriKhusus ciri khusus barang
     * @param lokasi lokasi kejadian
     * @param waktu waktu kejadian
     * @param status status laporan
     */
    public Barang(String idBarang, String namaBarang, String kategori, String ciriKhusus, String lokasi, String waktu, String status) {
        this.idBarang=idBarang; this.namaBarang=namaBarang; this.kategori=kategori; this.ciriKhusus=ciriKhusus;
        this.lokasi=lokasi; this.waktu=waktu; this.status=status;
    }
    /** @return ID laporan */ public String getIdBarang(){return idBarang;}
    /** @return nama barang */ public String getNamaBarang(){return namaBarang;}
    /** @return kategori barang */ public String getKategori(){return kategori;}
    /** @return ciri khusus barang */ public String getCiriKhusus(){return ciriKhusus;}
    /** @return lokasi kejadian */ public String getLokasi(){return lokasi;}
    /** @return waktu kejadian */ public String getWaktu(){return waktu;}
    /** @return status laporan */ public String getStatus(){return status;}
    /** @param value ID laporan baru */ public void setIdBarang(String value){idBarang=value;}
    /** @param value nama barang baru */ public void setNamaBarang(String value){namaBarang=value;}
    /** @param value kategori baru */ public void setKategori(String value){kategori=value;}
    /** @param value ciri barang baru */ public void setCiriKhusus(String value){ciriKhusus=value;}
    /** @param value lokasi baru */ public void setLokasi(String value){lokasi=value;}
    /** @param value waktu baru */ public void setWaktu(String value){waktu=value;}
    /** @param value status baru */ public void setStatus(String value){status=value;}

    /** Menghasilkan detail umum barang untuk ditampilkan.
     * @return teks detail barang
     */
    public String getDetailInfo() {
        return "--- DETAIL BARANG ---\n" + String.format("%-14s: %s\n", "ID", idBarang)
                + String.format("%-14s: %s\n", "Nama", namaBarang)
                + String.format("%-14s: %s\n", "Kategori", kategori)
                + String.format("%-14s: %s\n", "Ciri-ciri", ciriKhusus)
                + String.format("%-14s: %s\n", "Lokasi", lokasi)
                + String.format("%-14s: %s\n", "Waktu", waktu)
                + String.format("%-14s: %s\n", "Status", status);
    }
    /** Menampilkan detail barang ke konsol untuk kebutuhan diagnostik. */
    public void tampilkanInfo(){System.out.print(getDetailInfo());}
}
