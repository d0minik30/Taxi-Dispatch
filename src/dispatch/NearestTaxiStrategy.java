package dispatch;

import model.Location;
import model.Taxi;

import java.util.List;

public class NearestTaxiStrategy implements DispatchStrategy {

    // linear search for the minimum distance to the pickup point
    @Override
    public Taxi chooseTaxi(List<Taxi> candidates, Location pickup) {
        Taxi best = candidates.get(0);
        int bestDistance = best.getPosition().distanceTo(pickup);
        for (Taxi taxi : candidates) {
            int distance = taxi.getPosition().distanceTo(pickup);
            if (distance < bestDistance) {
                best = taxi;
                bestDistance = distance;
            }
        }
        return best;
    }

    @Override
    public String getName() {
        return "Nearest taxi";
    }

    @Override
    public String toString() {
        return getName();
    }
}