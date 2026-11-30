
package model;

// Student inherits common login details from User.
public class Student extends User {

    private int studentId;
    private int activeLoans;

    public Student(int userId, String username,
                   int studentId, int activeLoans) {

        super(userId, username);

        this.studentId = studentId;
        this.activeLoans = activeLoans;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getActiveLoans() {
        return activeLoans;
    }

    public void setActiveLoans(int activeLoans) {
        this.activeLoans = activeLoans;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}

