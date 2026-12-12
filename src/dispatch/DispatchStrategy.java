package dispatch;

import model.Location;
import model.Taxi;

import java.util.List;

public interface DispatchStrategy {
    // candidates are already filtered: free, right type, enough seats, never empty
    Taxi chooseTaxi(List<Taxi> candidates, Location pickup);

    String getName();
}