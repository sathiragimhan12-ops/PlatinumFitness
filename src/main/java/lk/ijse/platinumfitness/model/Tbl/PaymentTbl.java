
package lk.ijse.platinumfitness.model.Tbl;

public class PaymentTbl {

    private int paymentId;
    private String memberId;
    private double amount;
    private String paymentMethod;
    private String paymentDate;
    private String receiptNumber;

    public PaymentTbl(int paymentId, String memberId, double amount,
            String paymentMethod, String paymentDate, String receiptNumber) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
        this.receiptNumber = receiptNumber;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public String getMemberId() {
        return memberId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }
}
