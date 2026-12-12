package gui;

import dispatch.Dispatcher;
import dispatch.InvalidRequestException;
import model.Location;
import model.RideRequest;
import model.TaxiFactory;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class NewRequestDialog extends JDialog {
    private final Dispatcher dispatcher;
    private final JTextField nameField = new JTextField(12);
    private final JTextField pickupXField = new JTextField(4);
    private final JTextField pickupYField = new JTextField(4);
    private final JTextField destinationXField = new JTextField(4);
    private final JTextField destinationYField = new JTextField(4);
    private final JTextField passengersField = new JTextField("1", 4);
    private final JComboBox<String> typeBox = new JComboBox<>(TaxiFactory.TYPES);
    private RideRequest createdRequest;

    public NewRequestDialog(JFrame owner, Dispatcher dispatcher) {
        super(owner, "New ride request", true);
        this.dispatcher = dispatcher;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Passenger name:"));
        form.add(nameField);
        form.add(new JLabel("Pickup X (0-20):"));
        form.add(pickupXField);
        form.add(new JLabel("Pickup Y (0-20):"));
        form.add(pickupYField);
        form.add(new JLabel("Destination X (0-20):"));
        form.add(destinationXField);
        form.add(new JLabel("Destination Y (0-20):"));
        form.add(destinationYField);
        form.add(new JLabel("Passengers:"));
        form.add(passengersField);
        form.add(new JLabel("Taxi type:"));
        form.add(typeBox);

        JButton okButton = new JButton("Add request");
        JButton cancelButton = new JButton("Cancel");
        okButton.addActionListener(e -> submit());
        cancelButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout(10, 10));
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    // the dialog is modal, so setVisible blocks until it is closed
    public RideRequest showDialog() {
        setVisible(true);
        return createdRequest;
    }

    private void submit() {
        try {
            Location pickup = new Location(readInt(pickupXField, "Pickup X"), readInt(pickupYField, "Pickup Y"));
            Location destination = new Location(readInt(destinationXField, "Destination X"),
                    readInt(destinationYField, "Destination Y"));
            int passengers = readInt(passengersField, "Passengers");
            createdRequest = dispatcher.addRequest(nameField.getText(), pickup, destination, passengers,
                    (String) typeBox.getSelectedItem());
            dispose();
        } catch (InvalidRequestException e) {
            showError(e.getMessage());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid request", JOptionPane.ERROR_MESSAGE);
    }

    static int readInt(JTextField field, String label) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number");
        }
    }
}