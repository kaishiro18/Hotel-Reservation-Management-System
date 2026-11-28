import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

abstract class Employee extends PersonInfo {
    private final String employeeId;
    private String username;
    private String password;
    private boolean accountActive;

    public Employee(String employeeId, String name, int age, String address,
                    String username, String password, boolean accountActive) {
        super(name, age, address);
        this.employeeId = employeeId;
        this.username = username;
        this.password = password;
        this.accountActive = accountActive;
    }
    public String getEmployeeId() { return employeeId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public boolean isActive() { return accountActive; }
    public void setActive(boolean accountActive) { this.accountActive = accountActive; }
    public boolean checkLoginCredentials(String user, String pass) {
        return accountActive && username.equals(user) && password.equals(pass);
    }
    public abstract void displayMenu(HotelSystem system, HotelDataManager hotel);
    @Override public String getRoleName() { return "Employee"; }
    @Override public String toString() {
        return employeeId + " | " + getFullName() + " | " + getRoleName()
                + " | " + username + " | " + (accountActive ? "Active" : "Inactive");
    }
}
