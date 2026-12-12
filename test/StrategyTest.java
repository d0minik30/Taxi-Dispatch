import dispatch.FewestRidesStrategy;
import dispatch.NearestTaxiStrategy;
import model.Location;
import model.StandardTaxi;
import model.Taxi;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

public class StrategyTest {

    @Test
    void nearestPicksClosestTaxi() {
        Taxi far = new StandardTaxi("T1", "Ion", new Location(0, 0));
        Taxi middle = new StandardTaxi("T2", "Ana", new Location(5, 5));
        Taxi close = new StandardTaxi("T3", "Dan", new Location(2, 2));
        List<Taxi> taxis = new ArrayList<>();
        taxis.add(far);
        taxis.add(middle);
        taxis.add(close);

        Taxi chosen = new NearestTaxiStrategy().chooseTaxi(taxis, new Location(3, 3));

        assertSame(close, chosen);
    }

    @Test
    void fewestRidesPicksLeastUsedTaxi() {
        Taxi busy = new StandardTaxi("T1", "Ion", new Location(3, 3));
        busy.addCompletedRide();
        busy.addCompletedRide();
        Taxi rested = new StandardTaxi("T2", "Ana", new Location(15, 15));
        List<Taxi> taxis = new ArrayList<>();
        taxis.add(busy);
        taxis.add(rested);

        Taxi chosen = new FewestRidesStrategy().chooseTaxi(taxis, new Location(3, 3));

        assertSame(rested, chosen);
    }

    @Test
    void fewestRidesUsesDistanceOnTie() {
        Taxi far = new StandardTaxi("T1", "Ion", new Location(15, 15));
        Taxi close = new StandardTaxi("T2", "Ana", new Location(4, 4));
        List<Taxi> taxis = new ArrayList<>();
        taxis.add(far);
        taxis.add(close);

        Taxi chosen = new FewestRidesStrategy().chooseTaxi(taxis, new Location(3, 3));

        assertSame(close, chosen);
    }
}