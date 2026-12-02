package model;

public abstract class Person {
    private int id; // Primary key tabel person (diisi otomatis oleh PostgreSQL)
    private String nama; // Atribut nama
    private String alamat; // Atribut alamat
    private String noTelpn; // Atribut nomor telepon
    private String email; // Atribut email

    // Constructor untuk data yang dibaca dari database (sudah punya id)
    public Person(int id, String nama, String alamat, String noTelpn, String email) {
        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.noTelpn = noTelpn;
        this.email = email;
    }

    // Constructor untuk data baru (id diisi setelah disimpan ke database)
    public Person(String nama, String alamat, String noTelpn, String email) {
        this(0, nama, alamat, noTelpn, email);
    }

    // Setters & getters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getNoTelpn() { return noTelpn; }
    public void setNoTelpn(String noTelpn) { this.noTelpn = noTelpn; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // Abstract method untuk menampilkan data, harus diimplementasikan oleh subclass
    public abstract void tampilkanData();
}
