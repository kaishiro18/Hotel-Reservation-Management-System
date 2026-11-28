import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class HotelRoom {
    private String roomNumber;
    private RoomCategory type;
    private RoomAvailability status;
    private final RoomMaintenance[] maintenanceList = new RoomMaintenance[20];
    private int totalMaintenance = 0;

    public HotelRoom(String roomNumber, RoomCategory type, RoomAvailability status) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.status = status;
    }
    public String getRoomNo() { return roomNumber; }
    public RoomCategory getRoomCategory() { return type; }
    public RoomAvailability getRoomState() { return status; }
    public void setRoomCategory(RoomCategory type) { this.type = type; }
    public void setRoomState(RoomAvailability status) { this.status = status; }
    public void addMaintenance(LocalDate date, String reason) {
        if (totalMaintenance < maintenanceList.length)
            maintenanceList[totalMaintenance++] = new RoomMaintenance(date, reason);
        else
            throw new IllegalStateException("RoomMaintenance list is full for this room.");
    }
    public boolean hasMaintenanceOn(LocalDate date) {
        for (int i = 0; i < totalMaintenance; i++)
            if (maintenanceList[i].getMaintenanceDate().equals(date)) return true;
        return false;
    }
    public void displayMaintenanceSchedule() {
        for (int i = 0; i < totalMaintenance; i++)
            System.out.println("  " + maintenanceList[i]);
    }
    @Override public String toString() {
        return roomNumber + " | " + type + " | " + status;
    }
}
