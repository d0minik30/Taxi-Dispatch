package model;

public abstract class Taxi {
    public static final String STANDARD = "Standard";
    public static final String COMFORT = "Comfort";
    public static final String VAN = "Van";

    private final String id;
    private final String driverName;
    private Location position;
    private boolean available;
    private int completedRides;

    protected Taxi(String id, String driverName, Location position) {
        this.id = id;
        this.driverName = driverName;
        this.position = position;
        this.available = true;
        this.completedRides = 0;
    }

    public abstract String getType();

    public abstract int getCapacity();

    protected abstract double getBaseFare();

    protected abstract double getPricePerKm();

    // base fare + price per km, each subclass supplies its own prices
    public double calculateFare(int distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative: " + distance);
        }
        return getBaseFare() + getPricePerKm() * distance;
    }

    public String getId() {
        return id;
    }

    public String getDriverName() {
        return driverName;
    }

    public Location getPosition() {
        return position;
    }

    public void setPosition(Location position) {
        this.position = position;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getCompletedRides() {
        return completedRides;
    }

    public void addCompletedRide() {
        completedRides++;
    }

    @Override
    public String toString() {
        String status = available ? "FREE" : "BUSY";
        return id + "  " + getType() + "  " + driverName + "  " + position + "  " + status
                + "  rides: " + completedRides;
    }
}