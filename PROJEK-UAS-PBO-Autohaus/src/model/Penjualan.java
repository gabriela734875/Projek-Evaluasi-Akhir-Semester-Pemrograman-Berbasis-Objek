package model;

public class Penjualan {
    private String noSPK; // Nomor surat pemesanan kendaraan (primary key)
    private String tanggal; // Tanggal transaksi (dd-MM-yyyy)
    private int jumlahUnit; // Jumlah unit kendaraan yang dijual
    private double discount; // Diskon dalam persen
    private String leasing; // Penyedia kredit (bank/leasing), "-" jika bukan kredit
    private String metodePembayaran; // Metode pembayaran
    private long bookingFee; // Booking fee (rupiah)
    private long hargaTotal; // Harga satuan produk saat transaksi (rupiah), dikali jumlahUnit di hitungTotal()

    // Relasi ke class lain (disimpan di database sebagai foreign key)
    private Seller seller;
    private Buyer buyer;
    private Produk produk;
    private boolean dibatalkan; // true jika transaksi sudah dicatat batal

    // Constructor dengan semua atribut dasar
    public Penjualan(String noSPK, String tanggal, int jumlahUnit, double discount,
                     String leasing, String metodePembayaran, long bookingFee, long hargaTotal) {
        this.noSPK = noSPK;
        this.tanggal = tanggal;
        this.jumlahUnit = jumlahUnit;
        this.discount = discount;
        this.leasing = leasing;
        this.metodePembayaran = metodePembayaran;
        this.bookingFee = bookingFee;
        this.hargaTotal = hargaTotal;
    }

    // Constructor lengkap beserta relasi Seller, Buyer, dan Produk
    public Penjualan(String noSPK, String tanggal, int jumlahUnit, double discount,
                     String leasing, String metodePembayaran, long bookingFee, long hargaTotal,
                     Seller seller, Buyer buyer, Produk produk) {
        this(noSPK, tanggal, jumlahUnit, discount, leasing, metodePembayaran, bookingFee, hargaTotal);
        this.seller = seller;
        this.buyer = buyer;
        this.produk = produk;
    }

    public long hitungTotal() { // Menghitung total harga transaksi setelah diskon
        long subtotal = Math.multiplyExact(this.hargaTotal, this.jumlahUnit);
        return Math.round(subtotal * (1.0 - this.discount / 100.0));
    }

    public long hitungPengembalianBookingFee(double persentase) {
        return Math.round(this.bookingFee * persentase / 100.0);
    }

    public String getNoSPK() { return noSPK; }
    public void setNoSPK(String noSPK) { this.noSPK = noSPK; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public int getJumlahUnit() { return jumlahUnit; }
    public void setJumlahUnit(int jumlahUnit) { this.jumlahUnit = jumlahUnit; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public String getLeasing() { return leasing; }
    public void setLeasing(String leasing) { this.leasing = leasing; }

    public String getMetodePembayaran() { return metodePembayaran; }
    public void setMetodePembayaran(String metodePembayaran) { this.metodePembayaran = metodePembayaran; }

    public long getBookingFee() { return bookingFee; }
    public void setBookingFee(long bookingFee) { this.bookingFee = bookingFee; }

    public long getHargaTotal() { return hargaTotal; }
    public void setHargaTotal(long hargaTotal) { this.hargaTotal = hargaTotal; }

    public Seller getSeller() { return seller; }
    public void setSeller(Seller seller) { this.seller = seller; }

    public Buyer getBuyer() { return buyer; }
    public void setBuyer(Buyer buyer) { this.buyer = buyer; }

    public Produk getProduk() { return produk; }
    public void setProduk(Produk produk) { this.produk = produk; }

    public boolean isDibatalkan() { return dibatalkan; }
    public void setDibatalkan(boolean dibatalkan) { this.dibatalkan = dibatalkan; }
}
