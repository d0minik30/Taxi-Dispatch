import model.ComfortTaxi;
import model.Location;
import model.StandardTaxi;
import model.Taxi;
import model.VanTaxi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaxiTest {
    private static final double DELTA = 0.001;
    private final Location origin = new Location(0, 0);

    @Test
    void standardFareIsBasePlusPerKm() {
        Taxi taxi = new StandardTaxi("T1", "Ion", origin);
        assertEquals(15.0, taxi.calculateFare(4), DELTA); // 5 + 2.5 * 4
    }

    @Test
    void comfortFareHasMinimum() {
        Taxi taxi = new ComfortTaxi("T2", "Ana", origin);
        assertEquals(15.0, taxi.calculateFare(1), DELTA); // 11.5 is raised to the minimum
        assertEquals(22.0, taxi.calculateFare(4), DELTA);
    }

    @Test
    void vanFareIsBasePlusPerKm() {
        Taxi taxi = new VanTaxi("T3", "Maria", origin);
        assertEquals(22.0, taxi.calculateFare(4), DELTA);
    }

    @Test
    void capacitiesPerType() {
        assertEquals(4, new StandardTaxi("T1", "Ion", origin).getCapacity());
        assertEquals(4, new ComfortTaxi("T2", "Ana", origin).getCapacity());
        assertEquals(7, new VanTaxi("T3", "Maria", origin).getCapacity());
    }

    @Test
    void newTaxiIsAvailable() {
        assertTrue(new StandardTaxi("T1", "Ion", origin).isAvailable());
    }

    @Test
    void negativeDistanceIsRejected() {
        Taxi taxi = new StandardTaxi("T1", "Ion", origin);
        assertThrows(IllegalArgumentException.class, () -> taxi.calculateFare(-1));
    }

    @Test
    void manhattanDistance() {
        assertEquals(7, new Location(1, 2).distanceTo(new Location(4, 6)));
    }

    @Test
    void locationOutsideGridIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Location(21, 0));
        assertThrows(IllegalArgumentException.class, () -> new Location(0, -1));
    }
}