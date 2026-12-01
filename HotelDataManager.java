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

    // Sets up the rooms and default employee accounts.
    public void initializeHotelData() {
        // 8 Standard rooms
        for (int i = 101; i <= 108; i++)
    // Stores a room if the room list has space.
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.STANDARD, RoomAvailability.AVAILABLE));

        // 6 VIP rooms
        for (int i = 201; i <= 206; i++)
    // Stores a room if the room list has space.
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.VIP, RoomAvailability.AVAILABLE));

        // 4 VVIP rooms
        for (int i = 301; i <= 304; i++)
    // Stores a room if the room list has space.
            registerRoom(new HotelRoom(String.valueOf(i), RoomCategory.VVIP, RoomAvailability.AVAILABLE));

    // Stores an employee if the employee list has space.
        registerEmployee(new Manager("E200", "System Manager", 35, "HotelDataManager Address", "manager", "1234", true));
    // Stores an employee if the employee list has space.
        registerEmployee(new Receptionist("E201", "Front Desk", 25, "HotelDataManager Address", "receptionist", "1234", true));
    // Stores an employee if the employee list has space.
        registerEmployee(new Staff("E202", "HotelDataManager Staff", 25, "HotelDataManager Address", "staff", "1234", true));
    }

    // Creates the next guest ID.
    public String generateGuestId() { return "G" + guestSequence++; }
    // Creates the next employee ID.
    public String generateEmployeeId() { return "E" + employeeSequence++; }
    // Creates the next reservation ID.
    public String generateReservationId() { return "R" + reservationSequence++; }

    // Stores a room if the room list has space.
    public void registerRoom(HotelRoom r) { if (totalRooms < roomList.length) roomList[totalRooms++] = r; }
    // Stores a guest and returns whether it was successful.
    public boolean addGuest(Guest g) { if (totalGuests >= guestList.length) return false; guestList[totalGuests++] = g; return true; }
    // Stores an employee if the employee list has space.
    public void registerEmployee(Employee e) { if (totalEmployees < employeeList.length) employeeList[totalEmployees++] = e; }
    // Stores a reservation and returns whether it was successful.
    public boolean addReservation(RoomReservation r) { if (totalReservations >= reservationList.length) return false; reservationList[totalReservations++] = r; return true; }

    // Finds a guest using their name, age, and address.
    public Guest searchGuestByDetails(String name, int age, String address) {
        for (int i = 0; i < totalGuests; i++)
            if (guestList[i].getFullName().equalsIgnoreCase(name) && guestList[i].getAge() == age
                    && guestList[i].getHomeAddress().equalsIgnoreCase(address)) return guestList[i];
        return null;
    }
    // Finds a guest using their ID.
    public Guest searchGuestById(String guestId) {
        for (int i = 0; i < totalGuests; i++) if (guestList[i].getId().equalsIgnoreCase(guestId)) return guestList[i];
        return null;
    }
    // Checks the employee list for matching login details.
    public Employee findEmployee(String username, String password) {
        for (int i = 0; i < totalEmployees; i++) if (employeeList[i].checkLoginCredentials(username, password)) return employeeList[i];
        return null;
    }
    // Finds an employee using their ID.
    public Employee searchEmployeeById(String employeeId) {
        for (int i = 0; i < totalEmployees; i++) if (employeeList[i].getEmployeeId().equalsIgnoreCase(employeeId)) return employeeList[i];
        return null;
    }
    // Checks if a username is already in use.
    public boolean isUsernameTaken(String username) {
        for (int i = 0; i < totalEmployees; i++)
            if (employeeList[i].getUsername().equalsIgnoreCase(username)) return true;
        return false;
    }
    // Finds a reservation using its ID.
    public RoomReservation findReservationById(String reservationId) {
        for (int i = 0; i < totalReservations; i++) if (reservationList[i].getId().equalsIgnoreCase(reservationId)) return reservationList[i];
        return null;
    }
    // Finds a room using its room number.
    public HotelRoom findRoomByNumber(String number) {
        for (int i = 0; i < totalRooms; i++) if (roomList[i].getRoomNo().equalsIgnoreCase(number)) return roomList[i];
        return null;
    }

    // Finds a room of the selected type that is free for the dates.
    public HotelRoom searchAvailableRoom(RoomCategory type, LocalDate start, LocalDate end, RoomReservation ignored) {
        for (int i = 0; i < totalRooms; i++) {
            HotelRoom room = roomList[i];
            if (room.getRoomCategory() != type) continue;
            if (room.getRoomState() == RoomAvailability.CLEANING || room.getRoomState() == RoomAvailability.SCHEDULED || room.getRoomState() == RoomAvailability.MAINTENANCE || room.getRoomState() == RoomAvailability.OCCUPIED) continue;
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

    // Checks if maintenance falls within the selected dates.
    public boolean hasScheduledMaintenance(HotelRoom room, LocalDate start, LocalDate end) {
        for (LocalDate d = start; d.isBefore(end); d = d.plusDays(1))
            if (room.hasMaintenanceOn(d)) return true;
        return false;
    }
    // Checks if the room has maintenance scheduled for today.
    public boolean isRoomUnderMaintenanceToday(HotelRoom room) { return room.hasMaintenanceOn(LocalDate.now()); }
    // Checks if a room is reserved or has maintenance on a date.
    public boolean hasReservationOnDate(HotelRoom room, LocalDate date) {
        for (int i = 0; i < totalReservations; i++) {
            RoomReservation r = reservationList[i];
            if (r.getRoom() == room && (r.getRoomState() == ReservationStatus.CONFIRMED
                    || r.getRoomState() == ReservationStatus.CHECKED_IN)
                    && !date.isBefore(r.getCheckIn()) && date.isBefore(r.getCheckOut())) return true;
        }
        return room.hasMaintenanceOn(date);
    }
    // Checks if the room has a confirmed or checked-in reservation.
    public boolean hasActiveBooking(HotelRoom room) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getRoom() == room && (reservationList[i].getRoomState() == ReservationStatus.CONFIRMED
                    || reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN)) return true;
        return false;
    }
    // Checks whether the room has an active booking.
    public boolean hasAnyActiveBooking(HotelRoom room) { return hasActiveBooking(room); }
    // Checks if the room is blocked today by a booking or maintenance.
    public boolean isRoomBookedOrUnavailableToday(HotelRoom room) { return hasReservationOnDate(room, LocalDate.now()); }
    // Checks if the room has a guest who has checked in.
    public boolean hasCheckedInGuest(HotelRoom room) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getRoom() == room && reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN) return true;
        return false;
    }
    // Checks if the guest has a confirmed or checked-in reservation.
    public boolean guestHasActiveBooking(Guest g) {
        for (int i = 0; i < totalReservations; i++)
            if (reservationList[i].getGuest() == g && (reservationList[i].getRoomState() == ReservationStatus.CONFIRMED
                    || reservationList[i].getRoomState() == ReservationStatus.CHECKED_IN)) return true;
        return false;
    }

    // Checks if the room has any reservation records.
    public boolean roomHasAnyReservationHistory(HotelRoom room) {
        for (int i=0;i<totalReservations;i++) if (reservationList[i].getRoom()==room) return true;
        return false;
    }
    // Checks if the guest has any reservation records.
    public boolean guestHasAnyReservationHistory(Guest guest) {
        for (int i=0;i<totalReservations;i++) if (reservationList[i].getGuest()==guest) return true;
        return false;
    }
    // Checks if the room has maintenance scheduled today or later.
    public boolean roomHasFutureMaintenance(HotelRoom room) {
        return room.hasMaintenanceOnOrAfter(LocalDate.now());
    }
    // Checks if the room has maintenance within the selected dates.
    public boolean roomHasMaintenanceBetween(HotelRoom room, LocalDate start, LocalDate end) {
        return hasScheduledMaintenance(room,start,end);
    }
    // Checks if current bookings fit the new room capacity.
    public boolean roomCategoryChangeFitsReservations(HotelRoom room, RoomCategory newType) {
        for (int i=0;i<totalReservations;i++) {
            RoomReservation r=reservationList[i];
            if (r.getRoom()==room && (r.getRoomState()==ReservationStatus.CONFIRMED || r.getRoomState()==ReservationStatus.CHECKED_IN)
                    && r.getNumberOfGuests()>newType.getMaxGuests()) return false;
        }
        return true;
    }

    // Removes the room from the room list.
    public void deleteRoomFromList(HotelRoom room) {
        for (int i = 0; i < totalRooms; i++) if (roomList[i] == room) {
            for (int j = i; j < totalRooms - 1; j++) roomList[j] = roomList[j + 1];
            roomList[--totalRooms] = null;
            return;
        }
    }
    // Removes the guest from the guest list.
    public void deleteGuestFromList(Guest guest) {
        for (int i = 0; i < totalGuests; i++) if (guestList[i] == guest) {
            for (int j = i; j < totalGuests - 1; j++) guestList[j] = guestList[j + 1];
            guestList[--totalGuests] = null;
            return;
        }
    }

    // Shows all rooms and their maintenance schedules.
    public void displayRooms() {
        System.out.println("\nROOMS");
        if (totalRooms == 0) System.out.println("No rooms have been registered.");
        for (int i = 0; i < totalRooms; i++) {
            System.out.println(roomList[i]);
            roomList[i].displayMaintenanceSchedule();
        }
    }
    // Shows all registered guests.
    public void displayGuests() {
        System.out.println("\nGUESTS");
        if (totalGuests == 0) System.out.println("No guests have been registered.");
        for (int i = 0; i < totalGuests; i++)
            System.out.println(guestList[i].getId() + " | " + guestList[i].getFullName() + " | Age "
                    + guestList[i].getAge() + " | PWD: " + (guestList[i].isPwdEligible() ? "Yes" : "No"));
    }
    // Shows all registered employees.
    public void displayEmployees() {
        System.out.println("\nEMPLOYEES");
        if (totalEmployees == 0) System.out.println("No employees have been registered.");
        for (int i = 0; i < totalEmployees; i++) System.out.println(employeeList[i]);
    }
    // Shows all reservation records.
    public void displayReservations() {
        System.out.println("\nRESERVATIONS");
        if (totalReservations == 0) System.out.println("No reservations have been recorded.");
        for (int i = 0; i < totalReservations; i++) System.out.println(reservationList[i]);
    }
}
