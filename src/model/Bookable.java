package model;

public interface Bookable {
    boolean bookSeat(int seatNumber, Passenger passenger);
    boolean cancelSeat(int seatNumber);
    int getAvailableSeats();
}
