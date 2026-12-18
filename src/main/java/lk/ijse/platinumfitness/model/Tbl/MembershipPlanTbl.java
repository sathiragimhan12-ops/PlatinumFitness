
package lk.ijse.platinumfitness.model.Tbl;

public class MembershipPlanTbl {

    private int planId;
    private String planName;
    private int durationMonths;
    private double currentFee;
    private boolean active;

    public MembershipPlanTbl() {
    }

    public MembershipPlanTbl(int planId, String planName,
            int durationMonths, double currentFee, boolean active) {
        this.planId = planId;
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.currentFee = currentFee;
        this.active = active;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public double getCurrentFee() {
        return currentFee;
    }

    public void setCurrentFee(double currentFee) {
        this.currentFee = currentFee;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return planName;
    }
}
