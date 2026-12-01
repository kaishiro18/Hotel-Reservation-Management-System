import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class Guest extends PersonInfo {
    private final String guestId;
    private boolean isPwdGuest;

    // Creates a guest record with their details and PWD declaration.
    public Guest(String guestId, String name, int age, String address, boolean isPwdGuest) {
        super(name, age, address);
        this.guestId = guestId;
        this.isPwdGuest = isPwdGuest;
    }
    // Returns the guest ID.
    public String getId() { return guestId; }
    // Returns the guests recorded PWD status.
    public boolean isPwdEligible() { return isPwdGuest; }
    // Sets the guests recorded PWD status.
    public void setPwd(boolean isPwdGuest) { this.isPwdGuest = isPwdGuest; }
    @Override public String getRoleName() { return "Guest"; }
}
