import dispatch.Dispatcher;
import dispatch.InvalidRequestException;
import dispatch.NearestTaxiStrategy;
import dispatch.NoAvailableTaxiException;
import model.Location;
import model.Ride;
import model.StandardTaxi;
import model.Taxi;
import model.VanTaxi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DispatcherTest {
    private static final double DELTA = 0.001;

    private Dispatcher dispatcher;
    private Taxi standard;
    private Taxi van;

    @BeforeEach
    void setUp() throws InvalidRequestException {
        dispatcher = new Dispatcher(new NearestTaxiStrategy());
        standard = new StandardTaxi("T1", "Ion", new Location(0, 0));
        van = new VanTaxi("T2", "Maria", new Location(10, 10));
        dispatcher.addTaxi(standard);
        dispatcher.addTaxi(van);
    }

    @Test
    void dispatchAssignsMatchingTaxi() throws Exception {
        dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 2, Taxi.STANDARD);

        Ride ride = dispatcher.dispatchNext();

        assertSame(standard, ride.getTaxi());
        assertFalse(standard.isAvailable());
        assertEquals(0, dispatcher.getWaitingRequests().size());
        assertEquals(1, dispatcher.getActiveRides().size());
    }

    @Test
    void requestStaysInQueueWhenNoTaxiIsFree() throws Exception {
        dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 2, Taxi.STANDARD);
        dispatcher.addRequest("Ion", new Location(2, 2), new Location(6, 6), 1, Taxi.STANDARD);
        dispatcher.dispatchNext();

        assertThrows(NoAvailableTaxiException.class, () -> dispatcher.dispatchNext());
        assertEquals(1, dispatcher.getWaitingRequests().size());
    }

    @Test
    void completeRideFreesTaxiAndRecordsRevenue() throws Exception {
        dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 2, Taxi.STANDARD);
        Ride ride = dispatcher.dispatchNext();

        dispatcher.completeRide(ride.getId());

        assertTrue(standard.isAvailable());
        assertEquals(new Location(4, 5), standard.getPosition());
        assertEquals(1, standard.getCompletedRides());
        assertEquals(22.5, dispatcher.getRevenueByTaxi().get("T1"), DELTA); // 5 + 2.5 * 7
        assertEquals(22.5, dispatcher.getTotalRevenue(), DELTA);
    }

    @Test
    void tooManyPassengersAreRejected() {
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 5, Taxi.STANDARD));
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 8, Taxi.VAN));
    }

    @Test
    void zeroPassengersAreRejected() {
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 0, Taxi.STANDARD));
    }

    @Test
    void samePickupAndDestinationIsRejected() {
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addRequest("Ana", new Location(3, 3), new Location(3, 3), 1, Taxi.STANDARD));
    }

    @Test
    void emptyNameIsRejected() {
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addRequest("  ", new Location(1, 1), new Location(4, 5), 1, Taxi.STANDARD));
    }

    @Test
    void duplicateTaxiIdIsRejected() {
        assertThrows(InvalidRequestException.class, () ->
                dispatcher.addTaxi(new StandardTaxi("T1", "Other", new Location(5, 5))));
    }

    @Test
    void cancelRemovesWaitingRequest() throws Exception {
        int id = dispatcher.addRequest("Ana", new Location(1, 1), new Location(4, 5), 2, Taxi.STANDARD).getId();

        assertTrue(dispatcher.cancelRequest(id));
        assertEquals(0, dispatcher.getWaitingRequests().size());
    }

    @Test
    void dispatchWithEmptyQueueFails() {
        assertThrows(IllegalStateException.class, () -> dispatcher.dispatchNext());
    }

    @Test
    void completingUnknownRideFails() {
        assertThrows(IllegalArgumentException.class, () -> dispatcher.completeRide(999));
    }
}