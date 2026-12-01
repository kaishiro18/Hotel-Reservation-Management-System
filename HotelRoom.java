import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class HotelRoom {
    private String roomNumber;
    private RoomCategory type;
    private RoomAvailability status;
    private final RoomMaintenance[] maintenanceList = new RoomMaintenance[20];
    private int totalMaintenance = 0;

    // Creates a room with its number, category, and status.
    public HotelRoom(String roomNumber, RoomCategory type, RoomAvailability status) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.status = status;
    }
    // Returns the room number.
    public String getRoomNo() { return roomNumber; }
    // Returns the room category.
    public RoomCategory getRoomCategory() { return type; }
    // Returns the current room status.
    public RoomAvailability getRoomState() { return status; }
    // Sets the room category.
    public void setRoomCategory(RoomCategory type) { this.type = type; }
    // Sets the room status.
    public void setRoomState(RoomAvailability status) { this.status = status; }
    // Checks if another maintenance record can be stored.
    public boolean hasMaintenanceCapacity() { return totalMaintenance < maintenanceList.length; }
    // Adds a maintenance record to this room.
    public void addMaintenance(LocalDate date, String reason) {
        if (totalMaintenance < maintenanceList.length)
            maintenanceList[totalMaintenance++] = new RoomMaintenance(date, reason);
        else
            throw new IllegalStateException("RoomMaintenance list is full for this room.");
    }
    // Checks if maintenance is scheduled on or after a date.
    public boolean hasMaintenanceOnOrAfter(LocalDate date) {
        for (int i=0;i<totalMaintenance;i++) if (!maintenanceList[i].getMaintenanceDate().isBefore(date)) return true;
        return false;
    }
    // Checks if maintenance is scheduled for a specific date.
    public boolean hasMaintenanceOn(LocalDate date) {
        for (int i = 0; i < totalMaintenance; i++)
            if (maintenanceList[i].getMaintenanceDate().equals(date)) return true;
        return false;
    }
    // Shows the room maintenance schedule.
    public void displayMaintenanceSchedule() {
        for (int i = 0; i < totalMaintenance; i++)
            System.out.println("  " + maintenanceList[i]);
    }
    // Returns the room details as display text.
    @Override public String toString() {
        return "Room " + roomNumber + " | " + type + " | Status: " + status;
    }
}
