package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import model.Seller;
import view.Main;

public class DashboardController {
    @FXML private TabPane tabPane;
    @FXML private Label lblUser;

    @FXML
    public void initialize() {
        Seller login = Session.getSeller();
        lblUser.setText("Hi, " + (login != null ? login.getNama() : "-"));
        tabPane.getSelectionModel().selectFirst();
    }

    @FXML private void handleDashboard() {
        if (!tabPane.getTabs().isEmpty()) tabPane.getSelectionModel().selectFirst();
    }

    @FXML private void handleKelolaSeller()    { bukaTab("/resources/seller_view.fxml", "Kelola Seller"); }
    @FXML private void handleKelolaBuyer()     { bukaTab("/resources/buyer_view.fxml", "Kelola Buyer"); }
    @FXML private void handleKelolaProduk()    { bukaTab("/resources/produk_view.fxml", "Kelola Produk"); }
    @FXML private void handleKelolaPenjualan() { bukaTab("/resources/penjualan_view.fxml", "Kelola Penjualan"); }

    @FXML
    private void handleLogout() {
        if (AlertHelper.confirm("Logout dari aplikasi?")) {
            Session.clear();
            Main.tampilkanLogin((Stage) tabPane.getScene().getWindow());
        }
    }

    // Membuka tab baru, atau berpindah ke tab yang sudah terbuka
    private void bukaTab(String fxmlPath, String judul) {
        for (Tab tab : tabPane.getTabs()) {
            if (judul.equals(tab.getText())) {
                tabPane.getSelectionModel().select(tab);
                return;
            }
        }
        var url = getClass().getResource(fxmlPath);
        if (url == null) {
            AlertHelper.error("File FXML tidak ditemukan: " + fxmlPath);
            return;
        }
        try {
            Node isi = new FXMLLoader(url).load();
            Tab tab = new Tab(judul, isi);
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.error("Gagal membuka " + judul + ": " + e.getMessage());
        }
    }
}
