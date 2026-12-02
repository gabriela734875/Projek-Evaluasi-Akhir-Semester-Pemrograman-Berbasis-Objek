package controller;

import java.sql.SQLException;
import database.SellerDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Seller;
import util.PasswordUtil;
import view.Main;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final SellerDAO dao = new SellerDAO();

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            Seller seller = dao.findByUsername(username);
            // Password yang diketik dicocokkan dengan hash BCrypt di database
            if (seller != null && PasswordUtil.verify(password, seller.getPassword())) {
                Session.setSeller(seller);
                Main.tampilkanDashboard((Stage) txtUsername.getScene().getWindow());
            } else {
                lblError.setText("Username atau password salah.");
                txtPassword.clear();
            }
        } catch (SQLException e) {
            lblError.setText(AlertHelper.pesanDb(e));
        }
    }
}
