import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

abstract class Employee extends PersonInfo {
    private final String employeeId;
    private String username;
    private String password;
    private boolean accountActive;

    // Creates an employee account with personal details and login information.
    public Employee(String employeeId, String name, int age, String address,
                    String username, String password, boolean accountActive) {
        super(name, age, address);
        this.employeeId = employeeId;
        this.username = username;
        this.password = password;
        this.accountActive = accountActive;
    }
    // Returns the employee ID.
    public String getEmployeeId() { return employeeId; }
    // Returns the employee username.
    public String getUsername() { return username; }
    // Sets the employee username.
    public void setUsername(String username) { this.username = username; }
    // Checks if the employee account is active.
    public boolean isActive() { return accountActive; }
    // Sets whether the employee account is active.
    public void setActive(boolean accountActive) { this.accountActive = accountActive; }
    // Checks whether the entered username and password match.
    public boolean checkLoginCredentials(String user, String pass) {
        return accountActive && username.equalsIgnoreCase(user) && password.equals(pass);
    }
    public abstract void displayMenu(HotelSystem system, HotelDataManager hotel);
    @Override public String getRoleName() { return "Employee"; }
    @Override public String toString() {
        return employeeId + " | " + getFullName() + " | " + getRoleName()
                + " | " + username + " | " + (accountActive ? "Active" : "Inactive");
    }
}
