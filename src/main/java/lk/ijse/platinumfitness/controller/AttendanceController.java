
package lk.ijse.platinumfitness.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.AttendanceTbl;

public class AttendanceController {

    private static final int ADMIN_USER_ID = 1;

    @FXML
    private ComboBox<String> memberComboBox;

    @FXML
    private DatePicker attendanceDatePicker;

    @FXML
    private TableView<AttendanceTbl> attendanceTable;

    @FXML
    private TableColumn<AttendanceTbl, Integer> colAttendanceId;

    @FXML
    private TableColumn<AttendanceTbl, String> colMemberId;

    @FXML
    private TableColumn<AttendanceTbl, String> colMemberName;

    @FXML
    private TableColumn<AttendanceTbl, String> colDate;

    @FXML
    private TableColumn<AttendanceTbl, String> colCheckIn;

    @FXML
    private TableColumn<AttendanceTbl, String> colCheckOut;

    private final ObservableList<AttendanceTbl> attendanceList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colAttendanceId.setCellValueFactory(
                new PropertyValueFactory<>("attendanceId"));

        colMemberId.setCellValueFactory(
                new PropertyValueFactory<>("memberId"));

        colMemberName.setCellValueFactory(
                new PropertyValueFactory<>("memberName"));

        colDate.setCellValueFactory(
                new PropertyValueFactory<>("attendanceDate"));

        colCheckIn.setCellValueFactory(
                new PropertyValueFactory<>("checkInTime"));

        colCheckOut.setCellValueFactory(
                new PropertyValueFactory<>("checkOutTime"));

        attendanceDatePicker.setValue(LocalDate.now());

        loadMembers();
        loadAttendanceRecords();
    }

    private void loadMembers() {

        memberComboBox.getItems().clear();

        String sql = "SELECT member_id FROM members ORDER BY member_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pst = connection.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                memberComboBox.getItems().add(
                        rs.getString("member_id"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Unable to load members!");
        }
    }

    @FXML
    private void clickCheckInBtn() {

        String memberId = memberComboBox.getValue();
        LocalDate date = attendanceDatePicker.getValue();

        if (memberId == null || date == null) {
            showAlert("Please select a member and attendance date!");
            return;
        }

        String checkSql =
                "SELECT COUNT(*) FROM attendance " +
                "WHERE member_id = ? AND attendance_date = ?";

        String insertSql =
                "INSERT INTO attendance " +
                "(member_id, user_id, attendance_date, check_in_time) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert("Database connection failed!");
                return;
            }

            try (PreparedStatement checkPst =
                    connection.prepareStatement(checkSql)) {

                checkPst.setString(1, memberId);
                checkPst.setDate(2, java.sql.Date.valueOf(date));

                try (ResultSet rs = checkPst.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        showAlert("Attendance already marked for this member today!");
                        return;
                    }
                }
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(insertSql)) {

                pst.setString(1, memberId);
                pst.setInt(2, ADMIN_USER_ID);
                pst.setDate(3, java.sql.Date.valueOf(date));
                pst.setTime(4, java.sql.Time.valueOf(LocalTime.now()));

                pst.executeUpdate();

                showSuccess("Attendance marked successfully!");

                loadAttendanceRecords();
                memberComboBox.setValue(null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Unable to save attendance!");
        }
    }

    @FXML
    private void clickCheckOutBtn() {

        String memberId = memberComboBox.getValue();
        LocalDate date = attendanceDatePicker.getValue();

        if (memberId == null || date == null) {
            showAlert("Please select a member and attendance date!");
            return;
        }

        String checkSql =
                "SELECT attendance_id, check_out_time FROM attendance " +
                "WHERE member_id = ? AND attendance_date = ?";

        String updateSql =
                "UPDATE attendance SET check_out_time = ? " +
                "WHERE attendance_id = ? AND check_out_time IS NULL";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert("Database connection failed!");
                return;
            }

            int attendanceId = -1;

            try (PreparedStatement pst =
                    connection.prepareStatement(checkSql)) {

                pst.setString(1, memberId);
                pst.setDate(2, java.sql.Date.valueOf(date));

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        showAlert("No Check In record found for this member!");
                        return;
                    }

                    if (rs.getTime("check_out_time") != null) {
                        showAlert("This member has already checked out!");
                        return;
                    }

                    attendanceId = rs.getInt("attendance_id");
                }
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(updateSql)) {

                pst.setTime(1, java.sql.Time.valueOf(LocalTime.now()));
                pst.setInt(2, attendanceId);

                int updated = pst.executeUpdate();

                if (updated > 0) {
                    showSuccess("Check Out completed successfully!");
                    loadAttendanceRecords();
                    memberComboBox.setValue(null);
                } else {
                    showAlert("Check Out could not be completed!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Unable to save Check Out!");
        }
    }

    private void loadAttendanceRecords() {

        attendanceList.clear();

        String sql =
                "SELECT a.attendance_id, a.member_id, " +
                "m.full_name, a.attendance_date, " +
                "a.check_in_time, a.check_out_time " +
                "FROM attendance a " +
                "JOIN members m ON a.member_id = m.member_id " +
                "ORDER BY a.attendance_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert("Database connection failed!");
                return;
            }

            try (PreparedStatement pst = connection.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    String checkOut = rs.getTime("check_out_time") == null
                            ? "-"
                            : rs.getTime("check_out_time").toString();

                    AttendanceTbl record = new AttendanceTbl(
                            rs.getInt("attendance_id"),
                            rs.getString("member_id"),
                            rs.getString("full_name"),
                            rs.getString("attendance_date"),
                            rs.getString("check_in_time"),
                            checkOut
                    );

                    attendanceList.add(record);
                }
            }

            attendanceTable.setItems(attendanceList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Unable to load attendance records!");
        }
    }

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attendance");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Attendance");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
