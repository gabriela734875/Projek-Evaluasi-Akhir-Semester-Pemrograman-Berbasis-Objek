package model;

public class Seller extends Person implements Cetak {
    private String idSeller; // Kode seller (unik), contoh: S001
    private String jabatan; // Atribut jabatan
    private String username; // Username untuk login
    private String password; // Hash BCrypt dari password (bukan teks asli)

    // Constructor dari database tanpa data login (dipakai saat membaca data penjualan)
    public Seller(int id, String nama, String alamat, String noTelpn, String email,
                  String idSeller, String jabatan) {
        super(id, nama, alamat, noTelpn, email);
        this.idSeller = idSeller;
        this.jabatan = jabatan;
    }

    // Constructor dari database lengkap dengan username dan hash password
    public Seller(int id, String nama, String alamat, String noTelpn, String email,
                  String idSeller, String jabatan, String username, String password) {
        this(id, nama, alamat, noTelpn, email, idSeller, jabatan);
        this.username = username;
        this.password = password;
    }

    // Constructor untuk seller baru (password sudah berupa hash BCrypt)
    public Seller(String nama, String alamat, String noTelpn, String email,
                  String idSeller, String jabatan, String username, String password) {
        super(nama, alamat, noTelpn, email);
        this.idSeller = idSeller;
        this.jabatan = jabatan;
        this.username = username;
        this.password = password;
    }

    public void inputPenjualan() { // Method untuk menampilkan teks saat seller menginput data penjualan
        System.out.println(getNama() + " sedang menginput data penjualan.");
    }

    @Override
    public void cetak() {
        System.out.println("--- Cetak Data Seller ---");
        tampilkanData();
    }

    @Override
    public void tampilkanData() {
        System.out.println("ID Seller : " + idSeller);
        System.out.println("Nama      : " + getNama());
        System.out.println("Jabatan   : " + jabatan);
        System.out.println("Alamat    : " + getAlamat());
        System.out.println("No Telp   : " + getNoTelpn());
        System.out.println("Email     : " + getEmail());
    }

    public String getIdSeller() { return idSeller; }
    public void setIdSeller(String idSeller) { this.idSeller = idSeller; }

    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; } // hash BCrypt
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() { // Teks yang tampil di ComboBox
        return idSeller + " - " + getNama();
    }
}
