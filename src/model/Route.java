package model;

import java.io.Serializable;

public class Route implements Serializable {

    private static final long serialVersionUID = 1L;

    private String routeId;
    private String source;
    private String destination;
    private double distanceKm;
    private int estimatedHours;

    public Route(String routeId, String source, String destination, double distanceKm, int estimatedHours) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.estimatedHours = estimatedHours;
    }

    public String getRouteId()                     { return routeId; }
    public String getSource()                      { return source; }
    public void setSource(String source)           { this.source = source; }
    public String getDestination()                 { return destination; }
    public void setDestination(String dest)        { this.destination = dest; }
    public double getDistanceKm()                  { return distanceKm; }
    public void setDistanceKm(double dist)         { this.distanceKm = dist; }
    public int getEstimatedHours()                 { return estimatedHours; }
    public void setEstimatedHours(int hrs)         { this.estimatedHours = hrs; }

    /** Key used as HashMap key for route-based lookups. */
    public String getRouteKey() {
        return source.toLowerCase() + "_" + destination.toLowerCase();
    }

    @Override
    public String toString() {
        return source + " → " + destination + " (" + (int) distanceKm + " km, ~" + estimatedHours + "h)";
    }
}
