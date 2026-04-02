package service;

import enums.BookingStatus;
import model.Booking;
import model.Bus;
import model.Passenger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * BookingManager handles all booking/cancellation logic.
 * Thread-safety achieved via synchronized blocks on a shared lock object.
 * Demonstrates: bounded generics (calculateFare), collections, synchronization.
 */
public class BookingManager {

    private HashMap<String, Booking>  bookingMap;
    private ArrayList<Passenger>      passengerList;
    private int bookingCounter;
    private int passengerCounter;

    private static final Object BOOKING_LOCK = new Object();

    public BookingManager() {
        bookingMap      = new HashMap<>();
        passengerList   = new ArrayList<>();
        bookingCounter  = 1;
        passengerCounter = 1;
    }

    // ── Bounded Generics ──────────────────────────────────────────────────────

    /** Calculates net fare using bounded generics. */
    public static <T extends Number> double calculateFare(T basePrice, T discount) {
        return basePrice.doubleValue() - discount.doubleValue();
    }

    // ── ID generators ─────────────────────────────────────────────────────────

    public String generateBookingId()   { return "BK" + String.format("%04d", bookingCounter++); }
    public String generatePassengerId() { return "P"  + String.format("%04d", passengerCounter++); }

    // ── Core operations ───────────────────────────────────────────────────────

    /**
     * Books a ticket for the given bus.
     * If seats are available, allocates one; otherwise puts on waitlist.
     * Uses synchronized block to prevent double-booking.
     */
    public Booking bookTicket(Bus bus, String name, String phone, String email, int age) {
        synchronized (BOOKING_LOCK) {
            Passenger passenger = new Passenger(generatePassengerId(), name, phone, email, age);
            passengerList.add(passenger);

            String bookingId  = generateBookingId();
            double fare       = bus.getBaseFare();
            int availableSeat = bus.getFirstAvailableSeat();

            if (availableSeat != -1 && bus.bookSeat(availableSeat, passenger)) {
                Booking booking = new Booking(bookingId, passenger, bus, availableSeat, fare);
                bookingMap.put(bookingId, booking);
                return booking;
            }

            // No seat — put on waitlist
            bus.addToWaitList(passenger);
            Booking waitlisted = new Booking(bookingId, passenger, bus, fare, true);
            bookingMap.put(bookingId, waitlisted);
            return waitlisted;
        }
    }

    /**
     * Cancels a booking. If the booking was confirmed, frees the seat and
     * promotes the first person on the waitlist (if any).
     */
    public boolean cancelBooking(String bookingId, Bus bus) {
        synchronized (BOOKING_LOCK) {
            Booking booking = bookingMap.get(bookingId);
            if (booking == null || booking.getStatus() == BookingStatus.CANCELLED) return false;

            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                int seatNum = booking.getSeatNumber();
                bus.cancelSeat(seatNum);
                booking.setStatus(BookingStatus.CANCELLED);

                // Promote first waitlisted passenger
                Passenger next = bus.pollWaitlist();
                if (next != null) {
                    bus.bookSeat(seatNum, next);
                    // Update their booking record
                    for (Booking b : bookingMap.values()) {
                        if (b.getBusId().equals(bus.getVehicleId())
                                && b.getStatus() == BookingStatus.WAITLISTED
                                && b.getPassenger().getPassengerId().equals(next.getPassengerId())) {
                            b.setStatus(BookingStatus.CONFIRMED);
                            b.setSeatNumber(seatNum);
                            b.setSeatType(bus.getSeatMap().get(seatNum).getFirst());
                            break;
                        }
                    }
                }

            } else if (booking.getStatus() == BookingStatus.WAITLISTED) {
                booking.setStatus(BookingStatus.CANCELLED);
                final String pid = booking.getPassenger().getPassengerId();
                bus.getWaitingList().removeIf(p -> p.getPassengerId().equals(pid));
            }

            return true;
        }
    }

    // ── Stats helpers ─────────────────────────────────────────────────────────

    public long countByStatus(BookingStatus status) {
        long count = 0;
        for (Booking b : bookingMap.values())
            if (b.getStatus() == status) count++;
        return count;
    }

    public double totalRevenue() {
        double total = 0;
        for (Booking b : bookingMap.values())
            if (b.getStatus() == BookingStatus.CONFIRMED) total += b.getFare();
        return total;
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public List<Booking> getAllBookings()                         { return new ArrayList<>(bookingMap.values()); }
    public HashMap<String, Booking> getBookingMap()              { return bookingMap; }
    public void setBookingMap(HashMap<String, Booking> map)      { this.bookingMap = map; }
    public ArrayList<Passenger> getPassengerList()               { return passengerList; }
    public void setPassengerList(ArrayList<Passenger> list)      { this.passengerList = list; }
    public int getBookingCounter()                               { return bookingCounter; }
    public void setBookingCounter(int c)                         { this.bookingCounter = c; }
    public int getPassengerCounter()                             { return passengerCounter; }
    public void setPassengerCounter(int c)                       { this.passengerCounter = c; }
}
