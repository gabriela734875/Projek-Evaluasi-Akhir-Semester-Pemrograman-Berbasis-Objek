package controller;

import java.sql.SQLException;
import database.ProdukDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Produk;

public class ProdukController {
    @FXML private TextField txtKode, txtModel, txtWarna, txtNoMesin, txtNoRangka, txtHarga;
    @FXML private TableView<Produk> tableProduk;
    @FXML private TableColumn<Produk, String> colKode, colModel, colWarna, colNoMesin, colNoRangka, colHarga;

    private final ProdukDAO dao = new ProdukDAO();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKodeProduk()));
        colModel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelTipe()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colNoMesin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoMesin()));
        colNoRangka.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoRangka()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty("Rp " + AlertHelper.rupiah(d.getValue().getHarga())));

        tableProduk.getSelectionModel().selectedItemProperty().addListener((obs, lama, p) -> {
            if (p != null) {
                txtKode.setText(p.getKodeProduk());
                txtKode.setDisable(true); // kode = primary key, tidak boleh diubah
                txtModel.setText(p.getModelTipe());
                txtWarna.setText(p.getWarna());
                txtNoMesin.setText(p.getNoMesin());
                txtNoRangka.setText(p.getNoRangka());
                txtHarga.setText(String.valueOf(p.getHarga()));
            }
        });
        muatData();
    }

    @FXML
    private void handleSimpan() {
        Produk p = bacaForm();
        if (p == null) return;
        try {
            dao.insert(p);
            muatData();
            handleBersih();
            AlertHelper.info("Produk berhasil disimpan.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleUbah() {
        if (tableProduk.getSelectionModel().getSelectedItem() == null) {
            AlertHelper.error("Pilih produk pada tabel terlebih dahulu.");
            return;
        }
        Produk p = bacaForm();
        if (p == null) return;
        try {
            dao.update(p);
            muatData();
            handleBersih();
            AlertHelper.info("Produk berhasil diubah.");
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleHapus() {
        Produk terpilih = tableProduk.getSelectionModel().getSelectedItem();
        if (terpilih == null) { AlertHelper.error("Pilih produk pada tabel terlebih dahulu."); return; }
        if (!AlertHelper.confirm("Hapus produk " + terpilih.getKodeProduk() + "?")) return;
        try {
            dao.delete(terpilih.getKodeProduk());
            muatData();
            handleBersih();
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleBersih() {
        txtKode.clear(); txtModel.clear(); txtWarna.clear();
        txtNoMesin.clear(); txtNoRangka.clear(); txtHarga.clear();
        txtKode.setDisable(false);
        tableProduk.getSelectionModel().clearSelection();
    }

    private Produk bacaForm() {
        String kode = txtKode.getText().trim();
        String model = txtModel.getText().trim();
        if (kode.isEmpty() || model.isEmpty()) {
            AlertHelper.error("Kode produk dan Model/Tipe wajib diisi.");
            return null;
        }
        long harga;
        try {
            harga = Long.parseLong(txtHarga.getText().trim());
        } catch (NumberFormatException e) {
            AlertHelper.error("Harga harus berupa angka (tanpa titik atau koma).");
            return null;
        }
        if (harga < 0) {
            AlertHelper.error("Harga tidak boleh negatif.");
            return null;
        }
        return new Produk(kode, model, txtWarna.getText().trim(), txtNoMesin.getText().trim(),
                txtNoRangka.getText().trim(), harga);
    }

    private void muatData() {
        try {
            tableProduk.setItems(FXCollections.observableArrayList(dao.getAll()));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }
}
