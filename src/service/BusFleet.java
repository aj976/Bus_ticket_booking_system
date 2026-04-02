package service;

import model.Bus;
import model.Route;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * BusFleet manages the collection of buses.
 * Uses ArrayList<Bus> for storage and HashMap<String, List<Bus>> for route lookups.
 */
public class BusFleet {

    private ArrayList<Bus> busList;
    private HashMap<String, List<Bus>> routeMap;  // routeKey → buses

    public BusFleet() {
        busList  = new ArrayList<>();
        routeMap = new HashMap<>();
    }

    public void addBus(Bus bus) {
        busList.add(bus);
        String key = bus.getRoute().getRouteKey();
        if (!routeMap.containsKey(key)) routeMap.put(key, new ArrayList<>());
        routeMap.get(key).add(bus);
    }

    public boolean removeBus(String busId) {
        Bus target = findById(busId);
        if (target == null) return false;
        busList.remove(target);
        List<Bus> routeBuses = routeMap.get(target.getRoute().getRouteKey());
        if (routeBuses != null) routeBuses.remove(target);
        return true;
    }

    /** Case-insensitive route search. */
    public List<Bus> searchByRoute(String source, String destination) {
        String key = source.toLowerCase() + "_" + destination.toLowerCase();
        List<Bus> result = routeMap.get(key);
        if (result != null) return result;
        // fallback: linear scan with contains for partial match
        List<Bus> partial = new ArrayList<>();
        for (Bus bus : busList) {
            if (bus.getRoute().getSource().equalsIgnoreCase(source) &&
                bus.getRoute().getDestination().equalsIgnoreCase(destination))
                partial.add(bus);
        }
        return partial;
    }

    /** Sort all buses by fare (ascending) — uses Collections.sort() with custom Comparator. */
    public void sortByFare() {
        Collections.sort(busList, new Comparator<Bus>() {
            @Override public int compare(Bus a, Bus b) {
                return Double.compare(a.getBaseFare(), b.getBaseFare());
            }
        });
    }

    /** Sort all buses by departure time (ascending). */
    public void sortByDeparture() {
        Collections.sort(busList, new Comparator<Bus>() {
            @Override public int compare(Bus a, Bus b) {
                return a.getDepartureTime().compareTo(b.getDepartureTime());
            }
        });
    }

    public Bus findById(String busId) {
        for (Bus b : busList)
            if (b.getVehicleId().equals(busId)) return b;
        return null;
    }

    public ArrayList<Bus> getBusList()              { return busList; }
    public HashMap<String, List<Bus>> getRouteMap() { return routeMap; }

    public List<String> getAllSources() {
        List<String> sources = new ArrayList<>();
        for (Bus b : busList) {
            String src = b.getRoute().getSource();
            if (!sources.contains(src)) sources.add(src);
        }
        return sources;
    }

    public List<String> getAllDestinations() {
        List<String> dests = new ArrayList<>();
        for (Bus b : busList) {
            String dest = b.getRoute().getDestination();
            if (!dests.contains(dest)) dests.add(dest);
        }
        return dests;
    }

    public int getTotalAvailableSeats() {
        int total = 0;
        for (Bus b : busList) total += b.getAvailableSeats();
        return total;
    }
}
