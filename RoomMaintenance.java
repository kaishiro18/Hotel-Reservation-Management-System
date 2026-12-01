import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class RoomMaintenance {
    private final LocalDate date;
    private final String reason;
    // Creates a maintenance record for a room.
    public RoomMaintenance(LocalDate date, String reason) {
        this.date = date;
        this.reason = reason;
    }
    // Returns the maintenance date.
    public LocalDate getMaintenanceDate() { return date; }
    @Override public String toString() { return date + " - " + reason; }
}
