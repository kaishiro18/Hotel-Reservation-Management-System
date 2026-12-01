import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

public class HotelSystem {
    private final Scanner sc = new Scanner(System.in);
    private final HotelDataManager hotel = new HotelDataManager();
    private boolean isRunning = true;

    // Starts the hotel reservation program.
    public static void main(String[] args) {
        new HotelSystem().startSystem();
    }

    // Initializes the hotel data and shows the main menu.
    public void startSystem() {
        hotel.initializeHotelData();
        System.out.println("==============================================");
        System.out.println(" FOUR-STAR HOTEL RESERVATION MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        while (isRunning) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Make a Reservation");
            System.out.println("2. Log In");
            System.out.println("0. Exit");
            int choice = getIntegerInput("Choose: ", 0, 2);
            switch (choice) {
                case 1 -> createGuestReservation();
                case 2 -> employeeLogin();
                case 0 -> {
                    isRunning = false;
                    System.out.println("Thank you for using the system!");
                }
            }
        }
    }

    // ------------------- GUEST RESERVATION -------------------

    // Collects guest details, checks the dates and room, and saves the reservation.
    private void createGuestReservation() {
        System.out.println("\n--- GUEST RESERVATION ---");
        if (hotel.totalReservations >= hotel.reservationList.length) { System.out.println("Reservation storage is full."); return; }
        String name = getRequiredInput("Guest name: ");
        int age = getIntegerInput("Age: ", 0, 120);
        if (age < 18) {
            System.out.println("Guests must be at least 18 years old to make a reservation.");
            return;
        }
        String address = getRequiredInput("Address: ");
        boolean isPwdGuest = getYesNoAnswer("Are you a PWD? (yes/no): ");
        Guest guest = hotel.searchGuestByDetails(name, age, address);
        if (guest == null) {
            if (hotel.totalGuests >= hotel.guestList.length) { System.out.println("Guest storage is full."); return; }
            guest = new Guest(hotel.generateGuestId(), name, age, address, isPwdGuest);
        } else {
            // Guest declares PWD status during reservation; receptionist verifies the ID in person at check-in.
            guest.setPwd(isPwdGuest);
        }

        int numberOfGuests = getIntegerInput("Number of guests: ", 1, 100);
        LocalDate checkIn = getDateInput("Check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = getDateInput("Check-out date (YYYY-MM-DD): ");

        try {
    // Checks if the reservation dates follow the hotel rules.
            checkReservationDates(checkIn, checkOut);
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid dates: " + ex.getMessage());
            return;
        }

        System.out.println("\nROOM TYPES");
    // Shows the room types, rates, and guest capacity.
        displayRoomCategories();
        RoomCategory type = selectRoomCategory();

        if (numberOfGuests > type.getMaxGuests()) {
            System.out.println("The selected room can accommodate up to " + type.getMaxGuests() + " guest(s).");
            return;
        }

        HotelRoom room = hotel.searchAvailableRoom(type, checkIn, checkOut, null);
        if (room == null) {
            System.out.println("No " + type + " rooms are available for your selected dates.");
            return;
        }

        int nights = (int) DateHelper.calculateNights(checkIn, checkOut);
        double subtotal = type.getNightlyRate() * nights;
        boolean discountEligible = age >= 60 || isPwdGuest;
        double discount = discountEligible ? subtotal * 0.10 : 0.0;
        double finalTotal = subtotal - discount;

        RoomReservation reservation = new RoomReservation(hotel.generateReservationId(), guest, room,
                checkIn, checkOut, numberOfGuests, subtotal, discount, finalTotal,
                ReservationStatus.CONFIRMED);

        System.out.println("\n--- RESERVATION SUMMARY ---");
    // Shows the details of a reservation before confirmation.
        displayReservationDetails(reservation);
        if (!getYesNoAnswer("Would you like to confirm this reservation? (yes/no): ")) {
            System.out.println("Reservation was not saved.");
            return;
        }
        if (hotel.searchGuestById(guest.getId()) == null && !hotel.addGuest(guest)) { System.out.println("Guest storage is full; reservation was not saved."); return; }
        if (!hotel.addReservation(reservation)) { System.out.println("Reservation storage is full; reservation was not saved."); return; }
        System.out.println("\nReservation confirmed!");
        System.out.println("Guest ID: " + guest.getId());
        System.out.println("Reservation ID: " + reservation.getId());
        System.out.println("Room: " + room.getRoomNo() + " (" + type + ")");
        System.out.println("Final total: " + formatCurrency(finalTotal));
        System.out.println("Thank you for choosing our hotel!");
    }

    // Checks if the reservation dates follow the hotel rules.
    private void checkReservationDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in cannot be in the past.");
        DayOfWeek day = checkIn.getDayOfWeek();
        if (day == DayOfWeek.SUNDAY)
            throw new IllegalArgumentException("Check-in must be Monday through Saturday.");
        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        // Check-out is not a paid night; Sunday check-out is permitted.
    }

    // Shows the room types, rates, and guest capacity.
    private void displayRoomCategories() {
        for (RoomCategory t : RoomCategory.values()) {
            System.out.printf("%s - %s - %s/night - capacity %d%n",
                    t, t.getRoomDescription(), formatCurrency(t.getNightlyRate()), t.getMaxGuests());
        }
    }

    // Lets the user choose a room category.
    private RoomCategory selectRoomCategory() {
        RoomCategory[] types = RoomCategory.values();
        for (int i = 0; i < types.length; i++)
            System.out.println((i + 1) + ". " + types[i]);
        int choice = getIntegerInput("Choose room type: ", 1, types.length);
        return types[choice - 1];
    }

    // ------------------- LOGIN / ROLE MENUS -------------------

    // Checks employee login details and opens the employee menu.
    private void employeeLogin() {
        System.out.println("\n--- LOGIN ---");
        String username = getRequiredInput("Username: ");
        String password = getRequiredInput("Password: ");
        Employee employee = hotel.findEmployee(username, password);
        if (employee == null) {
            System.out.println("Invalid username/password or inactive account.");
            return;
        }
        employee.displayMenu(this, hotel); // polymorphic menu dispatch
    }

    // ------------------- MANAGER MENU -------------------

    void showManagerMenu(Manager manager) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n--- MANAGER MENU ---");
            System.out.println("1. Employee Management");
            System.out.println("2. Reservation Management");
            System.out.println("3. Room Management");
            System.out.println("4. Reports");
            System.out.println("0. Log Out");
            int choice = getIntegerInput("Choose: ", 0, 4);
            switch (choice) {
                case 1 -> manageEmployees(manager);
                case 2 -> manageReservations(true);
                case 3 -> manageRooms();
                case 4 -> generateReports();
                case 0 -> inMenu = false;
            }
        }
    }

    // Lets the manager add, view, edit, or deactivate employees.
    private void manageEmployees(Manager manager) {
        boolean menu = true;
        while (menu) {
            System.out.println("\nEMPLOYEE MANAGEMENT");
            System.out.println("1. Add Employee");
            System.out.println("2. View Employees");
            System.out.println("3. Update Employee");
            System.out.println("4. Deactivate Employee");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 4);
            switch (c) {
                case 1 -> registerEmployee();
                case 2 -> hotel.displayEmployees();
                case 3 -> editEmployeeDetails();
                case 4 -> disableEmployeeAccount(manager);
                case 0 -> menu = false;
            }
        }
    }

    // Adds a new receptionist or staff account.
    private void registerEmployee() {
        if (hotel.totalEmployees >= hotel.employeeList.length) {
            System.out.println("Employee storage is full.");
            return;
        }
        String name = getRequiredInput("Name: ");
        int age = getIntegerInput("Age: ", 18, 120);
        String address = getRequiredInput("Address: ");
        System.out.println("1. Receptionist\n2. Staff");
        int role = getIntegerInput("Position: ", 1, 2);
        String username = getRequiredInput("Username: ");
        if (hotel.isUsernameTaken(username)) {
            System.out.println("Username already exists.");
            return;
        }
        String password = getRequiredInput("Password: ");
        Employee e;
        String guestId = hotel.generateEmployeeId();
        if (role == 1)
            e = new Receptionist(guestId, name, age, address, username, password, true);
        else
            e = new Staff(guestId, name, age, address, username, password, true);
        hotel.registerEmployee(e);
        System.out.println("Employee added successfully. Employee ID: " + guestId);
    }

    // Changes the selected employee information.
    private void editEmployeeDetails() {
        Employee e = selectEmployee();
        if (e == null) return;
        e.setFullName(getRequiredInput("New name: "));
        e.setAge(getIntegerInput("New age: ", 18, 120));
        e.setHomeAddress(getRequiredInput("New address: "));
        System.out.println("Employee information updated successfully.");
    }

    // Deactivates an employee account without deleting its record.
    private void disableEmployeeAccount(Manager currentManager) {
        Employee e = selectEmployee();
        if (e == null) return;
        if (e == currentManager) {
            System.out.println("You cannot deactivate your own account while logged in.");
            return;
        }
        if (!getYesNoAnswer("Deactivate " + e.getFullName() + " (yes/no)? ")) return;
        e.setActive(false);
        System.out.println("Employee account deactivated successfully.");
    }

    // Finds an employee using their ID.
    private Employee selectEmployee() {
        hotel.displayEmployees();
        String guestId = getRequiredInput("Enter Employee ID: ");
        Employee e = hotel.searchEmployeeById(guestId);
        if (e == null) System.out.println("Employee not found.");
        return e;
    }

    // ------------------- RESERVATION MANAGEMENT -------------------

    // Shows reservation options available to the manager or receptionist.
    private void manageReservations(boolean managerAccess) {
        boolean menu = true;
        while (menu) {
            System.out.println("\nRESERVATION MANAGEMENT");
            System.out.println("1. View Reservations");
            System.out.println("2. Update Reservation");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. Check-in Guest");
            System.out.println("5. Check-out Guest");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 5);
            switch (c) {
                case 1 -> hotel.displayReservations();
                case 2 -> editReservation();
                case 3 -> cancelBooking();
                case 4 -> processGuestCheckIn();
                case 5 -> processGuestCheckOut();
                case 0 -> menu = false;
            }
        }
    }

    // Changes the dates, room, or guest count of a reservation.
    private void editReservation() {
        RoomReservation r = selectReservation();
        if (r == null || r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservations can be updated.");
            return;
        }
        LocalDate newIn = getDateInput("New check-in (YYYY-MM-DD): ");
        LocalDate newOut = getDateInput("New check-out (YYYY-MM-DD): ");
        int guestList = getIntegerInput("New number of guests: ", 1, 100);
        RoomCategory type = selectRoomCategory();
        try {
    // Checks if the reservation dates follow the hotel rules.
            checkReservationDates(newIn, newOut);
            if (guestList > type.getMaxGuests()) throw new IllegalArgumentException("Guest count exceeds capacity.");
            HotelRoom newRoom = hotel.searchAvailableRoom(type, newIn, newOut, r);
            if (newRoom == null) throw new IllegalArgumentException("No room is available for those dates.");
            int nights = (int) DateHelper.calculateNights(newIn, newOut);
            double subtotal = type.getNightlyRate() * nights;
            boolean eligible = r.getGuest().getAge() >= 60 || r.getGuest().isPwdEligible();
            double discount = eligible ? subtotal * 0.10 : 0;
            r.update(newRoom, newIn, newOut, guestList, subtotal, discount, subtotal - discount);
            System.out.println("Reservation updated successfully.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Update failed: " + ex.getMessage());
        }
    }

    // Cancels a confirmed reservation.
    private void cancelBooking() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservations can be cancelled.");
            return;
        }
        if (getYesNoAnswer("Cancel reservation " + r.getId() + " (yes/no)? ")) {
            r.setRoomState(ReservationStatus.CANCELLED);
            System.out.println("Reservation cancelled successfully. The reserved dates are now available.");
        }
    }

    // Checks in a guest with a confirmed reservation.
    private void processGuestCheckIn() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservations can be checked in.");
            return;
        }
        if (!LocalDate.now().equals(r.getCheckIn())) {
            System.out.println("Check-in can only be recorded on the reservation's check-in date.");
            return;
        }
        r.setRoomState(ReservationStatus.CHECKED_IN);
        r.getRoom().setRoomState(RoomAvailability.OCCUPIED);
        System.out.println("Guest checked in successfully. Room status is now OCCUPIED.");
    }

    // Checks out a guest who is currently checked in.
    private void processGuestCheckOut() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CHECKED_IN) {
            System.out.println("Only checked-in guests can be checked out.");
            return;
        }
        r.setRoomState(ReservationStatus.COMPLETED);
        r.getRoom().setRoomState(RoomAvailability.CLEANING);
        System.out.println("Guest checked out successfully. Reservation completed and room marked CLEANING.");
    }

    // Finds a reservation using its ID.
    private RoomReservation selectReservation() {
        hotel.displayReservations();
        String guestId = getRequiredInput("Enter Reservation ID: ");
        RoomReservation r = hotel.findReservationById(guestId);
        if (r == null) System.out.println("Reservation not found.");
        return r;
    }

    // ------------------- ROOM MANAGEMENT -------------------

    // Shows the room management options.
    private void manageRooms() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nHOTEL ROOM MANAGEMENT");
            System.out.println("1. Add Room");
            System.out.println("2. View Rooms");
            System.out.println("3. Update Room");
            System.out.println("4. Delete Room");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 4);
            switch (c) {
                case 1 -> registerRoom();
                case 2 -> hotel.displayRooms();
                case 3 -> editRoomDetails();
                case 4 -> removeRoomRecord();
                case 0 -> menu = false;
            }
        }
    }

    // Adds a new room to the hotel records.
    private void registerRoom() {
        if (hotel.totalRooms >= hotel.roomList.length) {
            System.out.println("Room storage is full.");
            return;
        }
        String number = getRequiredInput("HotelRoom number: ");
        if (hotel.findRoomByNumber(number) != null) {
            System.out.println("This room number already exists.");
            return;
        }
        RoomCategory type = selectRoomCategory();
        hotel.registerRoom(new HotelRoom(number, type, RoomAvailability.AVAILABLE));
        System.out.println("Room added successfully.");
    }

    // Changes the selected room details.
    private void editRoomDetails() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        System.out.println("1. Change room type\n2. Change status");
        int c = getIntegerInput("Choose: ", 1, 2);
        if (c == 1) {
            RoomCategory newType = selectRoomCategory();
            if (!hotel.roomCategoryChangeFitsReservations(room, newType)) { System.out.println("Cannot change type: an existing reservation exceeds the new room capacity."); return; }
            room.setRoomCategory(newType);
            System.out.println("Room type updated successfully.");
        } else {
            RoomAvailability status = selectRoomStatus();
            if (status == RoomAvailability.OCCUPIED && !hotel.hasCheckedInGuest(room)) {
                System.out.println("This room cannot be marked OCCUPIED because it has no checked-in guest.");
                return;
            }
            if (status == RoomAvailability.AVAILABLE && hotel.isRoomBookedOrUnavailableToday(room)) {
                System.out.println("This room cannot be marked AVAILABLE because it is reserved or occupied today.");
                return;
            }
            if (status == RoomAvailability.MAINTENANCE && hotel.isRoomBookedOrUnavailableToday(room)) {
                System.out.println("This room cannot be marked MAINTENANCE because it is reserved or occupied today.");
                return;
            }
            room.setRoomState(status);
            System.out.println("Room status updated successfully.");
        }
    }

    // Removes a room when the restrictions allow it.
    private void removeRoomRecord() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        if (hotel.hasAnyActiveBooking(room) || hotel.roomHasAnyReservationHistory(room) || hotel.roomHasFutureMaintenance(room) || room.getRoomState() == RoomAvailability.OCCUPIED
                || room.getRoomState() == RoomAvailability.MAINTENANCE) {
            System.out.println("This room cannot be deleted because it has existing reservations, is occupied, or has scheduled maintenance.");
            return;
        }
        if (getYesNoAnswer("Delete room " + room.getRoomNo() + " (yes/no)? ")) {
            hotel.deleteRoomFromList(room);
            System.out.println("Room deleted successfully.");
        }
    }

    // Finds a room using its room number.
    private HotelRoom selectRoom() {
        hotel.displayRooms();
        String number = getRequiredInput("Enter room number: ");
        HotelRoom room = hotel.findRoomByNumber(number);
        if (room == null) System.out.println("Room not found.");
        return room;
    }

    // Lets the user choose a room status.
    private RoomAvailability selectRoomStatus() {
        RoomAvailability[] statuses = RoomAvailability.values();
        for (int i = 0; i < statuses.length; i++) System.out.println((i + 1) + ". " + statuses[i]);
        int c = getIntegerInput("Choose status: ", 1, statuses.length);
        return statuses[c - 1];
    }

    // ------------------- RECEPTIONIST MENU -------------------

    void receptionistMenu(Receptionist receptionist) {
        boolean menu = true;
        while (menu) {
            System.out.println("\n--- RECEPTIONIST MENU ---");
            System.out.println("1. Reservation Management");
            System.out.println("2. Guest Information");
            System.out.println("3. Room Status Management");
            System.out.println("0. Log Out");
            int c = getIntegerInput("Choose: ", 0, 3);
            switch (c) {
                case 1 -> manageReservations(false);
                case 2 -> manageGuests();
                case 3 -> manageRoomStatus(false);
                case 0 -> menu = false;
            }
        }
    }

    // Shows guest management options.
    private void manageGuests() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nGUEST INFORMATION");
            System.out.println("1. Add Guest");
            System.out.println("2. View Guests");
            System.out.println("3. Update Guest");
            System.out.println("4. Delete Guest");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 4);
            switch (c) {
                case 1 -> registerGuest();
                case 2 -> hotel.displayGuests();
                case 3 -> editGuestDetails();
                case 4 -> removeGuestRecord();
                case 0 -> menu = false;
            }
        }
    }

    // Adds a guest record after checking for duplicates.
    private void registerGuest() {
        if (hotel.totalGuests >= hotel.guestList.length) {
            System.out.println("Guest storage is full.");
            return;
        }
        String name = getRequiredInput("Name: ");
        int age = getIntegerInput("Age: ", 18, 120);
        String address = getRequiredInput("Address: ");
        Guest existing = hotel.searchGuestByDetails(name, age, address);
        if (existing != null) { System.out.println("This guest is already registered. Existing Guest ID: " + existing.getId()); return; }
        boolean isPwdGuest = getYesNoAnswer("Are you a PWD? (yes/no): ");
        Guest guest = new Guest(hotel.generateGuestId(), name, age, address, isPwdGuest);
        if (hotel.addGuest(guest)) System.out.println("Guest added successfully. Guest ID: " + guest.getId());
        else System.out.println("Guest storage is full.");
    }

    // Changes guest details when the guest has no active reservation.
    private void editGuestDetails() {
        Guest g = selectGuest();
        if (g == null) return;
        if (hotel.guestHasActiveBooking(g)) { System.out.println("Cannot edit guest details while they have an active reservation."); return; }
        g.setFullName(getRequiredInput("New name: "));
        g.setAge(getIntegerInput("New age: ", 18, 120));
        g.setHomeAddress(getRequiredInput("New address: "));
        g.setPwd(getYesNoAnswer("Are you a PWD? (yes/no): "));
        System.out.println("Guest information updated successfully.");
    }

    // Removes a guest record when it has no reservation history.
    private void removeGuestRecord() {
        Guest g = selectGuest();
        if (g == null) return;
        if (hotel.guestHasActiveBooking(g) || hotel.guestHasAnyReservationHistory(g)) {
            System.out.println("This guest cannot be deleted because reservation records are linked to their account.");
            return;
        }
        if (getYesNoAnswer("Delete guest " + g.getFullName() + " (yes/no)? ")) {
            hotel.deleteGuestFromList(g);
            System.out.println("Guest record deleted successfully.");
        }
    }

    // Finds a guest using their ID.
    private Guest selectGuest() {
        hotel.displayGuests();
        String guestId = getRequiredInput("Enter Guest ID: ");
        Guest g = hotel.searchGuestById(guestId);
        if (g == null) System.out.println("Guest not found.");
        return g;
    }

    // ------------------- ROOM STATUS / STAFF -------------------

    // Lets the manager or staff view and manage room status.
    private void manageRoomStatus(boolean staffAccess) {
        boolean menu = true;
        while (menu) {
            System.out.println("\nROOM STATUS");
            System.out.println("1. View Room Status");
            System.out.println("2. Update Room Status");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 2);
            switch (c) {
                case 1 -> hotel.displayRooms();
                case 2 -> changeRoomStatus();
                case 0 -> menu = false;
            }
        }
    }

    // Changes a room status after checking the booking situation.
    private void changeRoomStatus() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        RoomAvailability status = selectRoomStatus();
        if (status == RoomAvailability.OCCUPIED && !hotel.hasCheckedInGuest(room)) {
            System.out.println("This room cannot be marked OCCUPIED because it has no checked-in guest.");
            return;
        }
        if ((status == RoomAvailability.AVAILABLE || status == RoomAvailability.MAINTENANCE)
                && hotel.isRoomBookedOrUnavailableToday(room)) {
            System.out.println("The selected room status conflicts with today's reservation or occupancy.");
            return;
        }
        room.setRoomState(status);
        System.out.println("Room status updated successfully.");
    }

    void staffMenu(Staff staff) {
        boolean menu = true;
        while (menu) {
            System.out.println("\n--- STAFF MENU ---");
            System.out.println("1. Room Status Management");
            System.out.println("2. Room Maintenance and Cleaning");
            System.out.println("3. View Reservation Schedule");
            System.out.println("0. Log Out");
            int c = getIntegerInput("Choose: ", 0, 3);
            switch (c) {
                case 1 -> hotel.displayRooms();
                case 2 -> handleStaffRoomTasks();
                case 3 -> hotel.displayReservations();
                case 0 -> menu = false;
            }
        }
    }

    // Opens the staff maintenance and cleaning options.
    private void handleStaffRoomTasks() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nROOM MAINTENANCE / CLEANING");
            System.out.println("1. Schedule Maintenance");
            System.out.println("2. Mark Cleaning / Cleaned");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 2);
            switch (c) {
                case 1 -> addRoomMaintenance();
                case 2 -> markRoomAsClean();
                case 0 -> menu = false;
            }
        }
    }

    // Schedules maintenance for a room on a valid date.
    private void addRoomMaintenance() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        LocalDate date = getDateInput("Maintenance date (YYYY-MM-DD): ");
        if (date.isBefore(LocalDate.now())) { System.out.println("Maintenance date cannot be in the past."); return; }
        if (!room.hasMaintenanceCapacity()) { System.out.println("This room has reached its maintenance limit. No more maintenance records can be added."); return; }
        String reason = getRequiredInput("Reason: ");
        if (hotel.hasReservationOnDate(room, date) || (date.equals(LocalDate.now()) && room.getRoomState() == RoomAvailability.OCCUPIED)) {
            System.out.println("Maintenance cannot be scheduled on this date because the room is reserved or occupied.");
            return;
        }
        if (getYesNoAnswer("Would you like to confirm this maintenance schedule? (yes/no): ")) {
            try { room.addMaintenance(date, reason);
                if (date.equals(LocalDate.now())) room.setRoomState(RoomAvailability.MAINTENANCE);
                System.out.println("Maintenance scheduled successfully.");
            } catch (IllegalStateException ex) { System.out.println("Could not schedule maintenance: " + ex.getMessage()); }
        }
    }

    // Marks a room as being cleaned or as cleaned.
    private void markRoomAsClean() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        System.out.println("1. Cleaning in progress\n2. Cleaned");
        int c = getIntegerInput("Choose: ", 1, 2);
        if (c == 1) {
            room.setRoomState(RoomAvailability.CLEANING);
            System.out.println("Room status changed to CLEANING.");
        } else {
            if (hotel.isRoomBookedOrUnavailableToday(room) || hotel.isRoomUnderMaintenanceToday(room)) {
                room.setRoomState(RoomAvailability.SCHEDULED);
                System.out.println("Room cleaning is complete, but the room remains unavailable because of a reservation or maintenance schedule.");
            } else {
                room.setRoomState(RoomAvailability.AVAILABLE);
                System.out.println("Room status changed to AVAILABLE.");
            }
        }
    }

    // ------------------- REPORTS -------------------

    // Lets the user view reservation, room, and employee reports.
    private void generateReports() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nREPORTS");
            System.out.println("1. Reservation Report");
            System.out.println("2. Room Status Report");
            System.out.println("3. Employee Report");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 3);
            switch (c) {
                case 1 -> hotel.displayReservations();
                case 2 -> hotel.displayRooms();
                case 3 -> hotel.displayEmployees();
                case 0 -> menu = false;
            }
        }
    }

    // ------------------- INPUT HELPERS / DISPLAY -------------------

    // Shows the details of a reservation before confirmation.
    private void displayReservationDetails(RoomReservation r) {
        System.out.println("Reservation ID: " + r.getId());
        System.out.println("Guest: " + r.getGuest().getFullName() + " (" + r.getGuest().getId() + ")");
        System.out.println("Room: " + r.getRoom().getRoomNo() + " - " + r.getRoom().getRoomCategory());
        System.out.println("Check-in: " + r.getCheckIn());
        System.out.println("Check-out: " + r.getCheckOut());
        System.out.println("Guests: " + r.getNumberOfGuests());
        System.out.println("Subtotal: " + formatCurrency(r.getSubtotal()));
        System.out.println("Discount: " + formatCurrency(r.getDiscount()));
        System.out.println("Final total: " + formatCurrency(r.getFinalTotal()));
        System.out.println("Status: " + r.getRoomState());
    }

    // Keeps asking until a number within the allowed range is entered.
    private int getIntegerInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) return n;
                System.out.println("Please enter a number between " + min + " to " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input. Please try again.");
            }
        }
    }

    // Keeps asking until non-empty text is entered.
    private String getRequiredInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be left blank.");
        }
    }

    // Accepts yes or no answers.
    private boolean getYesNoAnswer(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim().toLowerCase();
            if (value.equals("yes") || value.equals("y")) return true;
            if (value.equals("no") || value.equals("n")) return false;
            System.out.println("Please enter yes or no.");
        }
    }

    // Keeps asking until a valid date is entered.
    private LocalDate getDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Please use YYYY-MM-DD.");
            }
        }
    }

    static String formatCurrency(double amount) {
        return String.format(Locale.US, "PHP %.2f", amount);
    }
}
