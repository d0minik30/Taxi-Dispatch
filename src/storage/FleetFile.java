package storage;

import model.ComfortTaxi;
import model.Location;
import model.StandardTaxi;
import model.Taxi;
import model.VanTaxi;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FleetFile {
    private static final String SEPARATOR = ";";

    private FleetFile() {
    }

    // one taxi per line: type;id;driver;x;y
    public static void save(List<Taxi> taxis, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            for (Taxi taxi : taxis) {
                Location p = taxi.getPosition();
                out.println(taxi.getType() + SEPARATOR + taxi.getId() + SEPARATOR + taxi.getDriverName()
                        + SEPARATOR + p.getX() + SEPARATOR + p.getY());
            }
        }
    }

    // broken lines are skipped; a description of each one is added to errors
    public static List<Taxi> load(File file, List<String> errors) throws IOException {
        List<Taxi> taxis = new ArrayList<>();
        Set<String> usedIds = new HashSet<>();
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Taxi taxi = parseLine(line);
                    if (!usedIds.add(taxi.getId().toUpperCase())) {
                        throw new IllegalArgumentException("duplicate taxi id " + taxi.getId());
                    }
                    taxis.add(taxi);
                } catch (IllegalArgumentException e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return taxis;
    }

    private static Taxi parseLine(String line) {
        String[] parts = line.split(SEPARATOR);
        if (parts.length != 5) {
            throw new IllegalArgumentException("expected 5 fields, found " + parts.length);
        }
        String type = parts[0].trim();
        String id = parts[1].trim();
        String driver = parts[2].trim();
        Location position = new Location(Integer.parseInt(parts[3].trim()), Integer.parseInt(parts[4].trim()));

        if (type.equals(Taxi.STANDARD)) {
            return new StandardTaxi(id, driver, position);
        } else if (type.equals(Taxi.COMFORT)) {
            return new ComfortTaxi(id, driver, position);
        } else if (type.equals(Taxi.VAN)) {
            return new VanTaxi(id, driver, position);
        }
        throw new IllegalArgumentException("unknown taxi type " + type);
    }
}