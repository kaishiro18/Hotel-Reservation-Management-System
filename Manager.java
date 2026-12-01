import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class Manager extends Employee {
    // Creates a manager employee account.
    public Manager(String employeeId, String name, int age, String address, String username, String password, boolean accountActive) {
        super(employeeId, name, age, address, username, password, accountActive);
    }
    @Override public String getRoleName() { return "Manager"; }
    @Override public void displayMenu(HotelSystem system, HotelDataManager hotel) {
        system.showManagerMenu(this);
    }
}
