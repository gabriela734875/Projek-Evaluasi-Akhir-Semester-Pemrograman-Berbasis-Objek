package controller;

import java.sql.SQLException;
import database.SellerDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Seller;
import util.PasswordUtil;

public class SellerController {
    @FXML private TextField txtIdSeller, txtNama, txtAlamat, txtTelp, txtEmail, txtJabatan, txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TableView<Seller> tableSeller;
    @FXML private TableColumn<Seller, String> colIdSeller, colNama, colUsername, colJabatan, colAlamat, colTelp, colEmail;

    private final SellerDAO dao = new SellerDAO();

    @FXML
    public void initialize() {
        colIdSeller.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdSeller()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colJabatan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJabatan()));
        colAlamat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlamat()));
        colTelp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoTelpn()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        // Klik baris -> isi form
        tableSeller.getSelectionModel().selectedItemProperty().addListener((obs, lama, s) -> {
            if (s != null) {
                txtIdSeller.setText(s.getIdSeller());
                txtNama.setText(s.getNama());
                txtAlamat.setText(s.getAlamat());
                txtTelp.setText(s.getNoTelpn());
                txtEmail.setText(s.getEmail());
                txtJabatan.setText(s.getJabatan());
                txtUsername.setText(s.getUsername());
                txtPassword.clear(); // hash tidak pernah ditampilkan
            }
        });
        muatData();
    }

    @FXML
    private void handleSimpan() {
        Seller s = bacaForm(null);
        if (s == null) return;
        try {
            dao.insert(s);
            muatData();
            handleBersih();
            AlertHelper.info("Seller berhasil disimpan.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleUbah() {
        Seller terpilih = tableSeller.getSelectionModel().getSelectedItem();
        if (terpilih == null) { AlertHelper.error("Pilih seller pada tabel terlebih dahulu."); return; }
        Seller s = bacaForm(terpilih);
        if (s == null) return;
        s.setId(terpilih.getId());
        try {
            dao.update(s);
            muatData();
            handleBersih();
            AlertHelper.info("Seller berhasil diubah.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleHapus() {
        Seller terpilih = tableSeller.getSelectionModel().getSelectedItem();
        if (terpilih == null) { AlertHelper.error("Pilih seller pada tabel terlebih dahulu."); return; }
        Seller login = Session.getSeller();
        if (login != null && login.getId() == terpilih.getId()) {
            AlertHelper.error("Akun yang sedang login tidak dapat dihapus.");
            return;
        }
        if (!AlertHelper.confirm("Hapus seller " + terpilih.getNama() + "?")) return;
        try {
            dao.delete(terpilih.getId());
            muatData();
            handleBersih();
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleBersih() {
        txtIdSeller.clear(); txtNama.clear(); txtAlamat.clear();
        txtTelp.clear(); txtEmail.clear(); txtJabatan.clear();
        txtUsername.clear(); txtPassword.clear();
        tableSeller.getSelectionModel().clearSelection();
    }

    // 'lama' = seller yang sedang diubah (null untuk seller baru)
    private Seller bacaForm(Seller lama) {
        String id = txtIdSeller.getText().trim();
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String username = txtUsername.getText().trim();
        String passwordBaru = txtPassword.getText();
        if (id.isEmpty() || nama.isEmpty()) {
            AlertHelper.error("ID Seller dan Nama wajib diisi.");
            return null;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            AlertHelper.error("Format email tidak valid.");
            return null;
        }
        if (username.length() < 3 || username.contains(" ")) {
            AlertHelper.error("Username minimal 3 karakter dan tidak boleh mengandung spasi.");
            return null;
        }

        String hash;
        if (passwordBaru.isEmpty()) {
            if (lama == null) {
                AlertHelper.error("Password wajib diisi untuk seller baru.");
                return null;
            }
            hash = lama.getPassword(); // password tidak diubah, pakai hash yang lama
        } else {
            if (passwordBaru.length() < 6 || passwordBaru.length() > 50) {
                AlertHelper.error("Password harus 6 sampai 50 karakter.");
                return null;
            }
            hash = PasswordUtil.hash(passwordBaru); // simpan hash BCrypt, bukan teks asli
        }
        return new Seller(nama, txtAlamat.getText().trim(), txtTelp.getText().trim(), email,
                id, txtJabatan.getText().trim(), username, hash);
    }

    private void muatData() {
        try {
            tableSeller.setItems(FXCollections.observableArrayList(dao.getAll()));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }
}
