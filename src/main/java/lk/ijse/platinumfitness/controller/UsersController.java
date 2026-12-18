
package lk.ijse.platinumfitness.controller;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyStringWrapper;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.UserTbl;

public class UsersController {

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private ComboBox<String> roleComboBox;
    @FXML private ComboBox<String> statusComboBox;

    @FXML private TableView<UserTbl> userTable;

    @FXML private TableColumn<UserTbl, String> colUserId;
    @FXML private TableColumn<UserTbl, String> colFullName;
    @FXML private TableColumn<UserTbl, String> colUsername;
    @FXML private TableColumn<UserTbl, String> colRole;
    @FXML private TableColumn<UserTbl, String> colStatus;

    private final ObservableList<UserTbl> userList =
            FXCollections.observableArrayList();

    private final Map<String, Integer> roleMap = new HashMap<>();

    private int selectedUserId = -1;

    @FXML
    public void initialize() {

        colUserId.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getUserId())));

        colFullName.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getFullName()));

        colUsername.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getUsername()));

        colRole.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getRoleName()));

        colStatus.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus()));

        statusComboBox.setItems(
                FXCollections.observableArrayList("Active", "Inactive"));

        loadRoles();
        loadUsers();

        userTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedUserId = newValue.getUserId();

                        fullNameField.setText(newValue.getFullName());
                        usernameField.setText(newValue.getUsername());
                        roleComboBox.setValue(newValue.getRoleName());
                        statusComboBox.setValue(newValue.getStatus());
                        passwordField.clear();
                    }
                });
    }

    private void loadRoles() {

        roleMap.clear();
        roleComboBox.getItems().clear();

        String sql = "SELECT role_id, role_name FROM roles ORDER BY role_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String roleName = rs.getString("role_name");

                roleMap.put(roleName, rs.getInt("role_id"));
                roleComboBox.getItems().add(roleName);
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Error", "Could not load roles.");
            e.printStackTrace();
        }
    }

    private void loadUsers() {

        userList.clear();

        String sql = "SELECT u.user_id, u.role_id, u.username, "
                + "u.full_name, r.role_name, u.is_active "
                + "FROM users u "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "ORDER BY u.user_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                String status = rs.getInt("is_active") == 1
                        ? "Active" : "Inactive";

                UserTbl user = new UserTbl(
                        rs.getInt("user_id"),
                        rs.getInt("role_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role_name"),
                        status
                );

                userList.add(user);
            }

            userTable.setItems(userList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Error", "Could not load users.");
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddUserBtn() {

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();
        String status = statusComboBox.getValue();

        if (fullName.isEmpty() || username.isEmpty()
                || password.isEmpty() || role == null || status == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation", "Please fill all fields.");
            return;
        }

        String sql = "INSERT INTO users "
                + "(role_id, username, password_hash, full_name, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, roleMap.get(role));
            pst.setString(2, username);
            pst.setString(3, hashPassword(password));
            pst.setString(4, fullName);
            pst.setInt(5, status.equals("Active") ? 1 : 0);

            pst.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Success", "User added successfully!");

            clickClearBtn();
            loadUsers();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                showAlert(Alert.AlertType.WARNING,
                        "Duplicate", "This username already exists.");
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Error", "Could not add user.");
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void clickUpdateUserBtn() {

        if (selectedUserId == -1) {
            showAlert(Alert.AlertType.WARNING,
                    "Warning", "Please select a user first.");
            return;
        }

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();
        String status = statusComboBox.getValue();

        if (fullName.isEmpty() || username.isEmpty()
                || role == null || status == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation", "Please fill all required fields.");
            return;
        }

        String sql;

        if (password.isEmpty()) {
            sql = "UPDATE users SET role_id=?, username=?, "
                    + "full_name=?, is_active=? WHERE user_id=?";
        } else {
            sql = "UPDATE users SET role_id=?, username=?, "
                    + "password_hash=?, full_name=?, is_active=? "
                    + "WHERE user_id=?";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, roleMap.get(role));
            pst.setString(2, username);

            if (password.isEmpty()) {
                pst.setString(3, fullName);
                pst.setInt(4, status.equals("Active") ? 1 : 0);
                pst.setInt(5, selectedUserId);
            } else {
                pst.setString(3, hashPassword(password));
                pst.setString(4, fullName);
                pst.setInt(5, status.equals("Active") ? 1 : 0);
                pst.setInt(6, selectedUserId);
            }

            pst.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Success", "User updated successfully!");

            clickClearBtn();
            loadUsers();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                showAlert(Alert.AlertType.WARNING,
                        "Duplicate", "This username already exists.");
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Error", "Could not update user.");
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void clickDeleteUserBtn() {

        if (selectedUserId == -1) {
            showAlert(Alert.AlertType.WARNING,
                    "Warning", "Please select a user first.");
            return;
        }

        if (selectedUserId == 1) {
            showAlert(Alert.AlertType.WARNING,
                    "Protected Account",
                    "The System Admin account cannot be deleted.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete this user?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM users WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, selectedUserId);
            pst.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Success", "User deleted successfully!");

            clickClearBtn();
            loadUsers();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Error", "Could not delete user. "
                    + "This user may be linked to other records.");
            e.printStackTrace();
        }
    }

    @FXML
    private void clickClearBtn() {

        fullNameField.clear();
        usernameField.clear();
        passwordField.clear();

        roleComboBox.setValue(null);
        statusComboBox.setValue(null);

        userTable.getSelectionModel().clearSelection();
        selectedUserId = -1;
    }

    @FXML
    private void clickRefreshBtn() {
        loadRoles();
        loadUsers();
        clickClearBtn();
    }

    private String hashPassword(String password) {

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            int iterations = 120000;

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + iterations + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed.", e);
        }
    }

    private void showAlert(Alert.AlertType type,
            String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
