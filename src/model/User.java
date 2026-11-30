
package model;

// Abstract parent class for all library users.
// Student and Librarian inherit the common user details.
public abstract class User {

    private int userId;
    private String username;

    public User(int userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    // Getter methods provide controlled access to private fields.
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    // Each child class defines its own role.
    public abstract String getRole();
}
