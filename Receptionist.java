import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class Receptionist extends Employee {
    // Creates a receptionist employee account.
    public Receptionist(String employeeId, String name, int age, String address, String username, String password, boolean accountActive) {
        super(employeeId, name, age, address, username, password, accountActive);
    }
    @Override public String getRoleName() { return "Receptionist"; }
    @Override public void displayMenu(HotelSystem system, HotelDataManager hotel) {
        system.receptionistMenu(this);
    }
}
