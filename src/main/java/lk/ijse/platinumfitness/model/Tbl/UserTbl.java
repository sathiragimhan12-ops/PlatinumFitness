
package lk.ijse.platinumfitness.model.Tbl;

public class UserTbl {

    private int userId;
    private int roleId;
    private String username;
    private String fullName;
    private String roleName;
    private String status;

    public UserTbl(int userId, int roleId, String username,
            String fullName, String roleName, String status) {

        this.userId = userId;
        this.roleId = roleId;
        this.username = username;
        this.fullName = fullName;
        this.roleName = roleName;
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public int getRoleId() {
        return roleId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRoleName() {
        return roleName;
    }

    public String getStatus() {
        return status;
    }
}
