
package lk.ijse.platinumfitness.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.beans.property.ReadOnlyStringWrapper;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.AttendanceTbl;

public class ReportsController {

    @FXML
    private void clickDailyAttendanceBtn() {
        loadDailyAttendanceReport();
    }

    @FXML
    private void clickMonthlyAttendanceBtn() {

        Dialog<LocalDate> dialog = new Dialog<>();

        dialog.setTitle("Monthly Attendance Report");
        dialog.setHeaderText("Select a date from the required month");

        ButtonType viewButton = new ButtonType(
                "View Report", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                viewButton, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker(LocalDate.now());

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().add(datePicker);

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(button -> {
            if (button == viewButton) {
                return datePicker.getValue();
            }
            return null;
        });

        Optional<LocalDate> result = dialog.showAndWait();

        result.ifPresent(this::loadMonthlyAttendanceReport);
    }

    @FXML
    private void clickMemberReportBtn() {
        loadMemberReport();
    }

    @FXML
    private void clickPaymentReportBtn() {
        loadPaymentReport();
    }

    @FXML
    private void clickRevenueReportBtn() {
        loadMonthlyRevenueReport();
    }

    // DAILY ATTENDANCE REPORT
    private void loadDailyAttendanceReport() {

        String sql =
                "SELECT a.attendance_id, a.member_id, " +
                "m.full_name, a.attendance_date, " +
                "a.check_in_time, a.check_out_time " +
                "FROM attendance a " +
                "JOIN members m ON a.member_id = m.member_id " +
                "WHERE a.attendance_date = CURRENT_DATE() " +
                "ORDER BY a.attendance_id DESC";

        loadAttendanceReport(
                sql, null,
                "Daily Attendance Report",
                "Today's Attendance Records"
        );
    }

    // MONTHLY ATTENDANCE REPORT
    private void loadMonthlyAttendanceReport(LocalDate selectedDate) {

        if (selectedDate == null) {
            return;
        }

        String sql =
                "SELECT a.attendance_id, a.member_id, " +
                "m.full_name, a.attendance_date, " +
                "a.check_in_time, a.check_out_time " +
                "FROM attendance a " +
                "JOIN members m ON a.member_id = m.member_id " +
                "WHERE YEAR(a.attendance_date) = ? " +
                "AND MONTH(a.attendance_date) = ? " +
                "ORDER BY a.attendance_date DESC";

        loadAttendanceReport(
                sql,
                selectedDate,
                "Monthly Attendance Report",
                selectedDate.getMonth() + " "
                + selectedDate.getYear() + " Attendance Records"
        );
    }

    // COMMON ATTENDANCE REPORT
    private void loadAttendanceReport(
            String sql,
            LocalDate selectedDate,
            String title,
            String heading) {

        ObservableList<AttendanceTbl> list =
                FXCollections.observableArrayList();

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql)) {

                if (selectedDate != null) {
                    pst.setInt(1, selectedDate.getYear());
                    pst.setInt(2, selectedDate.getMonthValue());
                }

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        String checkIn =
                                rs.getTime("check_in_time") == null
                                ? "-"
                                : rs.getTime("check_in_time").toString();

                        String checkOut =
                                rs.getTime("check_out_time") == null
                                ? "-"
                                : rs.getTime("check_out_time").toString();

                        AttendanceTbl record = new AttendanceTbl(
                                rs.getInt("attendance_id"),
                                rs.getString("member_id"),
                                rs.getString("full_name"),
                                rs.getString("attendance_date"),
                                checkIn,
                                checkOut
                        );

                        list.add(record);
                    }
                }
            }

            if (list.isEmpty()) {
                showReport("No attendance records found.");
                return;
            }

            TableView<AttendanceTbl> table = new TableView<>();

            TableColumn<AttendanceTbl, Integer> idCol =
                    new TableColumn<>("Attendance ID");
            idCol.setCellValueFactory(
                    new PropertyValueFactory<>("attendanceId"));

            TableColumn<AttendanceTbl, String> memberIdCol =
                    new TableColumn<>("Member ID");
            memberIdCol.setCellValueFactory(
                    new PropertyValueFactory<>("memberId"));

            TableColumn<AttendanceTbl, String> nameCol =
                    new TableColumn<>("Member Name");
            nameCol.setCellValueFactory(
                    new PropertyValueFactory<>("memberName"));

            TableColumn<AttendanceTbl, String> dateCol =
                    new TableColumn<>("Date");
            dateCol.setCellValueFactory(
                    new PropertyValueFactory<>("attendanceDate"));

            TableColumn<AttendanceTbl, String> checkInCol =
                    new TableColumn<>("Check In");
            checkInCol.setCellValueFactory(
                    new PropertyValueFactory<>("checkInTime"));

            TableColumn<AttendanceTbl, String> checkOutCol =
                    new TableColumn<>("Check Out");
            checkOutCol.setCellValueFactory(
                    new PropertyValueFactory<>("checkOutTime"));

            table.getColumns().addAll(
                    idCol, memberIdCol, nameCol,
                    dateCol, checkInCol, checkOutCol
            );

            table.setItems(list);
            table.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY);

            showTable(title, heading, table);

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Unable to load attendance report!");
        }
    }

    // MEMBER REPORT
    private void loadMemberReport() {

        String sql =
                "SELECT member_id, full_name, phone, address, " +
                "date_of_birth, gender, trainer_id, " +
                "membership_start_date, membership_expiry_date " +
                "FROM members ORDER BY member_id";

        loadDatabaseTable(
                sql,
                "Member Report",
                "All Registered Members"
        );
    }

    // PAYMENT REPORT
    private void loadPaymentReport() {

        String sql =
                "SELECT p.payment_id, p.membership_id, " +
                "m.member_id, m.full_name, p.amount, " +
                "p.payment_method, p.payment_date, " +
                "p.receipt_number " +
                "FROM payments p " +
                "JOIN memberships ms " +
                "ON p.membership_id = ms.membership_id " +
                "JOIN members m ON ms.member_id = m.member_id " +
                "ORDER BY p.payment_date DESC";

        loadDatabaseTable(
                sql,
                "Payment Report",
                "All Payment Records"
        );
    }

    // MONTHLY REVENUE REPORT
    private void loadMonthlyRevenueReport() {

        String sql =
                "SELECT YEAR(payment_date) AS report_year, " +
                "MONTH(payment_date) AS report_month, " +
                "COUNT(*) AS total_payments, " +
                "SUM(amount) AS total_revenue " +
                "FROM payments " +
                "GROUP BY YEAR(payment_date), MONTH(payment_date) " +
                "ORDER BY report_year DESC, report_month DESC";

        loadDatabaseTable(
                sql,
                "Monthly Revenue Report",
                "Revenue Summary by Month"
        );
    }

    // COMMON DATABASE TABLE
    private void loadDatabaseTable(
            String sql,
            String title,
            String heading) {

        ObservableList<ObservableList<String>> data =
                FXCollections.observableArrayList();

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement pst =
                    connection.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();

                int columnCount = metadata.getColumnCount();

                while (rs.next()) {

                    ObservableList<String> row =
                            FXCollections.observableArrayList();

                    for (int i = 1; i <= columnCount; i++) {

                        Object value = rs.getObject(i);

                        row.add(value == null
                                ? "-"
                                : value.toString());
                    }

                    data.add(row);
                }

                if (data.isEmpty()) {
                    showReport("No records found for " + title);
                    return;
                }

                TableView<ObservableList<String>> table =
                        new TableView<>();

                for (int i = 1; i <= columnCount; i++) {

                    final int index = i - 1;

                    TableColumn<ObservableList<String>, String> column =
                            new TableColumn<>(
                                    metadata.getColumnLabel(i));

                    column.setCellValueFactory(
                            cellData -> new ReadOnlyStringWrapper(
                                    cellData.getValue().get(index)
                            )
                    );

                    table.getColumns().add(column);
                }

                table.setItems(data);

                table.setColumnResizePolicy(
                        TableView.CONSTRAINED_RESIZE_POLICY);

                showTable(title, heading, table);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Unable to load " + title + "!");
        }
    }

    // SHOW TABLE
    private void showTable(
            String title,
            String heading,
            TableView<?> table) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(heading);

        alert.getDialogPane().setContent(table);
        alert.getDialogPane().setPrefSize(950, 500);

        alert.showAndWait();
    }

    // INFORMATION MESSAGE
    private void showReport(String reportName) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Reports");
        alert.setHeaderText(reportName);
        alert.setContentText("No records found.");

        alert.showAndWait();
    }

    // ERROR MESSAGE
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Reports");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
