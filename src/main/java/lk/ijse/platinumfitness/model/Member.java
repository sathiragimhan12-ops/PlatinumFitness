
package lk.ijse.platinumfitness.model;

import java.time.LocalDate;

public class Member {

    private String memberId;
    private String trainerId;
    private String fullName;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private String gender;
    private LocalDate membershipStartDate;
    private LocalDate membershipExpiryDate;

    public Member() {
    }

    public Member(String memberId, String trainerId, String fullName,
            String phone, String address, LocalDate dateOfBirth,
            String gender, LocalDate membershipStartDate,
            LocalDate membershipExpiryDate) {

        this.memberId = memberId;
        this.trainerId = trainerId;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.membershipStartDate = membershipStartDate;
        this.membershipExpiryDate = membershipExpiryDate;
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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getMembershipStartDate() {
        return membershipStartDate;
    }

    public void setMembershipStartDate(LocalDate membershipStartDate) {
        this.membershipStartDate = membershipStartDate;
    }

    public LocalDate getMembershipExpiryDate() {
        return membershipExpiryDate;
    }

    public void setMembershipExpiryDate(LocalDate membershipExpiryDate) {
        this.membershipExpiryDate = membershipExpiryDate;
    }

    @Override
    public String toString() {
        return "Member{" + "memberId=" + memberId
                + ", trainerId=" + trainerId
                + ", fullName=" + fullName
                + ", phone=" + phone
                + ", address=" + address
                + ", dateOfBirth=" + dateOfBirth
                + ", gender=" + gender
                + ", membershipStartDate=" + membershipStartDate
                + ", membershipExpiryDate=" + membershipExpiryDate + '}';
    }
}
