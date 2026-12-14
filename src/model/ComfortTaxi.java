package model;

public class ComfortTaxi extends Taxi {
    private static final int CAPACITY = 4;
    private static final double BASE_FARE = 8.0;
    private static final double PRICE_PER_KM = 3.5;
    private static final double MINIMUM_FARE = 15.0;

    public ComfortTaxi(String id, String driverName, Location position) {
        super(id, driverName, position);
    }

    @Override
    public String getType() {
        return COMFORT;
    }

    @Override
    public int getCapacity() {
        return CAPACITY;
    }

    @Override
    protected double getBaseFare() {
        return BASE_FARE;
    }

    @Override
    protected double getPricePerKm() {
        return PRICE_PER_KM;
    }

    // same formula as the parent class, but short rides cost at least MINIMUM_FARE
    @Override
    public double calculateFare(int distance) {
        double fare = super.calculateFare(distance);
        if (fare < MINIMUM_FARE) {
            fare = MINIMUM_FARE;
        }
        return fare;
    }
}