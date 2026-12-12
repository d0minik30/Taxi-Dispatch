package model;

public class TaxiFactory {
    public static final String[] TYPES = {Taxi.STANDARD, Taxi.COMFORT, Taxi.VAN};

    private TaxiFactory() {
    }

    // builds the right subclass from its type name
    public static Taxi create(String type, String id, String driverName, Location position) {
        if (Taxi.STANDARD.equals(type)) {
            return new StandardTaxi(id, driverName, position);
        } else if (Taxi.COMFORT.equals(type)) {
            return new ComfortTaxi(id, driverName, position);
        } else if (Taxi.VAN.equals(type)) {
            return new VanTaxi(id, driverName, position);
        }
        throw new IllegalArgumentException("unknown taxi type " + type);
    }
}