package com.mycompany.campust_lf;

/** Model laporan barang hilang beserta identitas pelapor. */
public class BarangHilang extends Barang {
    private static final long serialVersionUID = 1L;
    private final String namaPelapor, noTelepon, email;

    /** Membuat laporan kehilangan.
     * @param idBarang ID laporan @param namaBarang nama barang @param kategori kategori
     * @param ciriKhusus ciri barang @param lokasi lokasi @param waktu waktu @param status status
     * @param namaPelapor nama pelapor @param noTelepon nomor telepon @param email email pelapor
     */
    public BarangHilang(String idBarang,String namaBarang,String kategori,String ciriKhusus,String lokasi,String waktu,String status,
                        String namaPelapor,String noTelepon,String email) {
        super(idBarang,namaBarang,kategori,ciriKhusus,lokasi,waktu,status);
        this.namaPelapor=namaPelapor; this.noTelepon=noTelepon; this.email=email;
    }
    /** @return nama pelapor */ public String getNamaPelapor(){return namaPelapor;}
    /** @return nomor telepon pelapor */ public String getNoTelepon(){return noTelepon;}
    /** @return email pelapor */ public String getEmail(){return email;}
    @Override public String getDetailInfo(){
        return super.getDetailInfo()+"--- INFO PELAPOR ---\n"+String.format("%-14s: %s\n","Pelapor",namaPelapor)
                +String.format("%-14s: %s\n","Kontak",noTelepon)+String.format("%-14s: %s\n","Email",email)+"-------------------------\n";
    }
}
