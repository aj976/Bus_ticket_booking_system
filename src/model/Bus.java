package model;

import enums.BusStatus;
import enums.SeatType;
import generics.Pair;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Bus extends Vehicle (Inheritance) and implements Bookable (Polymorphism).
 * Seat state is stored as HashMap<Integer, Pair<SeatType, Passenger>>.
 */
public class Bus extends Vehicle implements Bookable, Serializable {

    private static final long serialVersionUID = 1L;

    private Route route;
    private LocalDateTime departureTime;
    private BusStatus status;
    private HashMap<Integer, Pair<SeatType, Passenger>> seatMap;
    private ArrayList<Passenger> waitingList;
    private String operator;

    public Bus(String busId, String busName, int totalSeats, double baseFare,
               Route route, LocalDateTime departureTime, String operator) {
        super(busId, busName, totalSeats, baseFare);
        this.route = route;
        this.departureTime = departureTime;
        this.status = BusStatus.ACTIVE;
        this.seatMap = new HashMap<>();
        this.waitingList = new ArrayList<>();
        this.operator = operator;
        initializeSeats(totalSeats);
    }

    private void initializeSeats(int total) {
        for (int i = 1; i <= total; i++) {
            SeatType type;
            if (i <= total / 3)          type = SeatType.WINDOW;
            else if (i <= 2 * total / 3) type = SeatType.AISLE;
            else                          type = SeatType.SLEEPER;
            seatMap.put(i, new Pair<>(type, null));
        }
    }

    // ── Bookable implementation ────────────────────────────────────────────────

    @Override
    public synchronized boolean bookSeat(int seatNumber, Passenger passenger) {
        if (!seatMap.containsKey(seatNumber)) return false;
        Pair<SeatType, Passenger> seat = seatMap.get(seatNumber);
        if (seat.getSecond() != null) return false; // already occupied
        seatMap.put(seatNumber, new Pair<>(seat.getFirst(), passenger));
        if (getAvailableSeats() == 0) status = BusStatus.FULL;
        return true;
    }

    @Override
    public synchronized boolean cancelSeat(int seatNumber) {
        if (!seatMap.containsKey(seatNumber)) return false;
        Pair<SeatType, Passenger> seat = seatMap.get(seatNumber);
        if (seat.getSecond() == null) return false; // already free
        seatMap.put(seatNumber, new Pair<>(seat.getFirst(), null));
        if (status == BusStatus.FULL) status = BusStatus.ACTIVE;
        return true;
    }

    @Override
    public int getAvailableSeats() {
        int count = 0;
        for (Pair<SeatType, Passenger> seat : seatMap.values())
            if (seat.getSecond() == null) count++;
        return count;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Returns the first free seat number, or -1 if bus is full. */
    public int getFirstAvailableSeat() {
        for (int i = 1; i <= getTotalSeats(); i++)
            if (seatMap.containsKey(i) && seatMap.get(i).getSecond() == null) return i;
        return -1;
    }

    /** Returns seat number occupied by a given passenger ID, or null. */
    public Integer getSeatNumberForPassenger(String passengerId) {
        for (Map.Entry<Integer, Pair<SeatType, Passenger>> entry : seatMap.entrySet()) {
            Passenger p = entry.getValue().getSecond();
            if (p != null && p.getPassengerId().equals(passengerId))
                return entry.getKey();
        }
        return null;
    }

    public void addToWaitList(Passenger p)  { waitingList.add(p); }
    public Passenger pollWaitlist()         { return waitingList.isEmpty() ? null : waitingList.remove(0); }

    @Override
    public String getVehicleType() { return "Bus"; }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Route getRoute()                                      { return route; }
    public void setRoute(Route route)                            { this.route = route; }
    public LocalDateTime getDepartureTime()                      { return departureTime; }
    public void setDepartureTime(LocalDateTime dt)               { this.departureTime = dt; }
    public BusStatus getStatus()                                 { return status; }
    public void setStatus(BusStatus status)                      { this.status = status; }
    public HashMap<Integer, Pair<SeatType, Passenger>> getSeatMap() { return seatMap; }
    public ArrayList<Passenger> getWaitingList()                 { return waitingList; }
    public String getOperator()                                  { return operator; }
    public void setOperator(String operator)                     { this.operator = operator; }
}
