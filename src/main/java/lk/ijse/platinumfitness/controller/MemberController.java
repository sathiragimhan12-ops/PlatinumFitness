
package lk.ijse.platinumfitness.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.MemberTbl;

public class MemberController implements Initializable {

    @FXML
    private TextField memberIdTextField;

    @FXML
    private TextField trainerIdTextField;

    @FXML
    private TextField fullNameTextField;

    @FXML
    private TextField phoneTextField;

    @FXML
    private TextField addressTextField;

    @FXML
    private TextField dateOfBirthPicker;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextField membershipStartDatePicker;

    @FXML
    private TextField membershipExpiryDatePicker;

    @FXML
    private TableView<MemberTbl> memberTable;

    @FXML
    private TableColumn<MemberTbl, String> colMemberId;

    @FXML
    private TableColumn<MemberTbl, String> colTrainerId;

    @FXML
    private TableColumn<MemberTbl, String> colFullName;

    @FXML
    private TableColumn<MemberTbl, String> colPhone;

    @FXML
    private TableColumn<MemberTbl, String> colAddress;

    @FXML
    private TableColumn<MemberTbl, String> colDateOfBirth;

    @FXML
    private TableColumn<MemberTbl, String> colGender;

    @FXML
    private TableColumn<MemberTbl, String> colStartDate;

    @FXML
    private TableColumn<MemberTbl, String> colExpiryDate;

    @FXML
    private TableColumn<MemberTbl, String> colRefNo;

    private ObservableList<MemberTbl> memberList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        genderComboBox.setItems(
                FXCollections.observableArrayList("Male", "Female", "Other")
        );

        colMemberId.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        colTrainerId.setCellValueFactory(new PropertyValueFactory<>("trainerId"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colDateOfBirth.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("membershipStartDate"));
        colExpiryDate.setCellValueFactory(new PropertyValueFactory<>("membershipExpiryDate"));
        colRefNo.setCellValueFactory(new PropertyValueFactory<>("refNo"));

        loadMemberTable();
    }

    // ================= SAVE MEMBER =================

