package dispatch;

import model.Location;
import model.Ride;
import model.RideRequest;
import model.Taxi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

public class Dispatcher {
    private final List<Taxi> taxis = new ArrayList<>();
    private final Queue<RideRequest> waitingRequests = new LinkedList<>();
    private final Map<Integer, Ride> activeRides = new HashMap<>();
    private final List<Ride> completedRides = new ArrayList<>();
    private final Map<String, Double> revenueByTaxi = new TreeMap<>();
    private DispatchStrategy strategy;

    public Dispatcher(DispatchStrategy strategy) {
        this.strategy = strategy;
    }

    public void addTaxi(Taxi taxi) throws InvalidRequestException {
        if (findTaxi(taxi.getId()) != null) {
            throw new InvalidRequestException("A taxi with id " + taxi.getId() + " already exists");
        }
        taxis.add(taxi);
    }

    public Taxi findTaxi(String id) {
        for (Taxi taxi : taxis) {
            if (taxi.getId().equalsIgnoreCase(id)) {
                return taxi;
            }
        }
        return null;
    }

    // used when loading a fleet from file; not allowed while rides are running
    public void replaceFleet(List<Taxi> newTaxis) {
        if (!activeRides.isEmpty()) {
            throw new IllegalStateException("Cannot replace the fleet while rides are in progress");
        }
        taxis.clear();
        taxis.addAll(newTaxis);
    }

    // validates first, so an invalid request never uses up a request number
    public RideRequest addRequest(String passengerName, Location pickup, Location destination,
                                  int passengers, String taxiType) throws InvalidRequestException {
        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new InvalidRequestException("Passenger name cannot be empty");
        }
        if (passengers < 1) {
            throw new InvalidRequestException("There must be at least 1 passenger");
        }
        if (pickup.equals(destination)) {
            throw new InvalidRequestException("Pickup and destination must be different");
        }
        if (!fleetCanCarry(taxiType, passengers)) {
            throw new InvalidRequestException(
                    "No " + taxiType + " taxi in the fleet has " + passengers + " seats");
        }
        RideRequest request = new RideRequest(passengerName.trim(), pickup, destination, passengers, taxiType);
        waitingRequests.add(request);
        return request;
    }

    // first come, first served: only the request at the head of the queue is dispatched
    public Ride dispatchNext() throws NoAvailableTaxiException {
        RideRequest request = waitingRequests.peek();
        if (request == null) {
            throw new IllegalStateException("There are no waiting requests");
        }
        List<Taxi> candidates = findCandidates(request);
        if (candidates.isEmpty()) {
            throw new NoAvailableTaxiException("No free " + request.getTaxiType()
                    + " taxi for request #" + request.getId() + ", it stays first in line");
        }
        Taxi taxi = strategy.chooseTaxi(candidates, request.getPickup());
        waitingRequests.remove();
        taxi.setAvailable(false);
        Ride ride = new Ride(request, taxi);
        activeRides.put(ride.getId(), ride);
        return ride;
    }

    public Ride completeRide(int rideId) {
        Ride ride = activeRides.remove(rideId);
        if (ride == null) {
            throw new IllegalArgumentException("There is no active ride #" + rideId);
        }
        Taxi taxi = ride.getTaxi();
        taxi.setPosition(ride.getRequest().getDestination());
        taxi.setAvailable(true);
        taxi.addCompletedRide();
        completedRides.add(ride);

        double total = ride.getFare();
        if (revenueByTaxi.containsKey(taxi.getId())) {
            total += revenueByTaxi.get(taxi.getId());
        }
        revenueByTaxi.put(taxi.getId(), total);
        return ride;
    }

    public boolean cancelRequest(int requestId) {
        Iterator<RideRequest> it = waitingRequests.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == requestId) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    private List<Taxi> findCandidates(RideRequest request) {
        List<Taxi> candidates = new ArrayList<>();
        for (Taxi taxi : taxis) {
            if (taxi.isAvailable()
                    && taxi.getType().equals(request.getTaxiType())
                    && taxi.getCapacity() >= request.getPassengers()) {
                candidates.add(taxi);
            }
        }
        return candidates;
    }

    private boolean fleetCanCarry(String taxiType, int passengers) {
        for (Taxi taxi : taxis) {
            if (taxi.getType().equals(taxiType) && taxi.getCapacity() >= passengers) {
                return true;
            }
        }
        return false;
    }

    public double getTotalRevenue() {
        double sum = 0;
        for (double value : revenueByTaxi.values()) {
            sum += value;
        }
        return sum;
    }

    public List<Taxi> getTaxis() {
        return Collections.unmodifiableList(taxis);
    }

    public List<RideRequest> getWaitingRequests() {
        return new ArrayList<>(waitingRequests);
    }

    public List<Ride> getActiveRides() {
        return new ArrayList<>(activeRides.values());
    }

    public List<Ride> getCompletedRides() {
        return Collections.unmodifiableList(completedRides);
    }

    public Map<String, Double> getRevenueByTaxi() {
        return Collections.unmodifiableMap(revenueByTaxi);
    }

    public DispatchStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = strategy;
    }
}