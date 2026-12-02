package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Seller;

public class SellerDAO { // Data Access Object untuk entitas Seller
    private static final String SELECT = // Query SQL untuk mengambil semua data seller beserta informasi terkait
        "SELECT p.id, p.nama, p.alamat, p.no_telpn, p.email, s.id_seller, s.jabatan, "
      + "s.username, s.password FROM person p JOIN seller s ON s.id = p.id ";

    public List<Seller> getAll() throws SQLException {
        String sql = SELECT + "ORDER BY s.id_seller";
        List<Seller> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // Mencari seller berdasarkan username (untuk login). Mengembalikan null jika tidak ada.
    public Seller findByUsername(String username) throws SQLException {
        String sql = SELECT + "WHERE s.username = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Seller map(ResultSet rs) throws SQLException {
        return new Seller(rs.getInt("id"), rs.getString("nama"), rs.getString("alamat"),
                rs.getString("no_telpn"), rs.getString("email"),
                rs.getString("id_seller"), rs.getString("jabatan"),
                rs.getString("username"), rs.getString("password"));
    }

    public void insert(Seller s) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = PersonDAO.insertPerson(conn, s);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO seller (id, id_seller, jabatan, username, password) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, s.getIdSeller());
                    ps.setString(3, s.getJabatan());
                    ps.setString(4, s.getUsername());
                    ps.setString(5, s.getPassword());
                    ps.executeUpdate();
                }
                conn.commit();
                s.setId(id);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Seller s) throws SQLException { // Memperbarui data seller yang sudah ada di database
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PersonDAO.updatePerson(conn, s); // Memanggil metode updatePerson untuk memperbarui data person
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE seller SET id_seller = ?, jabatan = ?, username = ?, password = ? WHERE id = ?")) {
                    ps.setString(1, s.getIdSeller());
                    ps.setString(2, s.getJabatan());
                    ps.setString(3, s.getUsername());
                    ps.setString(4, s.getPassword());
                    ps.setInt(5, s.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void delete(int id) throws SQLException { // Menghapus data seller dari database
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            PersonDAO.deletePerson(conn, id);
        }
    }
}
