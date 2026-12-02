package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Buyer;
import model.Penjualan;
import model.Produk;
import model.Seller;

public class PenjualanDAO { // Data Access Object untuk entitas Penjualan

    private static final String SELECT_ALL = // Query SQL untuk mengambil semua data penjualan beserta informasi terkait
        "SELECT pj.no_spk, pj.tanggal, pj.jumlah_unit, pj.discount, pj.leasing, " 
      + "pj.metode_pembayaran, pj.booking_fee, pj.harga_total, "
      + "ps.id AS s_id, ps.nama AS s_nama, ps.alamat AS s_alamat, ps.no_telpn AS s_telp, "
      + "ps.email AS s_email, sl.id_seller, sl.jabatan, "
      + "pb.id AS b_id, pb.nama AS b_nama, pb.alamat AS b_alamat, pb.no_telpn AS b_telp, "
      + "pb.email AS b_email, bu.no_ktp, bu.pekerjaan, bu.tanggal_lahir, bu.alamat_kantor, "
      + "pr.kode_produk, pr.model_tipe, pr.warna, pr.no_mesin, pr.no_rangka, pr.harga, "
      + "(pm.no_spk IS NOT NULL) AS batal "
      + "FROM penjualan pj "
      + "JOIN seller sl ON sl.id = pj.seller_id "
      + "JOIN person ps ON ps.id = sl.id "
      + "JOIN buyer bu ON bu.id = pj.buyer_id "
      + "JOIN person pb ON pb.id = bu.id "
      + "JOIN produk pr ON pr.kode_produk = pj.kode_produk "
      + "LEFT JOIN pembatalan pm ON pm.no_spk = pj.no_spk "
      + "ORDER BY pj.no_spk DESC";

    public List<Penjualan> getAll() throws SQLException { // Mengambil semua data penjualan beserta informasi terkait dari database
        List<Penjualan> list = new ArrayList<>(); // Membuat list untuk menyimpan data penjualan
        try (Connection conn = PostgreSQLConnection.getConnection(); // Mengambil koneksi ke database
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Seller seller = new Seller(rs.getInt("s_id"), rs.getString("s_nama"),
                        rs.getString("s_alamat"), rs.getString("s_telp"), rs.getString("s_email"),
                        rs.getString("id_seller"), rs.getString("jabatan"));
                Buyer buyer = new Buyer(rs.getInt("b_id"), rs.getString("b_nama"),
                        rs.getString("b_alamat"), rs.getString("b_telp"), rs.getString("b_email"),
                        rs.getString("no_ktp"), rs.getString("pekerjaan"),
                        rs.getString("tanggal_lahir"), rs.getString("alamat_kantor"));
                Produk produk = new Produk(rs.getString("kode_produk"), rs.getString("model_tipe"),
                        rs.getString("warna"), rs.getString("no_mesin"), rs.getString("no_rangka"),
                        rs.getLong("harga"));
                Penjualan pj = new Penjualan(rs.getString("no_spk"), rs.getString("tanggal"),
                        rs.getInt("jumlah_unit"), rs.getDouble("discount"), rs.getString("leasing"),
                        rs.getString("metode_pembayaran"), rs.getLong("booking_fee"),
                        rs.getLong("harga_total"), seller, buyer, produk);
                pj.setDibatalkan(rs.getBoolean("batal"));
                list.add(pj);
            }
        }
        return list;
    }

    public void insert(Penjualan p) throws SQLException { // Menambahkan data penjualan baru ke database
        String sql = "INSERT INTO penjualan (no_spk, tanggal, jumlah_unit, discount, leasing, "
                   + "metode_pembayaran, booking_fee, harga_total, seller_id, buyer_id, kode_produk) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection(); // Mengambil koneksi ke database
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNoSPK());
            ps.setString(2, p.getTanggal());
            ps.setInt(3, p.getJumlahUnit());
            ps.setDouble(4, p.getDiscount());
            ps.setString(5, p.getLeasing());
            ps.setString(6, p.getMetodePembayaran());
            ps.setLong(7, p.getBookingFee());
            ps.setLong(8, p.getHargaTotal());
            ps.setInt(9, p.getSeller().getId());
            ps.setInt(10, p.getBuyer().getId());
            ps.setString(11, p.getProduk().getKodeProduk());
            ps.executeUpdate();
        }
    }

    // Baris pembatalan ikut terhapus (ON DELETE CASCADE)
    public void delete(String noSpk) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM penjualan WHERE no_spk = ?")) {
            ps.setString(1, noSpk);
            ps.executeUpdate();
        }
    }

    // Mencatat pembatalan; transaksi asli tetap tersimpan sebagai riwayat
    public void batalkan(String noSpk, String alasan, long bookingFee, long pengembalian)
            throws SQLException {
        String sql = "INSERT INTO pembatalan (no_spk, tanggal, alasan, booking_fee, pengembalian) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection(); // Mengambil koneksi ke database
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noSpk);
            ps.setString(2, LocalDate.now().toString());
            ps.setString(3, alasan);
            ps.setLong(4, bookingFee);
            ps.setLong(5, pengembalian);
            ps.executeUpdate();
        }
    }

    // Membuat nomor SPK unik, format SPK-yyyyMMdd-NNN
    public String generateNoSpk() throws SQLException {
        String prefix = "SPK-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM penjualan WHERE no_spk = ?")) {
            for (int i = 0; i < 50; i++) {
                String kandidat = prefix + String.format("%03d", (int) (Math.random() * 1000));
                ps.setString(1, kandidat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return kandidat;
                }
            }
        }
        throw new SQLException("Gagal membuat nomor SPK unik, coba lagi.");
    }
}
