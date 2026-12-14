import dispatch.Dispatcher;
import dispatch.InvalidRequestException;
import dispatch.NearestTaxiStrategy;
import gui.MainWindow;
import model.ComfortTaxi;
import model.Location;
import model.StandardTaxi;
import model.Taxi;
import model.VanTaxi;
import storage.FleetFile;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Dispatcher dispatcher = new Dispatcher(new NearestTaxiStrategy());
        if (!loadSavedFleet(dispatcher)) {
            addDemoFleet(dispatcher);
        }
        SwingUtilities.invokeLater(() -> new MainWindow(dispatcher).setVisible(true));
    }

    // uses the saved fleet if the file exists and has at least one valid taxi
    private static boolean loadSavedFleet(Dispatcher dispatcher) {
        File file = new File(FleetFile.DEFAULT_FILE);
        if (!file.exists()) {
            return false;
        }
        List<String> errors = new ArrayList<>();
        try {
            List<Taxi> taxis = FleetFile.load(file, errors);
            for (String error : errors) {
                System.err.println(error);
            }
            if (taxis.isEmpty()) {
                return false;
            }
            dispatcher.replaceFleet(taxis);
            return true;
        } catch (IOException e) {
            System.err.println("Could not read " + file.getName() + ": " + e.getMessage());
            return false;
        }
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