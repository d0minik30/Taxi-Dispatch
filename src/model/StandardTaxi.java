package model;

public class StandardTaxi extends Taxi {
    private static final int CAPACITY = 4;
    private static final double BASE_FARE = 5.0;
    private static final double PRICE_PER_KM = 2.5;

    public StandardTaxi(String id, String driverName, Location position) {
        super(id, driverName, position);
    }

    @Override
    public String getType() {
        return STANDARD;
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
}