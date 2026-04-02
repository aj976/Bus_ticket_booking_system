package threads;

import service.BookingManager;
import model.Bus;

/**
 * CancellationThread — processes a cancellation in a background thread.
 * Demonstrates partial locking (handled inside BookingManager).
 */
public class CancellationThread extends Thread {

    private final BookingManager manager;
    private final String bookingId;
    private final Bus bus;
    private boolean success;

    public CancellationThread(BookingManager manager, String bookingId, Bus bus) {
        this.manager   = manager;
        this.bookingId = bookingId;
        this.bus       = bus;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(80);   // simulate cancellation processing
            success = manager.cancelBooking(bookingId, bus);
            Thread.yield();     // yield CPU after work is done
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean isSuccess() { return success; }
}
