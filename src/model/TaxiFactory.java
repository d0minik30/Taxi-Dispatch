package model;

public class TaxiFactory {
    public static final String[] TYPES = {Taxi.STANDARD, Taxi.COMFORT, Taxi.VAN};

    public static Taxi create(String type, String id, String driverName, Location position) {
        return switch (type) {
            case Taxi.STANDARD -> new StandardTaxi(id, driverName, position);
            case Taxi.COMFORT -> new ComfortTaxi(id, driverName, position);
            case Taxi.VAN -> new VanTaxi(id, driverName, position);
            default -> throw new IllegalArgumentException("Unknown taxi type: " + type + ".");
        };
    }
}