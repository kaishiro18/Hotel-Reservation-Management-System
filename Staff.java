import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class Staff extends Employee {
    // Creates a staff employee account.
    public Staff(String employeeId, String name, int age, String address, String username, String password, boolean accountActive) {
        super(employeeId, name, age, address, username, password, accountActive);
    }
    @Override public String getRoleName() { return "Staff"; }
    @Override public void displayMenu(HotelSystem system, HotelDataManager hotel) {
        system.staffMenu(this);
    }
}
