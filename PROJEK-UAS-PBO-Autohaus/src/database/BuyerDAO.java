package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Buyer;

public class BuyerDAO { //  Data Access Object untuk entitas Buyer

    public List<Buyer> getAll() throws SQLException { // Mengambil semua data buyer dari database
        String sql = "SELECT p.id, p.nama, p.alamat, p.no_telpn, p.email, "
                   + "b.no_ktp, b.pekerjaan, b.tanggal_lahir, b.alamat_kantor "
                   + "FROM person p JOIN buyer b ON b.id = p.id ORDER BY p.nama";
        List<Buyer> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection(); // Mengambil koneksi ke database
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Buyer(rs.getInt("id"), rs.getString("nama"), rs.getString("alamat"),
                        rs.getString("no_telpn"), rs.getString("email"),
                        rs.getString("no_ktp"), rs.getString("pekerjaan"),
                        rs.getString("tanggal_lahir"), rs.getString("alamat_kantor")));
            }
        }
        return list;
    }

    public void insert(Buyer b) throws SQLException { // Menambahkan data buyer baru ke database
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = PersonDAO.insertPerson(conn, b); // Memanggil metode insertPerson untuk menambahkan data person dan mendapatkan ID baru
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO buyer (id, no_ktp, pekerjaan, tanggal_lahir, alamat_kantor) "
                      + "VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, b.getNoKTP());
                    ps.setString(3, b.getPekerjaan());
                    ps.setString(4, b.getTanggalLahir());
                    ps.setString(5, b.getAlamatKantor());
                    ps.executeUpdate();
                }
                conn.commit();
                b.setId(id);
            } catch (SQLException e) { // Jika terjadi kesalahan, rollback transaksi
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Buyer b) throws SQLException { // Memperbarui data buyer yang sudah ada di database
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PersonDAO.updatePerson(conn, b);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE buyer SET no_ktp = ?, pekerjaan = ?, tanggal_lahir = ?, alamat_kantor = ? "
                      + "WHERE id = ?")) {
                    ps.setString(1, b.getNoKTP());
                    ps.setString(2, b.getPekerjaan());
                    ps.setString(3, b.getTanggalLahir());
                    ps.setString(4, b.getAlamatKantor());
                    ps.setInt(5, b.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) { // Jika terjadi kesalahan, rollback transaksi
                conn.rollback();
                throw e;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            PersonDAO.deletePerson(conn, id);
        }
    }

    // Jumlah transaksi aktif (tidak dibatalkan) milik buyer
    public int countRiwayat(int buyerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM penjualan pj "
                   + "LEFT JOIN pembatalan pm ON pm.no_spk = pj.no_spk "
                   + "WHERE pj.buyer_id = ? AND pm.no_spk IS NULL";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buyerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
