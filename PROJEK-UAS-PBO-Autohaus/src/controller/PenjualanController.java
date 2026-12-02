package controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import database.BuyerDAO;
import database.PenjualanDAO;
import database.ProdukDAO;
import database.SellerDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import model.Buyer;
import model.Penjualan;
import model.Produk;
import model.Seller;

public class PenjualanController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String ALASAN_CUSTOMER = "Customer membatalkan sepihak (booking fee kembali 50%)";
    private static final String ALASAN_KREDIT = "Kredit ditolak atau unit tidak tersedia (booking fee kembali 100%)";

    @FXML private ComboBox<Seller> cbSeller;
    @FXML private ComboBox<Buyer> cbBuyer;
    @FXML private ComboBox<Produk> cbProduk;
    @FXML private ComboBox<String> cbMetode;
    @FXML private ComboBox<String> cbPenyedia;
    @FXML private TextField txtJumlah, txtDiskon, txtBooking;
    @FXML private Label lblRiwayat, lblTotal;
    @FXML private TableView<Penjualan> tablePenjualan;
    @FXML private TableColumn<Penjualan, String> colSpk, colTanggal, colSeller, colBuyer, colProduk,
                                                 colJumlah, colMetode, colTotal, colStatus;

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();
    private final SellerDAO sellerDAO = new SellerDAO();
    private final BuyerDAO buyerDAO = new BuyerDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();

    @FXML
    public void initialize() {
        cbMetode.setItems(FXCollections.observableArrayList(
                "Transfer", "Kartu debit/kredit", "Kredit Bank", "Kredit Leasing"));
        cbMetode.getSelectionModel().selectFirst();
        cbPenyedia.setDisable(true);
        txtJumlah.setText("1");
        txtDiskon.setText("0");
        txtBooking.setText("0");

        // Penyedia kredit hanya aktif untuk metode kredit
        cbMetode.valueProperty().addListener((obs, lama, metode) -> aturPenyedia(metode));

        // Ringkasan total diperbarui otomatis
        txtJumlah.textProperty().addListener((obs, a, b) -> perbaruiTotal());
        txtDiskon.textProperty().addListener((obs, a, b) -> perbaruiTotal());
        txtBooking.textProperty().addListener((obs, a, b) -> perbaruiTotal());
        cbProduk.valueProperty().addListener((obs, a, b) -> perbaruiTotal());
        cbBuyer.valueProperty().addListener((obs, a, b) -> perbaruiRiwayat());

        colSpk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoSPK()));
        colTanggal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTanggal()));
        colSeller.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSeller().getNama()));
        colBuyer.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBuyer().getNama()));
        colProduk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduk().getModelTipe()));
        colJumlah.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getJumlahUnit())));
        colMetode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty("Rp " + AlertHelper.rupiah(d.getValue().hitungTotal())));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isDibatalkan() ? "BATAL" : "AKTIF"));

        muatPilihan();
        muatTabel();
        perbaruiTotal();
    }

    // ---------- Aksi tombol ----------

    @FXML
    private void handleSimpan() {
        Seller seller = cbSeller.getValue();
        Buyer buyer = cbBuyer.getValue();
        Produk produk = cbProduk.getValue();
        if (seller == null || buyer == null || produk == null) {
            AlertHelper.error("Pilih seller, buyer, dan produk terlebih dahulu.");
            return;
        }

        String metode = cbMetode.getValue();
        String leasing = "-";
        if (metode.startsWith("Kredit")) {
            String nama = cbPenyedia.getEditor().getText().trim();
            if (nama.isEmpty()) {
                AlertHelper.error("Isi nama bank/leasing untuk pembayaran kredit.");
                return;
            }
            leasing = (metode.equals("Kredit Bank") ? "Bank: " : "Leasing: ") + nama;
        }

        try {
            int jumlah = bacaJumlah();
            double diskon = bacaDiskon();
            long booking = bacaBooking();

            Penjualan pj = new Penjualan(penjualanDAO.generateNoSpk(),
                    LocalDate.now().format(DATE_FORMAT), jumlah, diskon, leasing, metode,
                    booking, produk.getHarga(), seller, buyer, produk);
            pj.hitungTotal(); // memastikan tidak terjadi overflow sebelum disimpan

            penjualanDAO.insert(pj);
            muatTabel();
            perbaruiRiwayat();
            AlertHelper.teks("Surat Pemesanan Kendaraan", susunSpk(pj));
        } catch (NumberFormatException e) {
            AlertHelper.error("Jumlah unit, diskon, dan booking fee harus berupa angka.");
        } catch (ArithmeticException e) {
            AlertHelper.error("Nilai transaksi terlalu besar.");
        } catch (IllegalArgumentException e) {
            AlertHelper.error(e.getMessage());
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleCetak() {
        Penjualan pj = tablePenjualan.getSelectionModel().getSelectedItem();
        if (pj == null) { AlertHelper.error("Pilih penjualan pada tabel terlebih dahulu."); return; }
        AlertHelper.teks("Surat Pemesanan Kendaraan", susunSpk(pj));
    }

    @FXML
    private void handleBatalkan() {
        Penjualan pj = tablePenjualan.getSelectionModel().getSelectedItem();
        if (pj == null) { AlertHelper.error("Pilih penjualan pada tabel terlebih dahulu."); return; }
        if (pj.isDibatalkan()) { AlertHelper.error("Transaksi ini sudah dibatalkan."); return; }

        ChoiceDialog<String> pilihan = new ChoiceDialog<>(ALASAN_CUSTOMER, ALASAN_CUSTOMER, ALASAN_KREDIT);
        pilihan.setTitle("Pembatalan Transaksi");
        pilihan.setHeaderText("Batalkan " + pj.getNoSPK());
        pilihan.setContentText("Alasan:");
        Optional<String> kategori = pilihan.showAndWait();
        if (kategori.isEmpty()) return;

        TextInputDialog uraian = new TextInputDialog();
        uraian.setTitle("Pembatalan Transaksi");
        uraian.setHeaderText("Jelaskan alasan pembatalan");
        uraian.setContentText("Penjelasan:");
        Optional<String> penjelasan = uraian.showAndWait();
        if (penjelasan.isEmpty() || penjelasan.get().trim().isEmpty()) {
            AlertHelper.error("Penjelasan pembatalan wajib diisi.");
            return;
        }

        boolean sepihak = kategori.get().equals(ALASAN_CUSTOMER);
        String alasan = (sepihak ? "Pembatalan sepihak oleh customer" : "Kredit ditolak atau unit tidak tersedia")
                + " - " + penjelasan.get().trim();
        long pengembalian = pj.hitungPengembalianBookingFee(sepihak ? 50.0 : 100.0);
        try {
            penjualanDAO.batalkan(pj.getNoSPK(), alasan, pj.getBookingFee(), pengembalian);
            muatTabel();
            perbaruiRiwayat();
            AlertHelper.info("Transaksi " + pj.getNoSPK() + " dicatat batal.\n"
                    + "Estimasi booking fee dikembalikan: Rp " + AlertHelper.rupiah(pengembalian));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleHapus() {
        Penjualan pj = tablePenjualan.getSelectionModel().getSelectedItem();
        if (pj == null) { AlertHelper.error("Pilih penjualan pada tabel terlebih dahulu."); return; }
        if (!AlertHelper.confirm("Hapus permanen penjualan " + pj.getNoSPK() + "?")) return;
        try {
            penjualanDAO.delete(pj.getNoSPK());
            muatTabel();
            perbaruiRiwayat();
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    @FXML
    private void handleBersih() {
        cbSeller.getSelectionModel().clearSelection();
        cbBuyer.getSelectionModel().clearSelection();
        cbProduk.getSelectionModel().clearSelection();
        cbMetode.getSelectionModel().selectFirst();
        txtJumlah.setText("1");
        txtDiskon.setText("0");
        txtBooking.setText("0");
        tablePenjualan.getSelectionModel().clearSelection();
    }

    // Memuat ulang pilihan seller/buyer/produk (jika data baru ditambah di tab lain)
    @FXML
    private void handleMuatUlang() {
        muatPilihan();
        muatTabel();
    }

    // ---------- Pembantu ----------

    private void aturPenyedia(String metode) {
        cbPenyedia.getEditor().clear();
        cbPenyedia.getSelectionModel().clearSelection();
        if ("Kredit Bank".equals(metode)) {
            cbPenyedia.setItems(FXCollections.observableArrayList("BCA", "Bank Mandiri", "BRI"));
            cbPenyedia.setDisable(false);
        } else if ("Kredit Leasing".equals(metode)) {
            cbPenyedia.setItems(FXCollections.observableArrayList("Adira Finance", "FIFGROUP", "WOM Finance"));
            cbPenyedia.setDisable(false);
        } else {
            cbPenyedia.setItems(FXCollections.observableArrayList());
            cbPenyedia.setDisable(true);
        }
    }

    private int bacaJumlah() {
        int jumlah = Integer.parseInt(txtJumlah.getText().trim());
        if (jumlah < 1 || jumlah > 100) throw new IllegalArgumentException("Jumlah unit harus 1 sampai 100.");
        return jumlah;
    }

    private double bacaDiskon() {
        double diskon = Double.parseDouble(txtDiskon.getText().trim().replace(',', '.'));
        if (!Double.isFinite(diskon) || diskon < 0 || diskon > 100)
            throw new IllegalArgumentException("Diskon harus 0 sampai 100 persen.");
        return diskon;
    }

    private long bacaBooking() {
        long booking = Long.parseLong(txtBooking.getText().trim());
        if (booking < 0) throw new IllegalArgumentException("Booking fee tidak boleh negatif.");
        return booking;
    }

    private void perbaruiTotal() {
        Produk produk = cbProduk.getValue();
        if (produk == null) { lblTotal.setText("Total: -"); return; }
        try {
            Penjualan sementara = new Penjualan("", "", bacaJumlah(), bacaDiskon(), "-", "",
                    bacaBooking(), produk.getHarga());
            long total = sementara.hitungTotal();
            long sisa = Math.max(0, total - sementara.getBookingFee());
            lblTotal.setText("Total: Rp " + AlertHelper.rupiah(total)
                    + "   |   Sisa pembayaran: Rp " + AlertHelper.rupiah(sisa));
        } catch (RuntimeException e) {
            lblTotal.setText("Total: -");
        }
    }

    private void perbaruiRiwayat() {
        Buyer buyer = cbBuyer.getValue();
        if (buyer == null) { lblRiwayat.setText("Riwayat transaksi aktif: -"); return; }
        try {
            lblRiwayat.setText("Riwayat transaksi aktif: " + buyerDAO.countRiwayat(buyer.getId()) + " kali");
        } catch (SQLException e) {
            lblRiwayat.setText("Riwayat transaksi aktif: -");
        }
    }

    private void muatPilihan() {
        try {
            cbSeller.setItems(FXCollections.observableArrayList(sellerDAO.getAll()));
            cbBuyer.setItems(FXCollections.observableArrayList(buyerDAO.getAll()));
            cbProduk.setItems(FXCollections.observableArrayList(produkDAO.getAll()));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    private void muatTabel() {
        try {
            tablePenjualan.setItems(FXCollections.observableArrayList(penjualanDAO.getAll()));
        } catch (SQLException e) {
            AlertHelper.error(AlertHelper.pesanDb(e));
        }
    }

    // Menyusun teks Surat Pemesanan Kendaraan (SPK)
    private String susunSpk(Penjualan pj) {
        Seller seller = pj.getSeller();
        Buyer buyer = pj.getBuyer();
        Produk produk = pj.getProduk();
        long total = pj.hitungTotal();
        StringBuilder sb = new StringBuilder();
        sb.append("================ SURAT PEMESANAN KENDARAAN ================\n");
        sb.append(String.format("No. SPK          : %s%n", pj.getNoSPK()));
        sb.append(String.format("Tanggal          : %s%n", pj.getTanggal()));
        sb.append(String.format("Sales person     : %s (%s)%n", seller.getNama(), seller.getIdSeller()));
        sb.append(String.format("Nama pemesan     : %s%n", buyer.getNama()));
        sb.append(String.format("Pekerjaan        : %s%n", buyer.getPekerjaan()));
        sb.append(String.format("No. KTP          : %s%n", buyer.getNoKTP()));
        sb.append(String.format("Alamat           : %s%n", buyer.getAlamat()));
        sb.append(String.format("Telepon / email  : %s / %s%n", buyer.getNoTelpn(), buyer.getEmail()));
        sb.append(String.format("Jumlah unit      : %d%n", pj.getJumlahUnit()));
        sb.append(String.format("Model / warna    : %s / %s%n", produk.getModelTipe(), produk.getWarna()));
        sb.append(String.format("No. mesin/rangka : %s / %s%n", produk.getNoMesin(), produk.getNoRangka()));
        sb.append(String.format("Harga per unit   : Rp %s%n", AlertHelper.rupiah(pj.getHargaTotal())));
        sb.append(String.format("Diskon           : %s%%%n", pj.getDiscount()));
        sb.append(String.format("Total setelah diskon: Rp %s%n", AlertHelper.rupiah(total)));
        sb.append(String.format("Metode           : %s%n", pj.getMetodePembayaran()));
        if (pj.getMetodePembayaran().startsWith("Kredit")) {
            sb.append(String.format("Penyedia kredit  : %s%n", pj.getLeasing()));
        }
        sb.append(String.format("Booking fee      : Rp %s%n", AlertHelper.rupiah(pj.getBookingFee())));
        sb.append(String.format("Sisa pembayaran  : Rp %s%n",
                AlertHelper.rupiah(Math.max(0, total - pj.getBookingFee()))));
        sb.append(String.format("Status           : %s%n", pj.isDibatalkan() ? "BATAL" : "AKTIF"));
        sb.append("============================================================");
        return sb.toString();
    }
}
