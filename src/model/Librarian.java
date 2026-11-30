
package model;

// Librarian is also a User.
// The existing ADMIN user ID is used as staffId.
public class Librarian extends User {

    private int staffId;

    public Librarian(int userId, String username) {
        super(userId, username);
        this.staffId = userId;
    }

    public int getStaffId() {
        return staffId;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
