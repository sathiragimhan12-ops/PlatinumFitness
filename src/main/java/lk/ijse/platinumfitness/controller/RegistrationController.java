
package lk.ijse.platinumfitness.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Date;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.MemberTbl;
import lk.ijse.platinumfitness.model.Tbl.MembershipPlanTbl;
import lk.ijse.platinumfitness.model.Tbl.MembershipRecordTbl;

public class RegistrationController implements Initializable {

    private static final int ADMIN_USER_ID = 1;

    @FXML
    private ComboBox<MemberTbl> memberComboBox;

    @FXML
    private ComboBox<MembershipPlanTbl> planComboBox;

    @FXML
    private TextField startDatePicker;

    @FXML
    private TextField expiryDatePicker;

    @FXML
    private TextField feeTextField;

    @FXML
    private ComboBox<String> paymentMethodComboBox;

    @FXML
    private TextField receiptNoTextField;

    @FXML
    private TableView<MembershipRecordTbl> registrationTable;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colMembershipId;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colMemberId;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colPlanId;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colStartDate;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colExpiryDate;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colFee;

    @FXML
    private TableColumn<MembershipRecordTbl, String> colStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        loadMembers();
        loadPlans();

        paymentMethodComboBox.setItems(
                FXCollections.observableArrayList("Cash", "Card")
        );

        startDatePicker.setText(LocalDate.now().toString());

        planComboBox.setOnAction(event -> calculateExpiryDate());

        startDatePicker.textProperty().addListener(
                (observable, oldValue, newValue) -> calculateExpiryDate()
        );