    @FXML
    void clickSaveMemberBtn(ActionEvent event) {

        if (!validateFields()) {
            return;
        }

        String sql = "INSERT INTO members "
                + "(member_id, trainer_id, full_name, phone, address, "
                + "date_of_birth, gender, membership_start_date, "
                + "membership_expiry_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, memberIdTextField.getText().trim());
            ps.setString(2, trainerIdTextField.getText().trim());
            ps.setString(3, fullNameTextField.getText().trim());
            ps.setString(4, phoneTextField.getText().trim());
            ps.setString(5, addressTextField.getText().trim());

            ps.setDate(6, Date.valueOf(
                    LocalDate.parse(dateOfBirthPicker.getText().trim())));

            ps.setString(7, genderComboBox.getValue());

            ps.setDate(8, Date.valueOf(
                    LocalDate.parse(membershipStartDatePicker.getText().trim())));

            ps.setDate(9, Date.valueOf(
                    LocalDate.parse(membershipExpiryDatePicker.getText().trim())));

            ps.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Success", "Member Saved Successfully!");

            resetFields();
            loadMemberTable();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
            e.printStackTrace();
        }
    }

    // ================= UPDATE MEMBER =================

    @FXML
    void clickUpdateMemberBtn(ActionEvent event) {

        if (!validateFields()) {
            return;
        }

        String sql = "UPDATE members SET trainer_id=?, full_name=?, "
                + "phone=?, address=?, date_of_birth=?, gender=?, "
                + "membership_start_date=?, membership_expiry_date=? "
                + "WHERE member_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, trainerIdTextField.getText().trim());
            ps.setString(2, fullNameTextField.getText().trim());
            ps.setString(3, phoneTextField.getText().trim());
            ps.setString(4, addressTextField.getText().trim());

            ps.setDate(5, Date.valueOf(
                    LocalDate.parse(dateOfBirthPicker.getText().trim())));

            ps.setString(6, genderComboBox.getValue());

            ps.setDate(7, Date.valueOf(
                    LocalDate.parse(membershipStartDatePicker.getText().trim())));

            ps.setDate(8, Date.valueOf(
                    LocalDate.parse(membershipExpiryDatePicker.getText().trim())));

            ps.setString(9, memberIdTextField.getText().trim());

            int result = ps.executeUpdate();

            if (result > 0) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Success", "Member Updated Successfully!");
                resetFields();
                loadMemberTable();
            } else {
                showAlert(Alert.AlertType.WARNING,
                        "Warning", "Member Not Found!");
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
            e.printStackTrace();
        }
    }

    // ================= DELETE MEMBER =================

    @FXML
    void clickDeleteMemberBtn(ActionEvent event) {

        String memberId = memberIdTextField.getText().trim();

        if (memberId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Warning", "Please Enter Member ID!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete this member?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM members WHERE member_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, memberId);

            int result = ps.executeUpdate();

            if (result > 0) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Success", "Member Deleted Successfully!");
                resetFields();
                loadMemberTable();
            } else {
                showAlert(Alert.AlertType.WARNING,
                        "Warning", "Member Not Found!");
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
            e.printStackTrace();
        }
    }

    // ================= LOAD MEMBER TABLE =================

    private void loadMemberTable() {

        memberList.clear();

        String sql = "SELECT * FROM members ORDER BY member_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int refNo = 1;

            while (rs.next()) {

                MemberTbl member = new MemberTbl(
                        rs.getString("member_id"),
                        rs.getString("trainer_id"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("date_of_birth"),
                        rs.getString("gender"),
                        rs.getString("membership_start_date"),
                        rs.getString("membership_expiry_date"),
                        String.valueOf(refNo++)
                );

                memberList.add(member);
            }

            memberTable.setItems(memberList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ================= VALIDATION =================

    private boolean validateFields() {

        if (memberIdTextField.getText().trim().isEmpty()
                || trainerIdTextField.getText().trim().isEmpty()
                || fullNameTextField.getText().trim().isEmpty()
                || phoneTextField.getText().trim().isEmpty()
                || addressTextField.getText().trim().isEmpty()
                || dateOfBirthPicker.getText().trim().isEmpty()
                || genderComboBox.getValue() == null
                || membershipStartDatePicker.getText().trim().isEmpty()
                || membershipExpiryDatePicker.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Warning", "Please Fill All Fields!");
            return false;
        }

        try {
            LocalDate dob = LocalDate.parse(dateOfBirthPicker.getText().trim());
            LocalDate start = LocalDate.parse(membershipStartDatePicker.getText().trim());
            LocalDate expiry = LocalDate.parse(membershipExpiryDatePicker.getText().trim());

            if (dob.isAfter(LocalDate.now())) {
                showAlert(Alert.AlertType.WARNING,
                        "Invalid Date", "Date of Birth Cannot Be in the Future!");
                return false;
            }

            if (expiry.isBefore(start)) {
                showAlert(Alert.AlertType.WARNING,
                        "Warning", "Expiry Date Cannot Be Before Start Date!");
                return false;
            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Date", "Please Enter Dates as YYYY-MM-DD!");
            return false;
        }

        return true;
    }

    // ================= RESET =================

    @FXML
    void clickResetBtn(ActionEvent event) {
        resetFields();
    }

    private void resetFields() {

        memberIdTextField.clear();
        trainerIdTextField.clear();
        fullNameTextField.clear();
        phoneTextField.clear();
        addressTextField.clear();

        dateOfBirthPicker.clear();
        genderComboBox.setValue(null);
        membershipStartDatePicker.clear();
        membershipExpiryDatePicker.clear();

        memberTable.getSelectionModel().clearSelection();
    }

    // ================= REFRESH =================

    @FXML
    void clickRefreshBtn(ActionEvent event) {
        loadMemberTable();
        resetFields();
    }

    // ================= ALERT =================

    private void showAlert(Alert.AlertType type,
            String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
