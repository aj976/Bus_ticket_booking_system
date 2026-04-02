package ui;

import model.Booking;

import java.time.format.DateTimeFormatter;

/**
 * BookingRow — flat POJO wrapper around Booking for JavaFX TableView.
 */
public class BookingRow {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private final String bookingId;
    private final String passenger;
    private final String phone;
    private final String busName;
    private final String rawBusId;
    private final String route;
    private final String seat;
    private final String seatType;
    private final String fare;
    private final String status;
    private final String bookedAt;

    public BookingRow(Booking b) {
        this.bookingId  = b.getBookingId();
        this.passenger  = b.getPassenger().getName();
        this.phone      = b.getPassenger().getPhone();
        this.busName    = b.getBusName();
        this.rawBusId   = b.getBusId();
        this.route      = b.getRouteDescription();
        this.seat       = b.getSeatNumber() == -1 ? "WAITLIST" : String.valueOf(b.getSeatNumber());
        this.seatType   = b.getSeatType() != null ? b.getSeatType().name() : "-";
        this.fare       = String.format("%.0f", b.getFare());
        this.status     = b.getStatus().name();
        this.bookedAt   = b.getBookingTime().format(FMT);
    }

    public String getBookingId()  { return bookingId; }
    public String getPassenger()  { return passenger; }
    public String getPhone()      { return phone; }
    public String getBusName()    { return busName; }
    public String getRawBusId()   { return rawBusId; }
    public String getRoute()      { return route; }
    public String getSeat()       { return seat; }
    public String getSeatType()   { return seatType; }
    public String getFare()       { return fare; }
    public String getStatus()     { return status; }
    public String getBookedAt()   { return bookedAt; }
}
