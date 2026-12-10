
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class BookingFrame extends JFrame {

    private final String username;
    private final BookingDAO bookingDAO;

    private JTextField passengerField;
    private JTextField trainNameField;
    private JTextField sourceField;
    private JTextField destinationField;
    private JTextField dateField;

    private JComboBox<BookingDAO.TrainInfo> trainCombo;
    private JComboBox<String> classCombo;

    public BookingFrame(String username) {

        this.username = username;
        this.bookingDAO = new BookingDAO();

        setTitle("RailConnect | Book a Ticket");
        setSize(750, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildInterface();
        loadTrains();
    }

    private void buildInterface() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(245, 247, 250));
        main.setBorder(new EmptyBorder(25, 35, 25, 35));

        JLabel heading = new JLabel("Book Your Train Ticket");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(15, 35, 65));

        JLabel subtitle = new JLabel(
                "Enter passenger and journey information below."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(
                headingPanel, BoxLayout.Y_AXIS
        ));
        headingPanel.setBackground(new Color(245, 247, 250));

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(subtitle);

        JPanel form = new JPanel(new GridLayout(7, 2, 15, 15));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 25, 25, 25));

        passengerField = new JTextField();

        trainCombo = new JComboBox<>();

        trainNameField = createReadOnlyField();
        sourceField = createReadOnlyField();
        destinationField = createReadOnlyField();

        classCombo = new JComboBox<>(new String[]{
                "Economy",
                "Business",
                "First Class"
        });

        dateField = new JTextField(LocalDate.now().toString());

        addField(form, "Passenger Name", passengerField);
        addField(form, "Select Train", trainCombo);
        addField(form, "Train Name", trainNameField);
        addField(form, "Source", sourceField);
        addField(form, "Destination", destinationField);
        addField(form, "Travel Class", classCombo);
        addField(form, "Journey Date (YYYY-MM-DD)", dateField);

        trainCombo.addActionListener(e -> updateTrainDetails());

        JButton bookButton = new JButton("CONFIRM BOOKING");
        bookButton.setBackground(new Color(20, 75, 140));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 14));
        bookButton.setFocusPainted(false);
        bookButton.setBorderPainted(false);

        bookButton.addActionListener(e -> bookTicket());

        JButton closeButton = new JButton("CLOSE");
        closeButton.setFont(new Font("Arial", Font.BOLD, 13));
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(new Color(245, 247, 250));
        buttons.add(closeButton);
        buttons.add(bookButton);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(new Color(245, 247, 250));
        center.add(headingPanel, BorderLayout.NORTH);
        center.add(form, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        main.add(center, BorderLayout.CENTER);

        add(main);
    }

    private JTextField createReadOnlyField() {

        JTextField field = new JTextField();
        field.setEditable(false);
        field.setBackground(new Color(240, 243, 247));

        return field;
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 13));

        component.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(fieldLabel);
        panel.add(component);
    }

    private void loadTrains() {

        try {

            List<BookingDAO.TrainInfo> trains =
                    bookingDAO.getAllTrains();

            trainCombo.removeAllItems();

            for (BookingDAO.TrainInfo train : trains) {
                trainCombo.addItem(train);
            }

            if (trains.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No trains are currently available.",
                        "No Trains",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            updateTrainDetails();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load trains: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateTrainDetails() {

        BookingDAO.TrainInfo train =
                (BookingDAO.TrainInfo) trainCombo.getSelectedItem();

        if (train == null) {
            return;
        }

        trainNameField.setText(train.trainName);
        sourceField.setText(train.source);
        destinationField.setText(train.destination);

        setTitle(
                "RailConnect | Train " + train.trainNumber
                + " | Seats: " + train.availableSeats
        );
    }

    private void bookTicket() {

        String passengerName = passengerField.getText().trim();

        BookingDAO.TrainInfo train =
                (BookingDAO.TrainInfo) trainCombo.getSelectedItem();

        String travelClass =
                (String) classCombo.getSelectedItem();

        String dateText = dateField.getText().trim();

        if (passengerName.isEmpty()
                || train == null
                || travelClass == null
                || dateText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all booking fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (passengerName.length() > 100) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passenger name cannot exceed 100 characters.",
                    "Invalid Name",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        LocalDate travelDate;

        try {

            travelDate = LocalDate.parse(dateText);

            if (travelDate.isBefore(LocalDate.now())) {
                throw new DateTimeParseException(
                        "Past date", dateText, 0
                );
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid journey date in YYYY-MM-DD format. "
                    + "The date cannot be in the past.",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Passenger: " + passengerName
                + "\nTrain: " + train.trainName
                + "\nRoute: " + train.source + " to " + train.destination
                + "\nTravel Class: " + travelClass
                + "\nJourney Date: " + travelDate
                + "\n\nConfirm this booking?",
                "Confirm Reservation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            String pnr = bookingDAO.bookTicket(
                    username,
                    passengerName,
                    train.trainNumber,
                    travelClass,
                    travelDate
            );

            JOptionPane.showMessageDialog(
                    this,
                    "YOUR BOOKING IS CONFIRMED!\n\n"
                    + "Passenger: " + passengerName
                    + "\nTrain: " + train.trainName
                    + "\nTrain Number: " + train.trainNumber
                    + "\nSource: " + train.source
                    + "\nDestination: " + train.destination
                    + "\nTravel Class: " + travelClass
                    + "\nJourney Date: " + travelDate
                    + "\n\nPNR: " + pnr,
                    "Booking Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            passengerField.setText("");
            loadTrains();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking failed: " + e.getMessage(),
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE
            );

            loadTrains();
        }
    }
}
