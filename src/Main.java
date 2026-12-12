import dispatch.Dispatcher;
import dispatch.InvalidRequestException;
import dispatch.NearestTaxiStrategy;
import gui.MainWindow;
import model.ComfortTaxi;
import model.Location;
import model.StandardTaxi;
import model.VanTaxi;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Dispatcher dispatcher = new Dispatcher(new NearestTaxiStrategy());
        addDemoFleet(dispatcher);
        SwingUtilities.invokeLater(() -> new MainWindow(dispatcher).setVisible(true));
    }

    private static void addDemoFleet(Dispatcher dispatcher) {
        try {
            dispatcher.addTaxi(new StandardTaxi("T1", "Ion", new Location(2, 3)));
            dispatcher.addTaxi(new StandardTaxi("T2", "Ana", new Location(15, 4)));
            dispatcher.addTaxi(new ComfortTaxi("T3", "Dan", new Location(8, 8)));
            dispatcher.addTaxi(new VanTaxi("T4", "Maria", new Location(4, 16)));
            dispatcher.addTaxi(new ComfortTaxi("T5", "Eva", new Location(18, 18)));
        } catch (InvalidRequestException e) {
            System.err.println(e.getMessage());
        }
    }
}