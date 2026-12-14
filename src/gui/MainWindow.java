package gui;

import dispatch.DispatchStrategy;
import dispatch.Dispatcher;
import dispatch.FewestRidesStrategy;
import dispatch.InvalidRequestException;
import dispatch.NearestTaxiStrategy;
import dispatch.NoAvailableTaxiException;
import model.Location;
import model.Ride;
import model.RideRequest;
import model.Taxi;
import model.TaxiFactory;
import storage.FleetFile;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainWindow extends JFrame {
    private static final String FLEET_FILE = FleetFile.DEFAULT_FILE;

    private final Dispatcher dispatcher;
    private final JTextArea taxiArea = createTextArea();
    private final JTextArea rideArea = createTextArea();
    private final JTextArea logArea = createTextArea();
    private final JLabel revenueLabel = new JLabel();
    private final JComboBox<DispatchStrategy> strategyBox =
            new JComboBox<>(new DispatchStrategy[]{new NearestTaxiStrategy(), new FewestRidesStrategy()});

    public MainWindow(Dispatcher dispatcher) {
        super("Taxi Dispatch");
        this.dispatcher = dispatcher;
        dispatcher.setStrategy((DispatchStrategy) strategyBox.getSelectedItem());

        setJMenuBar(createMenuBar());
        setLayout(new BorderLayout(5, 5));
        add(createControlPanel(), BorderLayout.NORTH);
        add(createListsPanel(), BorderLayout.CENTER);
        logArea.setRows(6);
        add(createTitledPanel("Log", logArea), BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        refresh();
        log("Ready. " + dispatcher.getTaxis().size() + " taxis in the fleet.");
    }

    private static JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }

    private JMenuBar createMenuBar() {
        JMenuItem saveItem = new JMenuItem("Save fleet");
        JMenuItem loadItem = new JMenuItem("Load fleet");
        JMenuItem exitItem = new JMenuItem("Exit");
        saveItem.addActionListener(e -> saveFleet());
        loadItem.addActionListener(e -> loadFleet());
        exitItem.addActionListener(e -> dispose());

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenuItem revenueItem = new JMenuItem("Revenue per taxi");
        JMenuItem historyItem = new JMenuItem("Completed rides");
        revenueItem.addActionListener(e -> showRevenueReport());
        historyItem.addActionListener(e -> showCompletedRides());

        JMenu reportsMenu = new JMenu("Reports");
        reportsMenu.add(revenueItem);
        reportsMenu.add(historyItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        menuBar.add(reportsMenu);
        return menuBar;
    }

    private JPanel createControlPanel() {
        JButton newRequestButton = new JButton("New request");
        JButton dispatchButton = new JButton("Dispatch next");
        JButton completeButton = new JButton("Complete ride");
        JButton cancelButton = new JButton("Cancel request");
        JButton addTaxiButton = new JButton("Add taxi");

        newRequestButton.addActionListener(e -> newRequest());
        dispatchButton.addActionListener(e -> dispatchNext());
        completeButton.addActionListener(e -> completeRide());
        cancelButton.addActionListener(e -> cancelRequest());
        addTaxiButton.addActionListener(e -> addTaxi());
        strategyBox.addActionListener(e -> changeStrategy());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(newRequestButton);
        buttons.add(dispatchButton);
        buttons.add(completeButton);
        buttons.add(cancelButton);
        buttons.add(addTaxiButton);

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settings.add(new JLabel("Strategy:"));
        settings.add(strategyBox);
        settings.add(new JLabel("     "));
        settings.add(revenueLabel);

        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.add(buttons);
        panel.add(settings);
        return panel;
    }

    private JPanel createListsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 5, 5));
        panel.add(createTitledPanel("Taxis", taxiArea));
        panel.add(createTitledPanel("Requests and rides", rideArea));
        return panel;
    }

    private JPanel createTitledPanel(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private void newRequest() {
        RideRequest request = new NewRequestDialog(this, dispatcher).showDialog();
        if (request != null) {
            log("New request " + request);
            refresh();
        }
    }

    private void dispatchNext() {
        if (dispatcher.getWaitingRequests().isEmpty()) {
            showInfo("There are no waiting requests.");
            return;
        }
        try {
            Ride ride = dispatcher.dispatchNext();
            log("Dispatched " + ride + " (strategy: " + dispatcher.getStrategy().getName() + ")");
        } catch (NoAvailableTaxiException e) {
            log(e.getMessage());
            showError(e.getMessage());
        }
        refresh();
    }

    private void completeRide() {
        List<Ride> active = dispatcher.getActiveRides();
        if (active.isEmpty()) {
            showInfo("There are no rides in progress.");
            return;
        }
        Ride ride = (Ride) choose("Complete ride", active.toArray());
        if (ride != null) {
            dispatcher.completeRide(ride.getId());
            log("Completed " + ride);
            refresh();
        }
    }

    private void cancelRequest() {
        List<RideRequest> waiting = dispatcher.getWaitingRequests();
        if (waiting.isEmpty()) {
            showInfo("There are no waiting requests.");
            return;
        }
        RideRequest request = (RideRequest) choose("Cancel request", waiting.toArray());
        if (request != null && dispatcher.cancelRequest(request.getId())) {
            log("Cancelled request " + request);
            refresh();
        }
    }

    private void addTaxi() {
        JTextField idField = new JTextField(6);
        JTextField driverField = new JTextField(10);
        JComboBox<String> typeBox = new JComboBox<>(TaxiFactory.TYPES);
        JTextField xField = new JTextField("0", 4);
        JTextField yField = new JTextField("0", 4);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Taxi id:"));
        form.add(idField);
        form.add(new JLabel("Driver name:"));
        form.add(driverField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("X (0-20):"));
        form.add(xField);
        form.add(new JLabel("Y (0-20):"));
        form.add(yField);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add taxi",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String id = readText(idField, "Taxi id");
            String driver = readText(driverField, "Driver name");
            Location position = new Location(NewRequestDialog.readInt(xField, "X"),
                    NewRequestDialog.readInt(yField, "Y"));
            Taxi taxi = TaxiFactory.create((String) typeBox.getSelectedItem(), id, driver, position);
            dispatcher.addTaxi(taxi);
            log("Added taxi " + taxi);
            refresh();
        } catch (InvalidRequestException e) {
            showError(e.getMessage());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void changeStrategy() {
        DispatchStrategy strategy = (DispatchStrategy) strategyBox.getSelectedItem();
        dispatcher.setStrategy(strategy);
        log("Strategy changed to: " + strategy.getName());
    }

    private void saveFleet() {
        try {
            FleetFile.save(dispatcher.getTaxis(), new File(FLEET_FILE));
            log("Saved " + dispatcher.getTaxis().size() + " taxis to " + FLEET_FILE);
        } catch (IOException e) {
            showError("Could not save the fleet: " + e.getMessage());
        }
    }

    private void loadFleet() {
        if (!dispatcher.getActiveRides().isEmpty()) {
            showError("Complete all rides in progress before loading a fleet.");
            return;
        }
        File file = new File(FLEET_FILE);
        if (!file.exists()) {
            showError("No saved fleet found at " + file.getAbsolutePath());
            return;
        }
        List<String> errors = new ArrayList<>();
        try {
            List<Taxi> taxis = FleetFile.load(file, errors);
            dispatcher.replaceFleet(taxis);
            log("Loaded " + taxis.size() + " taxis from " + FLEET_FILE);
            if (!errors.isEmpty()) {
                showTextReport("Some lines were skipped", String.join("\n", errors));
            }
            refresh();
        } catch (IOException e) {
            showError("Could not read the fleet: " + e.getMessage());
        }
    }

    private void showRevenueReport() {
        Map<String, Double> revenue = dispatcher.getRevenueByTaxi();
        if (revenue.isEmpty()) {
            showInfo("No rides have been completed yet.");
            return;
        }
        StringBuilder report = new StringBuilder();
        for (Map.Entry<String, Double> entry : revenue.entrySet()) {
            report.append(entry.getKey() + ": " + String.format("%.2f", entry.getValue()) + " RON\n");
        }
        report.append("\nTotal: " + String.format("%.2f", dispatcher.getTotalRevenue()) + " RON");
        showTextReport("Revenue per taxi", report.toString());
    }

    private void showCompletedRides() {
        List<Ride> rides = dispatcher.getCompletedRides();
        if (rides.isEmpty()) {
            showInfo("No rides have been completed yet.");
            return;
        }
        StringBuilder report = new StringBuilder();
        for (Ride ride : rides) {
            report.append(ride).append('\n');
        }
        showTextReport("Completed rides", report.toString());
    }

    private void refresh() {
        StringBuilder taxis = new StringBuilder();
        for (Taxi taxi : dispatcher.getTaxis()) {
            taxis.append(taxi).append('\n');
        }
        taxiArea.setText(taxis.toString());

        List<RideRequest> waiting = dispatcher.getWaitingRequests();
        List<Ride> active = dispatcher.getActiveRides();
        StringBuilder rides = new StringBuilder();
        rides.append("WAITING (").append(waiting.size()).append(")\n");
        for (RideRequest request : waiting) {
            rides.append(request).append('\n');
        }
        rides.append("\nIN PROGRESS (").append(active.size()).append(")\n");
        for (Ride ride : active) {
            rides.append(ride).append('\n');
        }
        rideArea.setText(rides.toString());

        revenueLabel.setText(String.format("Total revenue: %.2f RON", dispatcher.getTotalRevenue()));
    }

    private Object choose(String title, Object[] options) {
        return JOptionPane.showInputDialog(this, "Choose one:", title,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
    }

    private String readText(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty() || text.contains(";")) {
            throw new IllegalArgumentException(label + " must not be empty or contain ';'");
        }
        return text;
    }

    private void log(String message) {
        logArea.append(message + "\n");
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Taxi Dispatch", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Taxi Dispatch", JOptionPane.ERROR_MESSAGE);
    }

    private void showTextReport(String title, String text) {
        JTextArea area = createTextArea();
        area.setText(text);
        area.setRows(12);
        area.setColumns(50);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }
}