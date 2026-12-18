
package lk.ijse.platinumfitness.model.Tbl;

public class MembershipRecordTbl {

    private String membershipId;
    private String memberId;
    private String planId;
    private String startDate;
    private String expiryDate;
    private String fee;
    private String status;

    public MembershipRecordTbl(String membershipId, String memberId,
            String planId, String startDate, String expiryDate,
            String fee, String status) {

        this.membershipId = membershipId;
        this.memberId = memberId;
        this.planId = planId;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.fee = fee;
        this.status = status;
    }

    public String getMembershipId() {
        return membershipId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getPlanId() {
        return planId;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getFee() {
        return fee;
    }

    public String getStatus() {
        return status;
    }
}
