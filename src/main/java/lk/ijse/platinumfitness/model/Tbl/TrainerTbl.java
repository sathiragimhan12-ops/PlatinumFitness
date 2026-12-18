
package lk.ijse.platinumfitness.model.Tbl;

public class TrainerTbl {

    private String trainerId;
    private String fullName;
    private String phone;
    private String address;
    private String gender;
    private String specialization;

    public TrainerTbl() {
    }

    public TrainerTbl(String trainerId, String fullName,
            String phone, String address, String gender,
            String specialization) {

        this.trainerId = trainerId;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.gender = gender;
        this.specialization = specialization;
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
