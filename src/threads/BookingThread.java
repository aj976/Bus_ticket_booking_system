package threads;

import model.Booking;
import model.Bus;
import service.BookingManager;

/**
 * BookingThread — processes a booking request in a background thread.
 * Uses sleep() to simulate processing delay, join() used by caller to wait.
 */
public class BookingThread extends Thread {

    private final BookingManager manager;
    private final Bus bus;
    private final String name, phone, email;
    private final int age;
    private Booking result;

    public BookingThread(BookingManager manager, Bus bus,
                         String name, String phone, String email, int age) {
        this.manager = manager;
        this.bus     = bus;
        this.name    = name;
        this.phone   = phone;
        this.email   = email;
        this.age     = age;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(150);  // simulate network/processing delay
            result = manager.bookTicket(bus, name, phone, email, age);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Booking getResult() { return result; }
}
