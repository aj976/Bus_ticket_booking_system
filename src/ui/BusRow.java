package ui;

import enums.BusStatus;
import model.Bus;

import java.time.format.DateTimeFormatter;

/**
 * BusRow — flat POJO wrapper around Bus for JavaFX TableView.
 * PropertyValueFactory uses reflection to call get*() methods.
 */
public class BusRow {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private final String busId;
    private final String name;
    private final String operator;
    private final String route;
    private final String departure;
    private final String fare;
    private final String available;
    private final String status;
    private final Bus source;

    public BusRow(Bus bus) {
        this.source    = bus;
        this.busId     = bus.getVehicleId();
        this.name      = bus.getVehicleName();
        this.operator  = bus.getOperator();
        this.route     = bus.getRoute().getSource() + " → " + bus.getRoute().getDestination();
        this.departure = bus.getDepartureTime().format(FMT);
        this.fare      = String.format("%.0f", bus.getBaseFare());
        this.available = bus.getAvailableSeats() + " / " + bus.getTotalSeats();
        this.status    = bus.getStatus().name();
    }

    public String getBusId()    { return busId; }
    public String getName()     { return name; }
    public String getOperator() { return operator; }
    public String getRoute()    { return route; }
    public String getDeparture(){ return departure; }
    public String getFare()     { return fare; }
    public String getAvailable(){ return available; }
    public String getStatus()   { return status; }
    public Bus    getSource()   { return source; }
}
