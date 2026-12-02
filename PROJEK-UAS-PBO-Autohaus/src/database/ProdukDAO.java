package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Produk;

public class ProdukDAO {

    public List<Produk> getAll() throws SQLException { // Mengambil semua data produk dari database
        String sql = "SELECT kode_produk, model_tipe, warna, no_mesin, no_rangka, harga "
                   + "FROM produk ORDER BY kode_produk";
        List<Produk> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Produk(rs.getString("kode_produk"), rs.getString("model_tipe"),
                        rs.getString("warna"), rs.getString("no_mesin"),
                        rs.getString("no_rangka"), rs.getLong("harga")));
            }
        }
        return list;
    }

    public void insert(Produk p) throws SQLException { // Menambahkan data produk baru ke database
        String sql = "INSERT INTO produk (kode_produk, model_tipe, warna, no_mesin, no_rangka, harga) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKodeProduk());
            ps.setString(2, p.getModelTipe());
            ps.setString(3, p.getWarna());
            ps.setString(4, p.getNoMesin());
            ps.setString(5, p.getNoRangka());
            ps.setLong(6, p.getHarga());
            ps.executeUpdate();
        }
    }

    // Kode produk adalah primary key sehingga dipakai sebagai kunci pencarian dan tidak diubah
    public void update(Produk p) throws SQLException {
        String sql = "UPDATE produk SET model_tipe = ?, warna = ?, no_mesin = ?, no_rangka = ?, harga = ? "
                   + "WHERE kode_produk = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getModelTipe());
            ps.setString(2, p.getWarna());
            ps.setString(3, p.getNoMesin());
            ps.setString(4, p.getNoRangka());
            ps.setLong(5, p.getHarga());
            ps.setString(6, p.getKodeProduk());
            ps.executeUpdate();
        }
    }

    public void delete(String kodeProduk) throws SQLException { // Menghapus data produk dari database
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM produk WHERE kode_produk = ?")) {
            ps.setString(1, kodeProduk);
            ps.executeUpdate();
        }
    }
}
