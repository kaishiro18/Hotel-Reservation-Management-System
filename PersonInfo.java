import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

abstract class PersonInfo {
    private String name;
    private int age;
    private String address;

    public PersonInfo(String name, int age, String address) {
        this.name = name;
        this.age = age;
        this.address = address;
    }

    public String getFullName() { return name; }
    public int getAge() { return age; }
    public String getHomeAddress() { return address; }
    public void setFullName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setHomeAddress(String address) { this.address = address; }

    public abstract String getRoleName();
}
