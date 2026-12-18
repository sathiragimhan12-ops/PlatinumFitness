
package lk.ijse.platinumfitness.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.TrainerTbl;

public class TrainerController implements Initializable {

    @FXML
    private TextField trainerIdTextField;

    @FXML
    private TextField fullNameTextField;

    @FXML
    private TextField phoneTextField;

    @FXML
    private TextField addressTextField;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextField specializationTextField;

    @FXML
    private TableView<TrainerTbl> trainerTable;

    @FXML
    private TableColumn<TrainerTbl, String> colTrainerId;

    @FXML
    private TableColumn<TrainerTbl, String> colFullName;

    @FXML
    private TableColumn<TrainerTbl, String> colPhone;

    @FXML
    private TableColumn<TrainerTbl, String> colAddress;

    @FXML
    private TableColumn<TrainerTbl, String> colGender;

    @FXML
    private TableColumn<TrainerTbl, String> colSpecialization;

    private ObservableList<TrainerTbl> trainerList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        genderComboBox.setItems(
                FXCollections.observableArrayList("Male", "Female", "Other")
        );

        colTrainerId.setCellValueFactory(
                new PropertyValueFactory<>("trainerId"));

        colFullName.setCellValueFactory(
                new PropertyValueFactory<>("fullName"));

        colPhone.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        colAddress.setCellValueFactory(
                new PropertyValueFactory<>("address"));

        colGender.setCellValueFactory(
                new PropertyValueFactory<>("gender"));

        colSpecialization.setCellValueFactory(
                new PropertyValueFactory<>("specialization"));

        trainerTable.setItems(trainerList);

        loadTrainerTable();

        trainerTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {
                    if (newValue != null) {
                        trainerIdTextField.setText(newValue.getTrainerId());
                        fullNameTextField.setText(newValue.getFullName());
                        phoneTextField.setText(newValue.getPhone());
                        addressTextField.setText(newValue.getAddress());
                        genderComboBox.setValue(newValue.getGender());
                        specializationTextField.setText(
                                newValue.getSpecialization());
                    }
                });
    }

    // ================= SAVE TRAINER =================

    @FXML
    void clickSaveTrainerBtn(ActionEvent event) {

        String trainerId = trainerIdTextField.getText().trim();
        String fullName = fullNameTextField.getText().trim();
        String phone = phoneTextField.getText().trim();
        String address = addressTextField.getText().trim();
        String gender = genderComboBox.getValue();
        String specialization =
                specializationTextField.getText().trim();

        if (trainerId.isEmpty() || fullName.isEmpty()
                || phone.isEmpty() || gender == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Please fill all required fields.");
            return;
        }

        String sql = "INSERT INTO trainers "
                + "(trainer_id, full_name, phone, address, gender, specialization) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql)) {

                pst.setString(1, trainerId);
                pst.setString(2, fullName);
                pst.setString(3, phone);
                pst.setString(4, address);
                pst.setString(5, gender);
                pst.setString(6, specialization);

                pst.executeUpdate();
            }

            showAlert(Alert.AlertType.INFORMATION,
                    "Trainer Saved Successfully!");

            loadTrainerTable();
            clickResetBtn(null);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // ================= UPDATE TRAINER =================

    @FXML
    void clickUpdateTrainerBtn(ActionEvent event) {

        String trainerId = trainerIdTextField.getText().trim();
        String fullName = fullNameTextField.getText().trim();
        String phone = phoneTextField.getText().trim();
        String address = addressTextField.getText().trim();
        String gender = genderComboBox.getValue();
        String specialization =
                specializationTextField.getText().trim();

        if (trainerId.isEmpty() || fullName.isEmpty()
                || phone.isEmpty() || gender == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select a Trainer and fill required fields.");
            return;
        }

        String sql = "UPDATE trainers SET full_name=?, phone=?, "
                + "address=?, gender=?, specialization=? "
                + "WHERE trainer_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql)) {

                pst.setString(1, fullName);
                pst.setString(2, phone);
                pst.setString(3, address);
                pst.setString(4, gender);
                pst.setString(5, specialization);
                pst.setString(6, trainerId);

                int result = pst.executeUpdate();

                if (result > 0) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Trainer Updated Successfully!");
                } else {
                    showAlert(Alert.AlertType.WARNING,
                            "Trainer ID Not Found!");
                }
            }

            loadTrainerTable();
            clickResetBtn(null);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // ================= DELETE TRAINER =================

    @FXML
    void clickDeleteTrainerBtn(ActionEvent event) {

        String trainerId = trainerIdTextField.getText().trim();

        if (trainerId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Please select a Trainer to Delete.");
            return;
        }

        String sql = "DELETE FROM trainers WHERE trainer_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql)) {

                pst.setString(1, trainerId);

                int result = pst.executeUpdate();

                if (result > 0) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Trainer Deleted Successfully!");
                } else {
                    showAlert(Alert.AlertType.WARNING,
                            "Trainer ID Not Found!");
                }
            }

            loadTrainerTable();
            clickResetBtn(null);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // ================= RESET FORM =================

    @FXML
    void clickResetBtn(ActionEvent event) {

        trainerIdTextField.clear();
        fullNameTextField.clear();
        phoneTextField.clear();
        addressTextField.clear();
        genderComboBox.getSelectionModel().clearSelection();
        specializationTextField.clear();

        trainerTable.getSelectionModel().clearSelection();
    }

    // ================= LOAD TRAINER TABLE =================

    private void loadTrainerTable() {

        trainerList.clear();

        String sql = "SELECT * FROM trainers";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    TrainerTbl trainer = new TrainerTbl(
                            rs.getString("trainer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            rs.getString("gender"),
                            rs.getString("specialization")
                    );

                    trainerList.add(trainer);
                }
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // ================= ALERT =================

    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Trainer Management");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
