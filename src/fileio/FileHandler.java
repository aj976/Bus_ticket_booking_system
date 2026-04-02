package fileio;

import model.Booking;
import model.Passenger;
import service.BookingManager;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * FileHandler — manages all file I/O operations:
 *  - bookings.dat       : Object serialization via ObjectOutputStream/ObjectInputStream
 *  - booking_report.txt : Human-readable export via FileWriter
 *  - schedules.dat      : RandomAccessFile demo
 */
public class FileHandler {

    private static final String BOOKINGS_FILE = "bookings.dat";
    private static final String REPORT_FILE   = "booking_report.txt";

    // ── Serialization ─────────────────────────────────────────────────────────

    /** Saves bookings and counters to bookings.dat using ObjectOutputStream. */
    public static void saveBookings(BookingManager manager) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(BOOKINGS_FILE)))) {
            oos.writeObject(manager.getBookingMap());
            oos.writeObject(manager.getPassengerList());
            oos.writeInt(manager.getBookingCounter());
            oos.writeInt(manager.getPassengerCounter());
            System.out.println("[FileHandler] Saved " + manager.getBookingMap().size() + " bookings.");
        } catch (IOException e) {
            System.err.println("[FileHandler] Error saving: " + e.getMessage());
        }
    }

    /** Loads bookings from bookings.dat using ObjectInputStream. */
    @SuppressWarnings("unchecked")
    public static void loadBookings(BookingManager manager) {
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(BOOKINGS_FILE)))) {
            HashMap<String, Booking> bookingMap   = (HashMap<String, Booking>) ois.readObject();
            ArrayList<Passenger>    passengerList = (ArrayList<Passenger>)    ois.readObject();
            int bookingCounter  = ois.readInt();
            int passengerCounter = ois.readInt();
            manager.setBookingMap(bookingMap);
            manager.setPassengerList(passengerList);
            manager.setBookingCounter(bookingCounter);
            manager.setPassengerCounter(passengerCounter);
            System.out.println("[FileHandler] Loaded " + bookingMap.size() + " bookings.");
        } catch (Exception e) {
            System.err.println("[FileHandler] Error loading: " + e.getMessage());
        }
    }

    // ── Report Export (FileWriter) ────────────────────────────────────────────

    /** Exports a full text report using FileWriter. */
    public static void exportReport(BookingManager manager) {
        try (FileWriter fw = new FileWriter(REPORT_FILE, false);
             PrintWriter pw = new PrintWriter(fw)) {

            pw.println("╔══════════════════════════════════════════╗");
            pw.println("║      BUS RESERVATION BOOKING REPORT      ║");
            pw.println("╚══════════════════════════════════════════╝");
            pw.println("Generated : " + LocalDateTime.now());
            pw.println();

            List<Booking> bookings = manager.getAllBookings();
            int confirmed = 0, cancelled = 0, waitlisted = 0;

            for (Booking b : bookings) {
                pw.println("Booking ID  : " + b.getBookingId());
                pw.println("Passenger   : " + b.getPassenger().getName()
                        + "  |  Age: " + b.getPassenger().getAge()
                        + "  |  Phone: " + b.getPassenger().getPhone());
                pw.println("Email       : " + b.getPassenger().getEmail());
                pw.println("Bus         : " + b.getBusName() + " (" + b.getBusId() + ")");
                pw.println("Route       : " + b.getRouteDescription());
                pw.println("Departure   : " + b.getDepartureTime());
                pw.println("Seat        : " + (b.getSeatNumber() == -1 ? "WAITLIST" : b.getSeatNumber())
                        + (b.getSeatType() != null ? " (" + b.getSeatType() + ")" : ""));
                pw.printf ("Fare        : Rs. %.2f%n", b.getFare());
                pw.println("Status      : " + b.getStatus());
                pw.println("Booked On   : " + b.getBookingTime());
                pw.println("──────────────────────────────────────────────");

                switch (b.getStatus()) {
                    case CONFIRMED:  confirmed++;  break;
                    case CANCELLED:  cancelled++;  break;
                    case WAITLISTED: waitlisted++; break;
                }
            }

            pw.println();
            pw.println("SUMMARY");
            pw.println("═══════");
            pw.println("Total Bookings : " + bookings.size());
            pw.println("Confirmed      : " + confirmed);
            pw.println("Cancelled      : " + cancelled);
            pw.println("Waitlisted     : " + waitlisted);
            pw.printf ("Total Revenue  : Rs. %.2f%n", manager.totalRevenue());

            System.out.println("[FileHandler] Report exported to " + REPORT_FILE);
        } catch (IOException e) {
            System.err.println("[FileHandler] Error exporting report: " + e.getMessage());
        }
    }
}
