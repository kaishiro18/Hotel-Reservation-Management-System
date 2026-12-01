import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

enum RoomCategory {
    STANDARD("Single bed, WiFi, aircon, CR", 500.0, 1),
    VIP("Double bed, TV, WiFi, aircon, tub and shower, CR", 1000.0, 2),
    VVIP("King bed, TV, karaoke, WiFi, aircon, tub and shower, CR", 1500.0, 3);

    private final String description;
    private final double rate;
    private final int capacity;
    RoomCategory(String description, double rate, int capacity) {
        this.description = description;
        this.rate = rate;
        this.capacity = capacity;
    }
    // Returns the room description.
    public String getRoomDescription() { return description; }
    // Returns the nightly rate.
    public double getNightlyRate() { return rate; }
    // Returns the maximum guest capacity.
    public int getMaxGuests() { return capacity; }
}
