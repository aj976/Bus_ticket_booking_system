package model;

import enums.BookingStatus;
import enums.SeatType;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;

    private String bookingId;
    private Passenger passenger;
    private String busId;
    private String busName;
    private String routeDescription;
    private int seatNumber;            // -1 when waitlisted
    private SeatType seatType;         // null when waitlisted
    private double fare;
    private BookingStatus status;
    private LocalDateTime bookingTime;
    private LocalDateTime departureTime;

    /** Constructor for a confirmed booking (seat allocated). */
    public Booking(String bookingId, Passenger passenger, Bus bus, int seatNumber, double fare) {
        this.bookingId       = bookingId;
        this.passenger       = passenger;
        this.busId           = bus.getVehicleId();
        this.busName         = bus.getVehicleName();
        this.routeDescription = bus.getRoute().toString();
        this.seatNumber      = seatNumber;
        this.seatType        = bus.getSeatMap().get(seatNumber).getFirst();
        this.fare            = fare;
        this.status          = BookingStatus.CONFIRMED;
        this.bookingTime     = LocalDateTime.now();
        this.departureTime   = bus.getDepartureTime();
    }

    /** Constructor for a waitlisted booking (no seat yet). */
    public Booking(String bookingId, Passenger passenger, Bus bus, double fare, boolean waitlisted) {
        this.bookingId       = bookingId;
        this.passenger       = passenger;
        this.busId           = bus.getVehicleId();
        this.busName         = bus.getVehicleName();
        this.routeDescription = bus.getRoute().toString();
        this.seatNumber      = -1;
        this.seatType        = null;
        this.fare            = fare;
        this.status          = BookingStatus.WAITLISTED;
        this.bookingTime     = LocalDateTime.now();
        this.departureTime   = bus.getDepartureTime();
    }

    public String getBookingId()                    { return bookingId; }
    public Passenger getPassenger()                 { return passenger; }
    public String getBusId()                        { return busId; }
    public String getBusName()                      { return busName; }
    public String getRouteDescription()             { return routeDescription; }
    public int getSeatNumber()                      { return seatNumber; }
    public void setSeatNumber(int seatNumber)       { this.seatNumber = seatNumber; }
    public SeatType getSeatType()                   { return seatType; }
    public void setSeatType(SeatType seatType)      { this.seatType = seatType; }
    public double getFare()                         { return fare; }
    public BookingStatus getStatus()                { return status; }
    public void setStatus(BookingStatus status)     { this.status = status; }
    public LocalDateTime getBookingTime()           { return bookingTime; }
    public LocalDateTime getDepartureTime()         { return departureTime; }
}
