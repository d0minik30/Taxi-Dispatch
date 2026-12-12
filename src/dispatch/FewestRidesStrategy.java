package dispatch;

import model.Location;
import model.Taxi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FewestRidesStrategy implements DispatchStrategy {

    // spreads the work: fewest completed rides first, the closer taxi wins a tie
    @Override
    public Taxi chooseTaxi(List<Taxi> candidates, final Location pickup) {
        List<Taxi> sorted = new ArrayList<>(candidates);
        Collections.sort(sorted, new Comparator<Taxi>() {
            @Override
            public int compare(Taxi a, Taxi b) {
                int byRides = Integer.compare(a.getCompletedRides(), b.getCompletedRides());
                if (byRides != 0) {
                    return byRides;
                }
                return Integer.compare(a.getPosition().distanceTo(pickup),
                        b.getPosition().distanceTo(pickup));
            }
        });
        return sorted.get(0);
    }

    @Override
    public String getName() {
        return "Fewest rides";
    }

    @Override
    public String toString() {
        return getName();
    }
}