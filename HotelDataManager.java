import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class HotelDataManager {
    final HotelRoom[] roomList = new HotelRoom[100];
    int totalRooms = 0;
    final Guest[] guestList = new Guest[200];
    int totalGuests = 0;
    final Employee[] employeeList = new Employee[100];
    int totalEmployees = 0;
    final RoomReservation[] reservationList = new RoomReservation[500];
    int totalReservations = 0;

    private int guestSequence = 1001;
    private int employeeSequence = 203;
    private int reservationSequence = 5001;

    public void initializeHotelData() {
        // 8 Standard rooms
        for (int i = 101; i <= 108; i++)
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.STANDARD, RoomAvailability.AVAILABLE));

        // 6 VIP rooms
        for (int i = 201; i <= 206; i++)
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.VIP, RoomAvailability.AVAILABLE));

        // 4 VVIP rooms
        for (int i = 301; i <= 304; i++)
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.VVIP, RoomAvailability.AVAILABLE));

        registerEmployee(new Manager("E200", "System Manager", 35, "HotelDataManager Address", "manager", "1234", true));
        registerEmployee(new Receptionist("E201", "Front Desk", 25, "HotelDataManager Address", "receptionist", "1234", true));
        registerEmployee(new Staff("E202", "HotelDataManager Staff", 25, "HotelDataManager Address", "staff", "1234", true));
    }

    public String generateGuestId() { return "G" + guestSequence++; }
    public String generateEmployeeId() { return "E" + employeeSequence++; }
    public String generateReservationId() { return "R" + reservationSequence++; }

    public void registerRoom(HotelRoom r) { if (totalRooms < roomList.length) roomList[totalRooms++] = r; }
    public void addGuest(Guest g) { if (totalGuests < guestList.length) guestList[totalGuests++] = g; }
    public void registerEmployee(Employee e) { if (totalEmployees < employeeList.length) employeeList[totalEmployees++] = e; }
    public void addReservation(RoomReservation r) { if (totalReservations < reservationList.length) reservationList[totalReservations++] = r; }

    public Guest searchGuestByDetails(String name, int age, String address) {
        for (int i = 0; i < totalGuests; i++)
            if (guestList[i].getFullName().equalsIgnoreCase(name) && guestList[i].getAge() == age
                    && guestList[i].getHomeAddress().equalsIgnoreCase(address)) return guestList[i];
        return null;
    }
    public Guest searchGuestById(String guestId) {
        for (int i = 0; i < totalGuests; i++) if (guestList[i].getId().equalsIgnoreCase(guestId)) return guestList[i];
        return null;
    }
    public Employee findEmployee(String username, String password) {
        for (int i = 0; i < totalEmployees; i++) if (employeeList[i].checkLoginCredentials(username, password)) return employeeList[i];
        return null;
    }
    public Employee searchEmployeeById(String employeeId) {
        for (int i = 0; i < totalEmployees; i++) if (employeeList[i].getEmployeeId().equalsIgnoreCase(employeeId)) return employeeList[i];
        return null;
    }
    public boolean isUsernameTaken(String username) {
        for (int i = 0; i < totalEmployees; i++)
            if (employeeList[i].getUsername().equalsIgnoreCase(username)) return true;
        return false;
    }
    public RoomReservation findReservationById(String reservationId) {
        for (int i = 0; i < totalReservations; i++) if (reservationList[i].getId().equalsIgnoreCase(reservationId)) return reservationList[i];
        return null;
    }
    public HotelRoom findRoomByNumber(String number) {
        for (int i = 0; i < totalRooms; i++) if (roomList[i].getRoomNo().equalsIgnoreCase(number)) return roomList[i];
        return null;
    }

    public HotelRoom searchAvailableRoom(RoomCategory type, LocalDate start, LocalDate end, RoomReservation ignored) {
        for (int i = 0; i < totalRooms; i++) {
            HotelRoom room = roomList[i];
            if (room.getRoomCategory() != type) continue;
            if (room.getRoomState() == RoomAvailability.MAINTENANCE && hasScheduledMaintenance(room, start, end)) continue;
            if (hasScheduledMaintenance(room, start, end)) continue;
            boolean conflict = false;
            for (int j = 0; j < totalReservations; j++) {
                RoomReservation r = reservationList[j];
                if (r == ignored) continue;
                if (r.getRoom() == room && (r.getRoomState() == ReservationStatus.CONFIRMED
                        || r.getRoomState() == ReservationStatus.CHECKED_IN) && r.datesOverlap(start, end)) {
                    conflict = true;
                    break;
                }
            }
            if (!conflict) return room;
        }
        return null;
    }

    public boolean hasScheduledMaintenance(HotelRoom room, LocalDate start, LocalDate end) {
        for (LocalDate d = start; d.isBefore(end); d = d.plusDays(1))
            if (room.hasMaintenanceOn(d)) return true;
        return false;
    }
    public boolean isRoomUnderMaintenanceToday(HotelRoom room) { return room.hasMaintenanceOn(LocalDate.now()); }
    public boolean hasReservationOnDate(HotelRoom room, LocalDate date) {
        for (int i = 0; i < totalReservations; i++) {
            RoomReservation r = reservationList[i];
            if (r.getRoom() == room && (r.getRoomState() == ReservationStatus.CONFIRMED
                    || r.getRoomState() == ReservationStatus.CHECKED_IN)
                    && !date.isBefore(r.getCheckIn()) && date.isBefore(r.getCheckOut())) return true;
        }
        return room.hasMaintenanceOn(date);
    }
    public boolean hasActiveBooking(HotelRoom room) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getRoom() == room && (reservationList[i].getRoomState() == ReservationStatus.CONFIRMED
                    || reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN)) return true;
        return false;
    }
    public boolean hasAnyActiveBooking(HotelRoom room) { return hasActiveBooking(room); }
    public boolean isRoomBookedOrUnavailableToday(HotelRoom room) { return hasReservationOnDate(room, LocalDate.now()); }
    public boolean hasCheckedInGuest(HotelRoom room) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getRoom() == room && reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN) return true;
        return false;
    }
    public boolean guestHasActiveBooking(Guest g) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getGuest() == g && (reservationList[i].getRoomState() == ReservationStatus.CONFIRMED
                    || reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN)) return true;
        return false;
    }
    public void deleteRoomFromList(HotelRoom room) {
        for (int i = 0; i < totalRooms; i++) if (roomList[i] == room) {
            for (int j = i; j < totalRooms - 1; j++) roomList[j] = roomList[j + 1];
            roomList[--totalRooms] = null;
            return;
        }
    }
    public void deleteGuestFromList(Guest guest) {
        for (int i = 0; i < totalGuests; i++) if (guestList[i] == guest) {
            for (int j = i; j < totalGuests - 1; j++) guestList[j] = guestList[j + 1];
            guestList[--totalGuests] = null;
            return;
        }
    }

    public void displayRooms() {
        System.out.println("\nROOMS");
        if (totalRooms == 0) System.out.println("No roomList.");
        for (int i = 0; i < totalRooms; i++) {
            System.out.println(roomList[i]);
            roomList[i].displayMaintenanceSchedule();
        }
    }
    public void displayGuests() {
        System.out.println("\nGUESTS");
        if (totalGuests == 0) System.out.println("No guestList.");
        for (int i = 0; i < totalGuests; i++)
            System.out.println(guestList[i].getId() + " | " + guestList[i].getFullName() + " | Age "
                    + guestList[i].getAge() + " | PWD " + guestList[i].isPwdEligible());
    }
    public void displayEmployees() {
        System.out.println("\nEMPLOYEES");
        if (totalEmployees == 0) System.out.println("No employeeList.");
        for (int i = 0; i < totalEmployees; i++) System.out.println(employeeList[i]);
    }
    public void displayReservations() {
        System.out.println("\nRESERVATIONS");
        if (totalReservations == 0) System.out.println("No reservationList.");
        for (int i = 0; i < totalReservations; i++) System.out.println(reservationList[i]);
    }
}
