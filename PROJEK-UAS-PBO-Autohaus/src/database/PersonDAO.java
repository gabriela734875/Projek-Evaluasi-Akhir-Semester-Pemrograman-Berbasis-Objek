package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Person;

// Operasi pada tabel person (induk dari seller dan buyer).
// Semua method memakai Connection milik pemanggil agar bisa berada dalam satu transaksi.
public class PersonDAO {

    public static int insertPerson(Connection conn, Person p) throws SQLException {
        String sql = "INSERT INTO person (nama, alamat, no_telpn, email) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoTelpn());
            ps.setString(4, p.getEmail());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static void updatePerson(Connection conn, Person p) throws SQLException { // Memperbarui data person yang sudah ada di database
        String sql = "UPDATE person SET nama = ?, alamat = ?, no_telpn = ?, email = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoTelpn());
            ps.setString(4, p.getEmail());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    // Menghapus person; baris seller/buyer ikut terhapus (ON DELETE CASCADE)
    public static void deletePerson(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM person WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
