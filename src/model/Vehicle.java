package model;

import java.io.Serializable;

public abstract class Vehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    private String vehicleId;
    private String vehicleName;
    private int totalSeats;
    private double baseFare;

    public Vehicle(String vehicleId, String vehicleName, int totalSeats, double baseFare) {
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.totalSeats = totalSeats;
        this.baseFare = baseFare;
    }

    public String getVehicleId()              { return vehicleId; }
    public void setVehicleId(String id)       { this.vehicleId = id; }
    public String getVehicleName()            { return vehicleName; }
    public void setVehicleName(String name)   { this.vehicleName = name; }
    public int getTotalSeats()                { return totalSeats; }
    public void setTotalSeats(int seats)      { this.totalSeats = seats; }
    public double getBaseFare()               { return baseFare; }
    public void setBaseFare(double fare)      { this.baseFare = fare; }

    public abstract String getVehicleType();

    @Override
    public String toString() {
        return vehicleName + " [" + vehicleId + "]";
    }
}
