package model;

public class RideRequest {
    // shared by all requests, so every new request gets the next number
    private static int nextId = 1;

    private final int id;
    private final String passengerName;
    private final Location pickup;
    private final Location destination;
    private final int passengers;
    private final String taxiType;

    public RideRequest(String passengerName, Location pickup, Location destination,
                       int passengers, String taxiType) {
        this.id = nextId++;
        this.passengerName = passengerName;
        this.pickup = pickup;
        this.destination = destination;
        this.passengers = passengers;
        this.taxiType = taxiType;
    }

    public int getId() {
        return id;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public Location getPickup() {
        return pickup;
    }

    public Location getDestination() {
        return destination;
    }

    public int getPassengers() {
        return passengers;
    }

    public String getTaxiType() {
        return taxiType;
    }

    public int getTripDistance() {
        return pickup.distanceTo(destination);
    }

    @Override
    public String toString() {
        return "#" + id + "  " + passengerName + "  " + pickup + " -> " + destination
                + "  " + passengers + " pers.  " + taxiType;
    }
}