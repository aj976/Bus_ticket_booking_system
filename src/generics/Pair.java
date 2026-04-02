package generics;

import java.io.Serializable;

/**
 * Generic Pair<T, U> — used for:
 *   - Seat → Passenger mapping  (Pair<SeatType, Passenger>)
 *   - Route → Bus mapping       (Pair<Route, Bus>)
 *   - Booking summaries         (Pair<String, Double>)
 */
public class Pair<T, U> implements Serializable {

    private static final long serialVersionUID = 1L;

    private T first;
    private U second;

    public Pair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public T getFirst()           { return first; }
    public U getSecond()          { return second; }
    public void setFirst(T first) { this.first = first; }
    public void setSecond(U second){ this.second = second; }

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }
}
