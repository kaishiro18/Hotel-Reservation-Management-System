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
    public String getId() { return reservationId; }
    public Guest getGuest() { return guest; }
    public HotelRoom getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getFinalTotal() { return finalTotal; }
    public ReservationStatus getRoomState() { return status; }
    public void setRoomState(ReservationStatus status) { this.status = status; }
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
    public boolean datesOverlap(LocalDate start, LocalDate end) {
        // Half-open date range: checkout day is not an occupied night.
        return checkIn.isBefore(end) && start.isBefore(checkOut);
    }
    @Override public String toString() {
        return reservationId + " | " + guest.getFullName() + " | HotelRoom " + room.getRoomNo()
                + " | " + checkIn + " to " + checkOut + " | "
                + HotelSystem.formatCurrency(finalTotal) + " | " + status;
    }
}
