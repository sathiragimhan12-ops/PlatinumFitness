
package lk.ijse.platinumfitness.model.Tbl;

public class AttendanceTbl {

    private int attendanceId;
    private String memberId;
    private String memberName;
    private String attendanceDate;
    private String checkInTime;
    private String checkOutTime;

    public AttendanceTbl(int attendanceId, String memberId,
            String memberName, String attendanceDate,
            String checkInTime, String checkOutTime) {

        this.attendanceId = attendanceId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.attendanceDate = attendanceDate;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }
}
