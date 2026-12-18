
package lk.ijse.platinumfitness.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.platinumfitness.db.DBConnection;
import lk.ijse.platinumfitness.model.Tbl.PaymentTbl;

public class PaymentController {

    @FXML
    private TextField searchTextField;

    @FXML
    private TableView<PaymentTbl> paymentTable;

    @FXML
    private TableColumn<PaymentTbl, Integer> colPaymentId;

    @FXML
    private TableColumn<PaymentTbl, String> colMemberId;

    @FXML
    private TableColumn<PaymentTbl, Double> colAmount;

    @FXML
    private TableColumn<PaymentTbl, String> colMethod;

    @FXML
    private TableColumn<PaymentTbl, String> colDate;

    @FXML
    private TableColumn<PaymentTbl, String> colReceipt;

    private final ObservableList<PaymentTbl> paymentList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colPaymentId.setCellValueFactory(
                new PropertyValueFactory<>("paymentId"));

        colMemberId.setCellValueFactory(
                new PropertyValueFactory<>("memberId"));

        colAmount.setCellValueFactory(
                new PropertyValueFactory<>("amount"));

        colMethod.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod"));

        colDate.setCellValueFactory(
                new PropertyValueFactory<>("paymentDate"));

        colReceipt.setCellValueFactory(
                new PropertyValueFactory<>("receiptNumber"));

        loadPayments("");
    }

    private void loadPayments(String keyword) {

        paymentList.clear();

        String sql =
                "SELECT p.payment_id, m.member_id, p.amount, " +
                "p.payment_method, p.payment_date, p.receipt_number " +
                "FROM payments p " +
                "JOIN memberships ms ON p.membership_id = ms.membership_id " +
                "JOIN members m ON ms.member_id = m.member_id " +
                "WHERE m.member_id LIKE ? OR p.receipt_number LIKE ? " +
                "ORDER BY p.payment_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showAlert("Database connection failed!");
                return;
            }

            try (PreparedStatement pst = connection.prepareStatement(sql)) {

                pst.setString(1, "%" + keyword + "%");
                pst.setString(2, "%" + keyword + "%");

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        PaymentTbl payment = new PaymentTbl(
                                rs.getInt("payment_id"),
                                rs.getString("member_id"),
                                rs.getDouble("amount"),
                                rs.getString("payment_method"),
                                rs.getString("payment_date"),
                                rs.getString("receipt_number")
                        );

                        paymentList.add(payment);
                    }
                }
            }

            paymentTable.setItems(paymentList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Unable to load payment records!");
        }
    }

    @FXML
    private void clickSearchBtn() {

        String keyword = searchTextField.getText().trim();
        loadPayments(keyword);
    }

    @FXML
    private void clickRefreshBtn() {

        searchTextField.clear();
        loadPayments("");
    }

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payments");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    
@FXML
private void clickViewReceiptBtn() {

    PaymentTbl selectedPayment =
            paymentTable.getSelectionModel().getSelectedItem();

    if (selectedPayment == null) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Payment Receipt");
        alert.setHeaderText(null);
        alert.setContentText("Please select a payment record first.");
        alert.showAndWait();

        return;
    }

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Payment Receipt");
    alert.setHeaderText("PLATINUM FITNESS - PAYMENT RECEIPT");

    alert.setContentText(
            "Payment ID       : " + selectedPayment.getPaymentId() + "\n\n"
            + "Member ID        : " + selectedPayment.getMemberId() + "\n\n"
            + "Amount            : Rs. " + selectedPayment.getAmount() + "\n\n"
            + "Payment Method   : " + selectedPayment.getPaymentMethod() + "\n\n"
            + "Payment Date     : " + selectedPayment.getPaymentDate() + "\n\n"
            + "Receipt Number   : " + selectedPayment.getReceiptNumber()
    );

    alert.showAndWait();
   }

}
