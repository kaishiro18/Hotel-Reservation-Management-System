import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

public class HotelSystem {
    private final Scanner sc = new Scanner(System.in);
    private final HotelDataManager hotel = new HotelDataManager();
    private boolean isRunning = true;

    public static void main(String[] args) {
        new HotelSystem().startSystem();
    }

    public void startSystem() {
        hotel.initializeHotelData();
        System.out.println("==============================================");
        System.out.println(" FOUR-STAR HOTEL RESERVATION MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        while (isRunning) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Guest RoomReservation");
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

    private void createGuestReservation() {
        System.out.println("\n--- GUEST RESERVATION ---");
        String name = getRequiredInput("Guest name: ");
        int age = getIntegerInput("Age: ", 0, 120);
        if (age < 18) {
            System.out.println("Guests must be at least 18 years old to make a reservation.");
            return;
        }
        String address = getRequiredInput("Address: ");
        boolean isPwdGuest = getYesNoAnswer("PWD (yes/no): ");
        Guest guest = hotel.searchGuestByDetails(name, age, address);
        if (guest == null) {
            guest = new Guest(hotel.generateGuestId(), name, age, address, isPwdGuest);
            hotel.addGuest(guest);
        } else {
            guest.setPwd(isPwdGuest);
        }

        int numberOfGuests = getIntegerInput("Number of guestList: ", 1, 100);
        LocalDate checkIn = getDateInput("Check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = getDateInput("Check-out date (YYYY-MM-DD): ");

        try {
            checkReservationDates(checkIn, checkOut);
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid dates: " + ex.getMessage());
            return;
        }

        System.out.println("\nROOM TYPES");
        displayRoomCategories();
        RoomCategory type = selectRoomCategory();

        if (numberOfGuests > type.getMaxGuests()) {
            System.out.println("The selected room can accommodate up to " + type.getMaxGuests() + " guest(s).");
            return;
        }

        HotelRoom room = hotel.searchAvailableRoom(type, checkIn, checkOut, null);
        if (room == null) {
            System.out.println("No " + type + " room is available for all selected dates.");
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
        displayReservationDetails(reservation);
        if (!getYesNoAnswer("Confirm reservation (yes/no)? ")) {
            System.out.println("RoomReservation was not saved.");
            return;
        }
        hotel.addReservation(reservation);
        System.out.println("\nReservation confirmed!");
        System.out.println("Guest ID: " + guest.getId());
        System.out.println("RoomReservation ID: " + reservation.getId());
        System.out.println("HotelRoom: " + room.getRoomNo() + " (" + type + ")");
        System.out.println("Final total: " + formatCurrency(finalTotal));
        System.out.println("Thank you for choosing our hotel!");
    }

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

    private void displayRoomCategories() {
        for (RoomCategory t : RoomCategory.values()) {
            System.out.printf("%s - %s - %s/night - capacity %d%n",
                    t, t.getRoomDescription(), formatCurrency(t.getNightlyRate()), t.getMaxGuests());
        }
    }

    private RoomCategory selectRoomCategory() {
        RoomCategory[] types = RoomCategory.values();
        for (int i = 0; i < types.length; i++)
            System.out.println((i + 1) + ". " + types[i]);
        int choice = getIntegerInput("Choose room type: ", 1, types.length);
        return types[choice - 1];
    }

    // ------------------- LOGIN / ROLE MENUS -------------------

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
            System.out.println("2. RoomReservation Management");
            System.out.println("3. HotelDataManager HotelRoom Management");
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
        System.out.println("Employee added. ID: " + guestId);
    }

    private void editEmployeeDetails() {
        Employee e = selectEmployee();
        if (e == null) return;
        e.setFullName(getRequiredInput("New name: "));
        e.setAge(getIntegerInput("New age: ", 18, 120));
        e.setHomeAddress(getRequiredInput("New address: "));
        System.out.println("Employee updated.");
    }

    private void disableEmployeeAccount(Manager currentManager) {
        Employee e = selectEmployee();
        if (e == null) return;
        if (e == currentManager) {
            System.out.println("You cannot deactivate your own account while logged in.");
            return;
        }
        if (!getYesNoAnswer("Deactivate " + e.getFullName() + " (yes/no)? ")) return;
        e.setActive(false);
        System.out.println("Account deactivated.");
    }

    private Employee selectEmployee() {
        hotel.displayEmployees();
        String guestId = getRequiredInput("Enter Employee ID: ");
        Employee e = hotel.searchEmployeeById(guestId);
        if (e == null) System.out.println("Employee not found.");
        return e;
    }

    // ------------------- RESERVATION MANAGEMENT -------------------

    private void manageReservations(boolean managerAccess) {
        boolean menu = true;
        while (menu) {
            System.out.println("\nRESERVATION MANAGEMENT");
            System.out.println("1. View Reservations");
            System.out.println("2. Update RoomReservation");
            System.out.println("3. Cancel RoomReservation");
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

    private void editReservation() {
        RoomReservation r = selectReservation();
        if (r == null || r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservationList can be updated.");
            return;
        }
        LocalDate newIn = getDateInput("New check-in (YYYY-MM-DD): ");
        LocalDate newOut = getDateInput("New check-out (YYYY-MM-DD): ");
        int guestList = getIntegerInput("New number of guestList: ", 1, 100);
        RoomCategory type = selectRoomCategory();
        try {
            checkReservationDates(newIn, newOut);
            if (guestList > type.getMaxGuests()) throw new IllegalArgumentException("Guest count exceeds capacity.");
            HotelRoom newRoom = hotel.searchAvailableRoom(type, newIn, newOut, r);
            if (newRoom == null) throw new IllegalArgumentException("No room is available for those dates.");
            int nights = (int) DateHelper.calculateNights(newIn, newOut);
            double subtotal = type.getNightlyRate() * nights;
            boolean eligible = r.getGuest().getAge() >= 60 || r.getGuest().isPwdEligible();
            double discount = eligible ? subtotal * 0.10 : 0;
            r.update(newRoom, newIn, newOut, guestList, subtotal, discount, subtotal - discount);
            System.out.println("RoomReservation updated.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Update failed: " + ex.getMessage());
        }
    }

    private void cancelBooking() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservationList can be cancelled.");
            return;
        }
        if (getYesNoAnswer("Cancel reservation " + r.getId() + " (yes/no)? ")) {
            r.setRoomState(ReservationStatus.CANCELLED);
            System.out.println("RoomReservation cancelled. Reserved dates are released.");
        }
    }

    private void processGuestCheckIn() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CONFIRMED) {
            System.out.println("Only confirmed reservationList can be checked in.");
            return;
        }
        if (!LocalDate.now().equals(r.getCheckIn())) {
            System.out.println("Check-in can only be recorded on the reservation's check-in date.");
            return;
        }
        r.setRoomState(ReservationStatus.CHECKED_IN);
        r.getRoom().setRoomState(RoomAvailability.OCCUPIED);
        System.out.println("Guest checked in. HotelRoom marked Occupied.");
    }

