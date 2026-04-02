package threads;

import fileio.FileHandler;
import service.BookingManager;

/**
 * FileWriterThread — daemon thread that auto-saves bookings every 30 seconds.
 * Uses sleep() to pace saves. Runs as daemon so it doesn't block app exit.
 */
public class FileWriterThread extends Thread {

    private static final long INTERVAL_MS = 30_000;
    private final BookingManager manager;

    public FileWriterThread(BookingManager manager) {
        this.manager = manager;
        setDaemon(true);
        setName("FileWriterThread");
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(INTERVAL_MS);
                FileHandler.saveBookings(manager);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
