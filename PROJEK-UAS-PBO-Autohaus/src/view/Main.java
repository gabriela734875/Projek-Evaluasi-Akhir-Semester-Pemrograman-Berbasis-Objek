package view;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        tampilkanLogin(stage);
        stage.show();
    }

    // Menampilkan halaman login
    public static void tampilkanLogin(Stage stage) {
        ganti(stage, "/resources/login_form.fxml", 500, 560, "Autohaus - Login Seller");
    }

    // Menampilkan dashboard utama setelah login berhasil
    public static void tampilkanDashboard(Stage stage) {
        ganti(stage, "/resources/main_window.fxml", 1280, 800, "Autohaus - Sistem Pemesanan Kendaraan");
    }

    private static void ganti(Stage stage, String fxmlPath, double lebar, double tinggi, String judul) {
        URL fxml = Main.class.getResource(fxmlPath);
        if (fxml == null) {
            throw new IllegalStateException("File " + fxmlPath + " tidak ditemukan di classpath");
        }
        try {
            Parent root = new FXMLLoader(fxml).load();
            Scene scene = new Scene(root, lebar, tinggi);
            URL css = Main.class.getResource("/resources/css/style.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
            stage.setTitle(judul);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat " + fxmlPath, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
