import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class RoomReservation {
    private final String reservationId;
    private final Guest guest;
    private HotelRoom room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int numberOfGuests;
    private double subtotal;
    private double discount;
    private double finalTotal;
    private ReservationStatus status;

    // Creates a reservation with its guest, room, dates, and payment details.
    public RoomReservation(String reservationId, Guest guest, HotelRoom room, LocalDate checkIn, LocalDate checkOut,
                      int numberOfGuests, double subtotal, double discount, double finalTotal,
                      ReservationStatus status) {
        this.reservationId = reservationId;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfGuests = numberOfGuests;
        this.subtotal = subtotal;
        this.discount = discount;
        this.finalTotal = finalTotal;
        this.status = status;
    }
    // Returns the reservation ID.
    public String getId() { return reservationId; }
    // Returns the guest linked to this reservation.
    public Guest getGuest() { return guest; }
    // Returns the room linked to this reservation.
    public HotelRoom getRoom() { return room; }
    // Returns the check-in date.
    public LocalDate getCheckIn() { return checkIn; }
    // Returns the check-out date.
    public LocalDate getCheckOut() { return checkOut; }
    // Returns the number of guests in the reservation.
    public int getNumberOfGuests() { return numberOfGuests; }
    // Returns the reservation subtotal.
    public double getSubtotal() { return subtotal; }
    // Returns the discount amount.
    public double getDiscount() { return discount; }
    // Returns the final amount to be paid.
    public double getFinalTotal() { return finalTotal; }
    // Returns the reservation status.
    public ReservationStatus getRoomState() { return status; }
    // Sets the reservation status.
    public void setRoomState(ReservationStatus status) { this.status = status; }
    // Updates the room, dates, guest count, and payment amounts.
    public void update(HotelRoom room, LocalDate checkIn, LocalDate checkOut, int guestList,
                       double subtotal, double discount, double total) {
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfGuests = guestList;
        this.subtotal = subtotal;
        this.discount = discount;
        this.finalTotal = total;
    }
    // Checks if two reservation date ranges overlap.
    public boolean datesOverlap(LocalDate start, LocalDate end) {
        // Half-open date range: checkout day is not an occupied night.
        return checkIn.isBefore(end) && start.isBefore(checkOut);
    }
    // Returns the reservation details as display text.
    @Override public String toString() {
        return reservationId + " | " + guest.getFullName() + " | Room " + room.getRoomNo()
                + " | " + checkIn + " to " + checkOut + " | "
                + HotelSystem.formatCurrency(finalTotal) + " | " + status;
    }
}