        setupTable();
        loadMembershipRecords();
    }

    // LOAD MEMBERS

    private void loadMembers() {

        ObservableList<MemberTbl> memberList =
                FXCollections.observableArrayList();

        String sql = "SELECT member_id, full_name FROM members";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                MemberTbl member = new MemberTbl();

                member.setMemberId(rs.getString("member_id"));
                member.setFullName(rs.getString("full_name"));

                memberList.add(member);
            }

            memberComboBox.setItems(memberList);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load members.");
        }
    }

    // LOAD MEMBERSHIP PLANS

    private void loadPlans() {

        ObservableList<MembershipPlanTbl> planList =
                FXCollections.observableArrayList();

        String sql = "SELECT * FROM membershipplans WHERE is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                MembershipPlanTbl plan = new MembershipPlanTbl();

                plan.setPlanId(rs.getInt("plan_id"));
                plan.setPlanName(rs.getString("plan_name"));
                plan.setDurationMonths(rs.getInt("duration_months"));
                plan.setCurrentFee(rs.getDouble("current_fee"));
                plan.setActive(rs.getBoolean("is_active"));

                planList.add(plan);
            }

            planComboBox.setItems(planList);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load membership plans.");
        }
    }

    // CALCULATE EXPIRY DATE

    private void calculateExpiryDate() {

        MembershipPlanTbl plan = planComboBox.getValue();

        if (plan != null) {

            feeTextField.setText(
                    String.valueOf(plan.getCurrentFee())
            );

            try {
                String startText = startDatePicker.getText().trim();

                if (!startText.isEmpty()) {

                    LocalDate startDate = LocalDate.parse(startText);

                    expiryDatePicker.setText(
                            startDate.plusMonths(
                                    plan.getDurationMonths()
                            ).toString()
                    );
                }

            } catch (DateTimeParseException e) {
                expiryDatePicker.clear();
            }
        }
    }

    // REGISTER BUTTON

    @FXML
    private void clickRegisterBtn(ActionEvent event) {

        saveMembership(false);
    }

    // RENEW BUTTON

    @FXML
    private void clickRenewBtn(ActionEvent event) {

        MemberTbl member = memberComboBox.getValue();
        MembershipPlanTbl plan = planComboBox.getValue();

        if (member == null || plan == null) {
            showAlert("Warning",
                    "Please select a member and membership plan.");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate newStartDate = today;

        String sql = "SELECT MAX(expiry_date) FROM memberships "
                   + "WHERE member_id = ? "
                   + "AND status IN ('Active', 'Expired')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, member.getMemberId());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    Date previousExpiry = rs.getDate(1);

                    if (previousExpiry != null
                            && !previousExpiry.toLocalDate().isBefore(today)) {

                        newStartDate =
                                previousExpiry.toLocalDate().plusDays(1);
                    }
                }
            }

            startDatePicker.setText(newStartDate.toString());

            calculateExpiryDate();

            saveMembership(true);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unable to calculate renewal date.");
        }
    }

    // SAVE MEMBERSHIP AND PAYMENT

    private void saveMembership(boolean renewal) {

        MemberTbl member = memberComboBox.getValue();
        MembershipPlanTbl plan = planComboBox.getValue();

        if (member == null) {
            showAlert("Warning", "Please select a member.");
            return;
        }

        if (plan == null) {
            showAlert("Warning", "Please select a membership plan.");
            return;
        }

        LocalDate startDate;
        LocalDate expiryDate;

        try {

            String startText = startDatePicker.getText().trim();
            String expiryText = expiryDatePicker.getText().trim();

            if (startText.isEmpty() || expiryText.isEmpty()) {
                showAlert("Warning", "Please enter both dates.");
                return;
            }

            startDate = LocalDate.parse(startText);
            expiryDate = LocalDate.parse(expiryText);

            if (expiryDate.isBefore(startDate)) {
                showAlert("Warning",
                        "Expiry date cannot be before start date.");
                return;
            }

        } catch (DateTimeParseException e) {
            showAlert("Warning",
                    "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        String paymentMethod = paymentMethodComboBox.getValue();
        String receiptNumber = receiptNoTextField.getText().trim();

        if (paymentMethod == null) {
            showAlert("Warning", "Please select payment method.");
            return;
        }

        if (receiptNumber.isEmpty()) {
            showAlert("Warning", "Please enter receipt number.");
            return;
        }

        BigDecimal fee;

        try {
            fee = new BigDecimal(feeTextField.getText().trim());

            if (fee.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Warning", "Fee must be greater than zero.");
                return;
            }

        } catch (Exception e) {
            showAlert("Warning", "Please enter a valid fee.");
            return;
        }

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            if (con == null) {
                showAlert("Database Error", "Database connection failed.");
                return;
            }

            con.setAutoCommit(false);

            String membershipSql =
                    "INSERT INTO memberships "
                    + "(member_id, plan_id, start_date, expiry_date, "
                    + "fee_at_purchase, status, created_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            long membershipId;

            try (PreparedStatement pst = con.prepareStatement(
                    membershipSql, Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, member.getMemberId());
                pst.setInt(2, plan.getPlanId());
                pst.setDate(3, Date.valueOf(startDate));
                pst.setDate(4, Date.valueOf(expiryDate));
                pst.setBigDecimal(5, fee);
                pst.setString(6, "Active");
                pst.setInt(7, ADMIN_USER_ID);

                pst.executeUpdate();

                try (ResultSet keys = pst.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new Exception(
                                "Membership ID was not generated."
                        );
                    }

                    membershipId = keys.getLong(1);
                }
            }

            String paymentSql =
                    "INSERT INTO payments "
                    + "(membership_id, user_id, amount, "
                    + "payment_method, receipt_number) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement pst = con.prepareStatement(paymentSql)) {

                pst.setLong(1, membershipId);
                pst.setInt(2, ADMIN_USER_ID);
                pst.setBigDecimal(3, fee);
                pst.setString(4, paymentMethod);
                pst.setString(5, receiptNumber);

                pst.executeUpdate();
            }

            con.commit();

            loadMembershipRecords();

            String message = renewal
                    ? "Membership renewed successfully!"
                    : "Member registered successfully!";

            showAlert("Success",
                    message + "\nMembership ID: " + membershipId);

            clickResetBtn(null);

        } catch (Exception e) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            showAlert("Database Error",
                    "Unable to save registration/payment.\n"
                    + "Please check NetBeans Output.");

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                try {
                    con.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // SETUP TABLE COLUMNS

    private void setupTable() {

        colMembershipId.setCellValueFactory(
                new PropertyValueFactory<>("membershipId"));

        colMemberId.setCellValueFactory(
                new PropertyValueFactory<>("memberId"));

        colPlanId.setCellValueFactory(
                new PropertyValueFactory<>("planId"));

        colStartDate.setCellValueFactory(
                new PropertyValueFactory<>("startDate"));

        colExpiryDate.setCellValueFactory(
                new PropertyValueFactory<>("expiryDate"));

        colFee.setCellValueFactory(
                new PropertyValueFactory<>("fee"));

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status"));
    }

    // LOAD MEMBERSHIP RECORDS FROM DATABASE

    private void loadMembershipRecords() {

        ObservableList<MembershipRecordTbl> list =
                FXCollections.observableArrayList();

        String sql =
                "SELECT membership_id, member_id, plan_id, "
                + "start_date, expiry_date, fee_at_purchase, status "
                + "FROM memberships ORDER BY membership_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                MembershipRecordTbl record =
                        new MembershipRecordTbl(
                                String.valueOf(rs.getLong("membership_id")),
                                rs.getString("member_id"),
                                String.valueOf(rs.getInt("plan_id")),
                                rs.getDate("start_date").toString(),
                                rs.getDate("expiry_date").toString(),
                                rs.getBigDecimal("fee_at_purchase").toString(),
                                rs.getString("status")
                        );

                list.add(record);
            }

            registrationTable.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load membership records.");
        }
    }

    // RESET BUTTON

    @FXML
    private void clickResetBtn(ActionEvent event) {

        memberComboBox.getSelectionModel().clearSelection();
        planComboBox.getSelectionModel().clearSelection();

        startDatePicker.clear();
        expiryDatePicker.clear();

        feeTextField.clear();

        paymentMethodComboBox.getSelectionModel().clearSelection();

        receiptNoTextField.clear();
    }

    // ALERT

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
