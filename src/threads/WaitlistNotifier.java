package threads;

import enums.BookingStatus;
import model.Booking;
import service.BookingManager;

import java.util.List;

/**
 * WaitlistNotifier — daemon thread that monitors waitlisted bookings.
 * Uses wait() / notify() for inter-thread communication.
 */
public class WaitlistNotifier extends Thread {

    private final BookingManager manager;
    private final Object lock = new Object();
    private volatile boolean triggered = false;

    public WaitlistNotifier(BookingManager manager) {
        this.manager = manager;
        setDaemon(true);
        setName("WaitlistNotifier");
    }

    /** Called by UI when a cancellation occurs — wakes this thread. */
    public void notifyWaitlist() {
        synchronized (lock) {
            triggered = true;
            lock.notifyAll();
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (lock) {
                while (!triggered) {
                    try {
                        lock.wait(10_000);  // wake up every 10s or on notification
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                triggered = false;
            }
            // Log current waitlisted passengers
            List<Booking> all = manager.getAllBookings();
            for (Booking b : all) {
                if (b.getStatus() == BookingStatus.WAITLISTED) {
                    System.out.println("[WaitlistNotifier] Waiting: "
                            + b.getPassenger().getName() + " for bus " + b.getBusId());
                }
            }
        }
    }
}
