
package lk.ijse.platinumfitness.model.Tbl;

public class MemberTbl {

    private String memberId;
    private String trainerId;
    private String fullName;
    private String phone;
    private String address;
    private String dateOfBirth;
    private String gender;
    private String membershipStartDate;
    private String membershipExpiryDate;
    private String refNo;

    public MemberTbl() {
    }

    public MemberTbl(String memberId, String trainerId, String fullName,
            String phone, String address, String dateOfBirth,
            String gender, String membershipStartDate,
            String membershipExpiryDate, String refNo) {

        this.memberId = memberId;
        this.trainerId = trainerId;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.membershipStartDate = membershipStartDate;
        this.membershipExpiryDate = membershipExpiryDate;
        this.refNo = refNo;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getMembershipStartDate() {
        return membershipStartDate;
    }

    public void setMembershipStartDate(String membershipStartDate) {
        this.membershipStartDate = membershipStartDate;
    }

    public String getMembershipExpiryDate() {
        return membershipExpiryDate;
    }

    public void setMembershipExpiryDate(String membershipExpiryDate) {
        this.membershipExpiryDate = membershipExpiryDate;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    @Override
    public String toString() {
        return "MemberTbl{" + "memberId=" + memberId
                + ", trainerId=" + trainerId
                + ", fullName=" + fullName
                + ", phone=" + phone
                + ", address=" + address
                + ", dateOfBirth=" + dateOfBirth
                + ", gender=" + gender
                + ", membershipStartDate=" + membershipStartDate
                + ", membershipExpiryDate=" + membershipExpiryDate
                + ", refNo=" + refNo + '}';
    }
}
