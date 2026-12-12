import model.ComfortTaxi;
import model.Location;
import model.StandardTaxi;
import model.Taxi;
import model.VanTaxi;
import org.junit.jupiter.api.Test;
import storage.FleetFile;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FleetFileTest {

    private File tempFile() throws IOException {
        File file = File.createTempFile("fleet", ".txt");
        file.deleteOnExit();
        return file;
    }

    @Test
    void savedFleetLoadsBackTheSame() throws IOException {
        List<Taxi> fleet = new ArrayList<>();
        fleet.add(new StandardTaxi("T1", "Ion", new Location(2, 3)));
        fleet.add(new ComfortTaxi("T2", "Ana", new Location(10, 4)));
        fleet.add(new VanTaxi("T3", "Maria", new Location(4, 7)));
        File file = tempFile();

        FleetFile.save(fleet, file);
        List<String> errors = new ArrayList<>();
        List<Taxi> loaded = FleetFile.load(file, errors);

        assertTrue(errors.isEmpty());
        assertEquals(3, loaded.size());
        Taxi van = loaded.get(2);
        assertEquals(Taxi.VAN, van.getType());
        assertEquals("T3", van.getId());
        assertEquals("Maria", van.getDriverName());
        assertEquals(new Location(4, 7), van.getPosition());
    }

    @Test
    void brokenLinesAreSkippedAndReported() throws IOException {
        File file = tempFile();
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("Standard;T1;Ion;2;3");
            out.println("Bus;T2;Dan;1;1");
            out.println("Van;T3;Maria;abc;1");
            out.println("Comfort;T4;Eva;30;1");
            out.println("Van;T1;Copy;1;1");
            out.println("Van;T5;Radu;5;5");
        }

        List<String> errors = new ArrayList<>();
        List<Taxi> loaded = FleetFile.load(file, errors);

        assertEquals(2, loaded.size());
        assertEquals(4, errors.size());
    }
}