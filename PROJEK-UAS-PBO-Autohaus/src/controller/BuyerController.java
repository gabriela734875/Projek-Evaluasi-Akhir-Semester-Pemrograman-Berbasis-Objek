package controller;

import java.sql.SQLException;
import database.BuyerDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Buyer;

public class BuyerController {
    @FXML private TextField txtNoKtp, txtNama, txtPekerjaan, txtAlamat, txtTelp,
                            txtTglLahir, txtAlamatKantor, txtEmail;
    @FXML private TableView<Buyer> tableBuyer;
    @FXML private TableColumn<Buyer, String> colNoKtp, colNama, colPekerjaan, colAlamat,
                                             colTelp, colTglLahir, colAlamatKantor, colEmail;

    private final BuyerDAO dao = new BuyerDAO();

    @FXML
    public void initialize() {
        colNoKtp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoKTP()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colPekerjaan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPekerjaan()));
        colAlamat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlamat()));
        colTelp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoTelpn()));
        colTglLahir.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTanggalLahir()));
        colAlamatKantor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlamatKantor()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        tableBuyer.getSelectionModel().selectedItemProperty().addListener((obs, lama, b) -> {
            if (b != null) {
                txtNoKtp.setText(b.getNoKTP());
                txtNama.setText(b.getNama());
                txtPekerjaan.setText(b.getPekerjaan());
                txtAlamat.setText(b.getAlamat());
                txtTelp.setText(b.getNoTelpn());
                txtTglLahir.setText(b.getTanggalLahir());
                txtAlamatKantor.setText(b.getAlamatKantor());
                txtEmail.setText(b.getEmail());
            }
        });
        muatData();
    }

    @FXML
    private void handleSimpan() {
        Buyer b = bacaForm();
        if (b == null) return;
        try {
            dao.insert(b);
            muatData();
            handleBersih();
            AlertHelper.info("Buyer berhasil disimpan.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleUbah() {
        Buyer terpilih = tableBuyer.getSelectionModel().getSelectedItem();
        if (terpilih == null) { AlertHelper.error("Pilih buyer pada tabel terlebih dahulu."); return; }
        Buyer b = bacaForm();
        if (b == null) return;
        b.setId(terpilih.getId());
        try {
            dao.update(b);
            muatData();
            handleBersih();
            AlertHelper.info("Buyer berhasil diubah.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleHapus() {
        Buyer terpilih = tableBuyer.getSelectionModel().getSelectedItem();
        if (terpilih == null) { AlertHelper.error("Pilih buyer pada tabel terlebih dahulu."); return; }
        if (!AlertHelper.confirm("Hapus buyer " + terpilih.getNama() + "?")) return;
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
        txtNoKtp.clear(); txtNama.clear(); txtPekerjaan.clear(); txtAlamat.clear();
        txtTelp.clear(); txtTglLahir.clear(); txtAlamatKantor.clear(); txtEmail.clear();
        tableBuyer.getSelectionModel().clearSelection();
    }

    private Buyer bacaForm() {
        String ktp = txtNoKtp.getText().trim();
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        if (ktp.isEmpty() || nama.isEmpty()) {
            AlertHelper.error("No. KTP dan Nama wajib diisi.");
            return null;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            AlertHelper.error("Format email tidak valid.");
            return null;
        }
        return new Buyer(nama, txtAlamat.getText().trim(), txtTelp.getText().trim(), email,
                ktp, txtPekerjaan.getText().trim(), txtTglLahir.getText().trim(),
                txtAlamatKantor.getText().trim());
    }

    private void muatData() {
        try {
            tableBuyer.setItems(FXCollections.observableArrayList(dao.getAll()));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }
}
