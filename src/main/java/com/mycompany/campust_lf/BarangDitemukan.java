package com.mycompany.campust_lf;

/** Model laporan barang temuan beserta informasi penemu dan penitipan. */
public class BarangDitemukan extends Barang {
    private static final long serialVersionUID = 1L;
    private final String namaPenemu;
    private String opsiTitip;

    /** Membuat laporan barang temuan.
     * @param idBarang ID laporan @param namaBarang nama barang @param kategori kategori
     * @param ciriKhusus ciri barang @param lokasi lokasi @param waktu waktu @param status status
     * @param namaPenemu nama penemu @param opsiTitip POS atau BAWA SENDIRI
     */
    public BarangDitemukan(String idBarang,String namaBarang,String kategori,String ciriKhusus,String lokasi,String waktu,String status,
                           String namaPenemu,String opsiTitip){
        super(idBarang,namaBarang,kategori,ciriKhusus,lokasi,waktu,status);
        this.namaPenemu=namaPenemu; setOpsiTitip(opsiTitip);
    }
    /** @return nama penemu */ public String getNamaPenemu(){return namaPenemu;}
    /** @return opsi penitipan */ public String getOpsiTitip(){return opsiTitip;}
    /** Mengatur opsi penitipan.
     * @param value POS atau BAWA SENDIRI
     * @throws IllegalArgumentException jika opsi tidak dikenali
     */
    public void setOpsiTitip(String value){
        if (!"POS".equals(value) && !"BAWA SENDIRI".equals(value)) throw new IllegalArgumentException("Opsi titip harus POS atau BAWA SENDIRI.");
        opsiTitip=value;
    }
    @Override public String getDetailInfo(){
        String label="POS".equals(opsiTitip)?"Pos Penyimpanan Resmi":"Dibawa Sendiri";
        return super.getDetailInfo()+"--- INFO PENEMU ---\n"+String.format("%-14s: %s\n","Nama",namaPenemu)
                +String.format("%-14s: %s\n","Opsi Titip",label)+"-------------------------\n";
    }
}
