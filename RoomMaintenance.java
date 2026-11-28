import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class RoomMaintenance {
    private final LocalDate date;
    private final String reason;
    public RoomMaintenance(LocalDate date, String reason) {
        this.date = date;
        this.reason = reason;
    }
    public LocalDate getMaintenanceDate() { return date; }
    @Override public String toString() { return date + " - " + reason; }
}