    private void processGuestCheckOut() {
        RoomReservation r = selectReservation();
        if (r == null) return;
        if (r.getRoomState() != ReservationStatus.CHECKED_IN) {
            System.out.println("Only checked-in reservationList can be checked out.");
            return;
        }
        r.setRoomState(ReservationStatus.COMPLETED);
        r.getRoom().setRoomState(RoomAvailability.CLEANING);
        System.out.println("Guest checked out. RoomReservation Completed and room marked Cleaning.");
    }

    private RoomReservation selectReservation() {
        hotel.displayReservations();
        String guestId = getRequiredInput("Enter Reservation ID: ");
        RoomReservation r = hotel.findReservationById(guestId);
        if (r == null) System.out.println("RoomReservation not found.");
        return r;
    }

    // ------------------- ROOM MANAGEMENT -------------------

    private void manageRooms() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nHOTEL ROOM MANAGEMENT");
            System.out.println("1. Add HotelRoom");
            System.out.println("2. View Rooms");
            System.out.println("3. Update HotelRoom");
            System.out.println("4. Delete HotelRoom");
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

    private void registerRoom() {
        if (hotel.totalRooms >= hotel.roomList.length) {
            System.out.println("HotelRoom storage is full.");
            return;
        }
        String number = getRequiredInput("HotelRoom number: ");
        if (hotel.findRoomByNumber(number) != null) {
            System.out.println("HotelRoom number already exists.");
            return;
        }
        RoomCategory type = selectRoomCategory();
        hotel.registerRoom(new HotelRoom(number, type, RoomAvailability.AVAILABLE));
        System.out.println("HotelRoom added.");
    }

