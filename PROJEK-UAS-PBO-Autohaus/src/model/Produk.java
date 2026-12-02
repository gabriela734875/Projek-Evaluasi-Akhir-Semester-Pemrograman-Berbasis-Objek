package model;

public class Produk {
    private String kodeProduk; // Kode produk (primary key)
    private String modelTipe; // Atribut tipe produk
    private String warna; // Atribut warna
    private String noMesin; // Atribut nomor mesin produk
    private String noRangka; // Atribut nomor rangka produk
    private Long harga; // Long untuk satuan rupiah

    public Produk(String kodeProduk, String modelTipe, String warna, String noMesin,
                  String noRangka, Long harga) { // Constructor dengan semua atribut
        this.kodeProduk = kodeProduk;
        this.modelTipe = modelTipe;
        this.warna = warna;
        this.noMesin = noMesin;
        this.noRangka = noRangka;
        this.harga = harga;
    }

    public String getKodeProduk() { return kodeProduk; }
    public void setKodeProduk(String kodeProduk) { this.kodeProduk = kodeProduk; }

    public String getModelTipe() { return modelTipe; }
    public void setModelTipe(String modelTipe) { this.modelTipe = modelTipe; }

    public String getWarna() { return warna; }
    public void setWarna(String warna) { this.warna = warna; }

    public String getNoMesin() { return noMesin; }
    public void setNoMesin(String noMesin) { this.noMesin = noMesin; }

    public String getNoRangka() { return noRangka; }
    public void setNoRangka(String noRangka) { this.noRangka = noRangka; }

    public Long getHarga() { return harga; }
    public void setHarga(Long harga) { this.harga = harga; }

    @Override // Method toString() untuk menampilkan teks di ComboBox
    public String toString() { // Teks yang tampil di ComboBox
        return kodeProduk + " - " + modelTipe + " / " + warna;
    }
}
