package controller;

import java.sql.SQLException;
import java.util.Locale;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;

// Kumpulan dialog dan format yang dipakai semua controller
public class AlertHelper {

    public static void info(String pesan) {
        tampil(Alert.AlertType.INFORMATION, "Informasi", pesan);
    }

    public static void error(String pesan) {
        tampil(Alert.AlertType.ERROR, "Terjadi Kesalahan", pesan);
    }

    public static boolean confirm(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    // Menampilkan teks panjang (misalnya SPK) dengan font monospasi
    public static void teks(String judul, String isi) {
        TextArea area = new TextArea(isi);
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 12px;");
        area.setPrefColumnCount(62);
        area.setPrefRowCount(24);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(area);
        alert.setResizable(true);
        alert.showAndWait();
    }

    // Mengubah SQLException menjadi pesan yang mudah dipahami
    public static String pesanDb(SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) return "Data sudah ada (kode, nomor, atau username yang sama sudah terdaftar).";
        if ("23503".equals(state)) return "Data tidak dapat dihapus/diubah karena masih dipakai data lain (misalnya penjualan).";
        if ("23502".equals(state)) return "Ada kolom wajib yang belum diisi.";
        if (state != null && state.startsWith("08")) return "Tidak dapat terhubung ke database. Periksa PostgreSQLConnection.java dan pastikan PostgreSQL berjalan.";
        return "Kesalahan database: " + e.getMessage();
    }

    public static String rupiah(long nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "%,d", nilai);
    }

    private static void tampil(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
