
package lk.ijse.platinumfitness.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.MembershipPlanTbl;

public class MembershipPlanController implements Initializable {

    @FXML private TextField planIdTextField;
    @FXML private TextField planNameTextField;
    @FXML private TextField durationMonthsTextField;
    @FXML private TextField priceTextField;
    @FXML private TextField descriptionTextField;

    @FXML private TableView<MembershipPlanTbl> planTable;

    @FXML private TableColumn<MembershipPlanTbl, Integer> colPlanId;
    @FXML private TableColumn<MembershipPlanTbl, String> colPlanName;
    @FXML private TableColumn<MembershipPlanTbl, Integer> colDuration;
    @FXML private TableColumn<MembershipPlanTbl, Double> colPrice;
    @FXML private TableColumn<MembershipPlanTbl, Boolean> colDescription;

    private final ObservableList<MembershipPlanTbl> planList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colPlanId.setCellValueFactory(
                new PropertyValueFactory<>("planId"));

        colPlanName.setCellValueFactory(
                new PropertyValueFactory<>("planName"));

        colDuration.setCellValueFactory(
                new PropertyValueFactory<>("durationMonths"));

        colPrice.setCellValueFactory(
                new PropertyValueFactory<>("currentFee"));

        colDescription.setCellValueFactory(
                new PropertyValueFactory<>("active"));

        planTable.setItems(planList);

        loadPlanTable();

        planTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        planIdTextField.setText(
                                String.valueOf(newValue.getPlanId()));
                        planNameTextField.setText(newValue.getPlanName());
                        durationMonthsTextField.setText(
                                String.valueOf(newValue.getDurationMonths()));
                        priceTextField.setText(
                                String.valueOf(newValue.getCurrentFee()));
                        descriptionTextField.setText(
                                newValue.isActive() ? "1" : "0");
                    }
                });
    }

    @FXML
    private void clickSavePlanBtn() {

        if (!validateFields()) {
            return;
        }

        String sql = "INSERT INTO membershipplans "
                + "(plan_id, plan_name, duration_months, current_fee, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showAlert(Alert.AlertType.ERROR, "Database connection failed!");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, Integer.parseInt(planIdTextField.getText().trim()));
                pst.setString(2, planNameTextField.getText().trim());
                pst.setInt(3, Integer.parseInt(
                        durationMonthsTextField.getText().trim()));
                pst.setDouble(4, Double.parseDouble(
                        priceTextField.getText().trim()));
                pst.setInt(5, Integer.parseInt(
                        descriptionTextField.getText().trim()));

                pst.executeUpdate();
            }

            showAlert(Alert.AlertType.INFORMATION,
                    "Membership Plan Saved Successfully!");

            loadPlanTable();
            clickResetBtn();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Please enter valid numbers!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Save Failed: " + e.getMessage());
        }
    }

    @FXML
    private void clickUpdatePlanBtn() {

        if (!validateFields()) {
            return;
        }

        String sql = "UPDATE membershipplans SET "
                + "plan_name=?, duration_months=?, current_fee=?, is_active=? "
                + "WHERE plan_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showAlert(Alert.AlertType.ERROR, "Database connection failed!");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, planNameTextField.getText().trim());
                pst.setInt(2, Integer.parseInt(
                        durationMonthsTextField.getText().trim()));
                pst.setDouble(3, Double.parseDouble(
                        priceTextField.getText().trim()));
                pst.setInt(4, Integer.parseInt(
                        descriptionTextField.getText().trim()));
                pst.setInt(5, Integer.parseInt(
                        planIdTextField.getText().trim()));

                int result = pst.executeUpdate();

                if (result > 0) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Membership Plan Updated Successfully!");
                } else {
                    showAlert(Alert.AlertType.WARNING, "Plan ID not found!");
                }
            }

            loadPlanTable();
            clickResetBtn();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Please enter valid numbers!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Update Failed: " + e.getMessage());
        }
    }

    @FXML
    private void clickDeletePlanBtn() {

        if (planIdTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please select a plan!");
            return;
        }

        String sql = "DELETE FROM membershipplans WHERE plan_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showAlert(Alert.AlertType.ERROR, "Database connection failed!");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, Integer.parseInt(
                        planIdTextField.getText().trim()));

                int result = pst.executeUpdate();

                if (result > 0) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Membership Plan Deleted Successfully!");
                } else {
                    showAlert(Alert.AlertType.WARNING, "Plan ID not found!");
                }
            }

            loadPlanTable();
            clickResetBtn();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Plan ID!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Delete Failed: " + e.getMessage());
        }
    }

    @FXML
    private void clickResetBtn() {
        planIdTextField.clear();
        planNameTextField.clear();
        durationMonthsTextField.clear();
        priceTextField.clear();
        descriptionTextField.clear();
        planTable.getSelectionModel().clearSelection();
    }

    private void loadPlanTable() {

        planList.clear();

        String sql = "SELECT * FROM membershipplans";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    MembershipPlanTbl plan = new MembershipPlanTbl(
                            rs.getInt("plan_id"),
                            rs.getString("plan_name"),
                            rs.getInt("duration_months"),
                            rs.getDouble("current_fee"),
                            rs.getBoolean("is_active")
                    );

                    planList.add(plan);
                }
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Table Load Failed: " + e.getMessage());
        }
    }

    private boolean validateFields() {

        if (planIdTextField.getText().trim().isEmpty()
                || planNameTextField.getText().trim().isEmpty()
                || durationMonthsTextField.getText().trim().isEmpty()
                || priceTextField.getText().trim().isEmpty()
                || descriptionTextField.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.WARNING, "Please fill all fields!");
            return false;
        }

        try {
            int id = Integer.parseInt(planIdTextField.getText().trim());
            int duration = Integer.parseInt(
                    durationMonthsTextField.getText().trim());
            double fee = Double.parseDouble(priceTextField.getText().trim());
            int active = Integer.parseInt(
                    descriptionTextField.getText().trim());

            if (id <= 0 || duration <= 0 || fee < 0
                    || (active != 0 && active != 1)) {
                showAlert(Alert.AlertType.WARNING,
                        "Enter valid values. Active must be 1 or 0.");
                return false;
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Please enter valid numbers!");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Membership Plans");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
