import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class Guest extends PersonInfo {
    private final String guestId;
    private boolean isPwdGuest;

    public Guest(String guestId, String name, int age, String address, boolean isPwdGuest) {
        super(name, age, address);
        this.guestId = guestId;
        this.isPwdGuest = isPwdGuest;
    }
    public String getId() { return guestId; }
    public boolean isPwdEligible() { return isPwdGuest; }
    public void setPwd(boolean isPwdGuest) { this.isPwdGuest = isPwdGuest; }
    @Override public String getRoleName() { return "Guest"; }
}