    private void editRoomDetails() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        System.out.println("1. Change room type\n2. Change status");
        int c = getIntegerInput("Choose: ", 1, 2);
        if (c == 1) {
            room.setRoomCategory(selectRoomCategory());
            System.out.println("HotelRoom type updated.");
        } else {
            RoomAvailability status = selectRoomStatus();
            if (status == RoomAvailability.OCCUPIED && !hotel.hasCheckedInGuest(room)) {
                System.out.println("Cannot mark Occupied without a checked-in reservation.");
                return;
            }
            if (status == RoomAvailability.AVAILABLE && hotel.isRoomBookedOrUnavailableToday(room)) {
                System.out.println("Cannot mark Available while a reservation or occupancy blocks the room today.");
                return;
            }
            if (status == RoomAvailability.MAINTENANCE && hotel.isRoomBookedOrUnavailableToday(room)) {
                System.out.println("Cannot mark RoomMaintenance while a reservation or occupancy blocks the room today.");
                return;
            }
            room.setRoomState(status);
            System.out.println("HotelRoom status updated.");
        }
    }

    private void removeRoomRecord() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        if (hotel.hasAnyActiveBooking(room) || room.getRoomState() == RoomAvailability.OCCUPIED
                || room.getRoomState() == RoomAvailability.MAINTENANCE) {
            System.out.println("Cannot delete: room has a booking, occupancy, or unresolved maintenance.");
            return;
        }
        if (getYesNoAnswer("Delete room " + room.getRoomNo() + " (yes/no)? ")) {
            hotel.deleteRoomFromList(room);
            System.out.println("HotelRoom deleted.");
        }
    }

    private HotelRoom selectRoom() {
        hotel.displayRooms();
        String number = getRequiredInput("Enter room number: ");
        HotelRoom room = hotel.findRoomByNumber(number);
        if (room == null) System.out.println("HotelRoom not found.");
        return room;
    }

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
            System.out.println("1. HotelDataManager RoomReservation");
            System.out.println("2. Guest Information");
            System.out.println("3. HotelDataManager HotelRoom Status");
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

    private void registerGuest() {
        if (hotel.totalGuests >= hotel.guestList.length) {
            System.out.println("Guest storage is full.");
            return;
        }
        String name = getRequiredInput("Name: ");
        int age = getIntegerInput("Age: ", 18, 120);
        String address = getRequiredInput("Address: ");
        boolean isPwdGuest = getYesNoAnswer("PWD (yes/no): ");
        Guest guest = new Guest(hotel.generateGuestId(), name, age, address, isPwdGuest);
        hotel.addGuest(guest);
        System.out.println("Guest added. ID: " + guest.getId());
    }

    private void editGuestDetails() {
        Guest g = selectGuest();
        if (g == null) return;
        g.setFullName(getRequiredInput("New name: "));
        g.setAge(getIntegerInput("New age: ", 18, 120));
        g.setHomeAddress(getRequiredInput("New address: "));
        g.setPwd(getYesNoAnswer("PWD (yes/no): "));
        System.out.println("Guest updated.");
    }

    private void removeGuestRecord() {
        Guest g = selectGuest();
        if (g == null) return;
        if (hotel.guestHasActiveBooking(g)) {
            System.out.println("Cannot delete guest with active reservation.");
            return;
        }
        if (getYesNoAnswer("Delete guest " + g.getFullName() + " (yes/no)? ")) {
            hotel.deleteGuestFromList(g);
            System.out.println("Guest deleted.");
        }
    }

    private Guest selectGuest() {
        hotel.displayGuests();
        String guestId = getRequiredInput("Enter Guest ID: ");
        Guest g = hotel.searchGuestById(guestId);
        if (g == null) System.out.println("Guest not found.");
        return g;
    }

    // ------------------- ROOM STATUS / STAFF -------------------

    private void manageRoomStatus(boolean staffAccess) {
        boolean menu = true;
        while (menu) {
            System.out.println("\nROOM STATUS");
            System.out.println("1. View HotelRoom Status");
            System.out.println("2. Update HotelRoom Status");
            System.out.println("0. Return");
            int c = getIntegerInput("Choose: ", 0, 2);
            switch (c) {
                case 1 -> hotel.displayRooms();
                case 2 -> changeRoomStatus();
                case 0 -> menu = false;
            }
        }
    }

    private void changeRoomStatus() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        RoomAvailability status = selectRoomStatus();
        if (status == RoomAvailability.OCCUPIED && !hotel.hasCheckedInGuest(room)) {
            System.out.println("Cannot mark Occupied without a checked-in reservation.");
            return;
        }
        if ((status == RoomAvailability.AVAILABLE || status == RoomAvailability.MAINTENANCE)
                && hotel.isRoomBookedOrUnavailableToday(room)) {
            System.out.println("Status conflicts with today's reservation or occupancy.");
            return;
        }
        room.setRoomState(status);
        System.out.println("HotelRoom status updated.");
    }

    void staffMenu(Staff staff) {
        boolean menu = true;
        while (menu) {
            System.out.println("\n--- STAFF MENU ---");
            System.out.println("1. HotelDataManager HotelRoom Status");
            System.out.println("2. HotelRoom RoomMaintenance / Cleaning");
            System.out.println("3. View RoomReservation Schedule");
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

    private void handleStaffRoomTasks() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nROOM MAINTENANCE / CLEANING");
            System.out.println("1. Schedule RoomMaintenance");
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

    private void addRoomMaintenance() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        LocalDate date = getDateInput("RoomMaintenance date (YYYY-MM-DD): ");
        String reason = getRequiredInput("Reason: ");
        if (hotel.hasReservationOnDate(room, date) || (date.equals(LocalDate.now()) && room.getRoomState() == RoomAvailability.OCCUPIED)) {
            System.out.println("Cannot schedule maintenance on a reserved or occupied date.");
            return;
        }
        if (getYesNoAnswer("Confirm maintenance (yes/no)? ")) {
            room.addMaintenance(date, reason);
            if (date.equals(LocalDate.now())) room.setRoomState(RoomAvailability.MAINTENANCE);
            System.out.println("RoomMaintenance scheduled.");
        }
    }

    private void markRoomAsClean() {
        HotelRoom room = selectRoom();
        if (room == null) return;
        System.out.println("1. Cleaning in progress\n2. Cleaned");
        int c = getIntegerInput("Choose: ", 1, 2);
        if (c == 1) {
            room.setRoomState(RoomAvailability.CLEANING);
            System.out.println("HotelRoom marked Cleaning.");
        } else {
            if (hotel.isRoomBookedOrUnavailableToday(room) || hotel.isRoomUnderMaintenanceToday(room)) {
                room.setRoomState(RoomAvailability.SCHEDULED);
                System.out.println("Room cleaned, but remains Scheduled/blocked due to reservation or maintenance.");
            } else {
                room.setRoomState(RoomAvailability.AVAILABLE);
                System.out.println("HotelRoom marked Available.");
            }
        }
    }

    // ------------------- REPORTS -------------------

    private void generateReports() {
        boolean menu = true;
        while (menu) {
            System.out.println("\nREPORTS");
            System.out.println("1. RoomReservation Report");
            System.out.println("2. HotelRoom Status Report");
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

    private void displayReservationDetails(RoomReservation r) {
        System.out.println("RoomReservation ID: " + r.getId());
        System.out.println("Guest: " + r.getGuest().getFullName() + " (" + r.getGuest().getId() + ")");
        System.out.println("HotelRoom: " + r.getRoom().getRoomNo() + " - " + r.getRoom().getRoomCategory());
        System.out.println("Check-in: " + r.getCheckIn());
        System.out.println("Check-out: " + r.getCheckOut());
        System.out.println("Guests: " + r.getNumberOfGuests());
        System.out.println("Subtotal: " + formatCurrency(r.getSubtotal()));
        System.out.println("Discount: " + formatCurrency(r.getDiscount()));
        System.out.println("Final total: " + formatCurrency(r.getFinalTotal()));
        System.out.println("Status: " + r.getRoomState());
    }

    private int getIntegerInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) return n;
                System.out.println("Enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private String getRequiredInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be blank.");
        }
    }

    private boolean getYesNoAnswer(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim().toLowerCase();
            if (value.equals("yes") || value.equals("y")) return true;
            if (value.equals("no") || value.equals("n")) return false;
            System.out.println("Enter yes or no.");
        }
    }

    private LocalDate getDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    static String formatCurrency(double amount) {
        return String.format(Locale.US, "PHP %.2f", amount);
    }
}
