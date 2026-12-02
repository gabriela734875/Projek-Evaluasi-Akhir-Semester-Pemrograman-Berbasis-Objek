package model;

public class Buyer extends Person implements Cetak {
    private String noKTP; // Nomor KTP (unik)
    private String pekerjaan; // Atribut pekerjaan
    private String tanggalLahir; // String sesuai class diagram
    private String alamatKantor; // Atribut alamat kantor

    // Constructor dari database (dengan id person)
    public Buyer(int id, String nama, String alamat, String noTelpn, String email,
                 String noKTP, String pekerjaan, String tanggalLahir, String alamatKantor) {
        super(id, nama, alamat, noTelpn, email);
        this.noKTP = noKTP;
        this.pekerjaan = pekerjaan;
        this.tanggalLahir = tanggalLahir;
        this.alamatKantor = alamatKantor;
    }

    // Constructor untuk buyer baru
    public Buyer(String nama, String alamat, String noTelpn, String email,
                 String noKTP, String pekerjaan, String tanggalLahir, String alamatKantor) {
        super(nama, alamat, noTelpn, email);
        this.noKTP = noKTP;
        this.pekerjaan = pekerjaan;
        this.tanggalLahir = tanggalLahir;
        this.alamatKantor = alamatKantor;
    }

    public void pesanKendaraan() {
        System.out.println(getNama() + " sedang memesan kendaraan.");
    }

    @Override // Method untuk menampilkan data buyer
    public void cetak() {
        System.out.println("--- Cetak Data Buyer ---");
        tampilkanData();
    }

    @Override // Method untuk menampilkan data buyer
    public void tampilkanData() {
        System.out.println("Nama Buyer    : " + getNama());
        System.out.println("No KTP        : " + noKTP);
        System.out.println("Alamat        : " + getAlamat());
        System.out.println("No Telp       : " + getNoTelpn());
        System.out.println("Email         : " + getEmail());
        System.out.println("Pekerjaan     : " + pekerjaan);
        System.out.println("Tanggal Lahir : " + tanggalLahir);
        System.out.println("Alamat Kantor : " + alamatKantor);
    }

    public String getNoKTP() { return noKTP; } // Getter untuk nomor KTP
    public void setNoKTP(String noKTP) { this.noKTP = noKTP; }

    public String getPekerjaan() { return pekerjaan; }
    public void setPekerjaan(String pekerjaan) { this.pekerjaan = pekerjaan; }

    public String getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(String tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getAlamatKantor() { return alamatKantor; }
    public void setAlamatKantor(String alamatKantor) { this.alamatKantor = alamatKantor; }

    @Override
    public String toString() { // Teks yang tampil di ComboBox
        return noKTP + " - " + getNama();
    }
}
