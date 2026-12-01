import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

abstract class PersonInfo {
    private String name;
    private int age;
    private String address;

    // Stores basic personal details shared by guests and employees.
    public PersonInfo(String name, int age, String address) {
        this.name = name;
        this.age = age;
        this.address = address;
    }

    // Returns the persons name.
    public String getFullName() { return name; }
    // Returns the persons age.
    public int getAge() { return age; }
    // Returns the persons address.
    public String getHomeAddress() { return address; }
    // Sets the persons name.
    public void setFullName(String name) { this.name = name; }
    // Sets the persons age.
    public void setAge(int age) { this.age = age; }
    // Sets the persons address.
    public void setHomeAddress(String address) { this.address = address; }

    // Returns the persons role in the system.
    public abstract String getRoleName();
}
