
package lk.ijse.platinumfitness.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;
import java.util.ResourceBundle;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.platinumfitness.PlatinumFitness;
import lk.ijse.platinumfitness.db.DBConnection;

public class LoginController implements Initializable {

    @FXML
    private Button loginbtn;

    @FXML
    private PasswordField passwordinput;

    @FXML
    private TextField usernameinput;

    @FXML
    private javafx.scene.layout.BorderPane borderpane;

    @FXML
    void clickLoginbtn(ActionEvent event) throws IOException {

        String username = usernameinput.getText().trim();
        String password = passwordinput.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please enter username and password.");
            return;
        }

        String sql = "SELECT password_hash, is_active "
                + "FROM users WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showAlert("Database connection failed.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, username);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {

                        String storedHash = rs.getString("password_hash");
                        int isActive = rs.getInt("is_active");

                        if (isActive != 1) {
                            showAlert("This account is inactive.");
                            return;
                        }

                        if (verifyPassword(password, storedHash)) {

                            Parent layoutfxml =
                                    PlatinumFitness.loadFxml("Layout");

                            Stage stage = (Stage) loginbtn
                                    .getScene().getWindow();

                            Scene scene = new Scene(layoutfxml);

                            stage.setScene(scene);
                            stage.setMaximized(true);
                            stage.show();

                        } else {
                            showAlert("Invalid Username or Password.");
                        }

                    } else {
                        showAlert("Invalid Username or Password.");
                    }
                }
            }

        } catch (Exception e) {
            showAlert("Login failed. Please check database connection.");
            e.printStackTrace();
        }
    }

    private boolean verifyPassword(String password, String storedHash)
            throws Exception {

        if (storedHash == null || !storedHash.startsWith("PBKDF2$")) {
            return false;
        }

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] actualHash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return java.security.MessageDigest.isEqual(
                expectedHash, actualHash);
    }

    private void showAlert(String message) {
        new Alert(
                Alert.AlertType.WARNING,
                message
        ).showAndWait();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
}
