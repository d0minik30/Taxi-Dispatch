package model;

public class VanTaxi extends Taxi {
    private static final int CAPACITY = 7;
    private static final double BASE_FARE = 10.0;
    private static final double PRICE_PER_KM = 3.0;

    public VanTaxi(String id, String driverName, Location position) {
        super(id, driverName, position);
    }

    @Override
    public String getType() {
        return VAN;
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