package model;

public class Ride {
    private final RideRequest request;
    private final Taxi taxi;
    private final double fare;

    // the fare is fixed when the ride starts, using the taxi's own pricing
    public Ride(RideRequest request, Taxi taxi) {
        this.request = request;
        this.taxi = taxi;
        this.fare = taxi.calculateFare(request.getTripDistance());
    }

    // a ride keeps the number of the request it came from
    public int getId() {
        return request.getId();
    }

    public RideRequest getRequest() {
        return request;
    }

    public Taxi getTaxi() {
        return taxi;
    }

    public double getFare() {
        return fare;
    }

    @Override
    public String toString() {
        return "Ride #" + getId() + "  " + request.getPassengerName() + " in " + taxi.getId()
                + "  " + request.getPickup() + " -> " + request.getDestination()
                + "  fare " + String.format("%.2f", fare) + " RON";
    }
}