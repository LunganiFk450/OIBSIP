
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CancellationFrame extends JFrame {

    private final String username;
    private final CancellationDAO cancellationDAO;

    private JTextField pnrField;
    private JTextArea ticketDetails;
    private JButton cancelButton;

    private CancellationDAO.Ticket currentTicket;

    public CancellationFrame(String username) {

        this.username = username;
        this.cancellationDAO = new CancellationDAO();

        setTitle("RailConnect | Cancel Reservation");
        setSize(700, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildInterface();
    }

    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));
        header.setBackground(new Color(245, 247, 250));

        JLabel heading = new JLabel("Cancel Reservation");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(15, 35, 65));

        JLabel subtitle = new JLabel(
            "Enter your booking reference to retrieve your ticket."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // PNR SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel inputPanel = new JPanel(new BorderLayout(0, 8));
        inputPanel.setBackground(Color.WHITE);

        JLabel pnrLabel = new JLabel("Reservation PNR");
        pnrLabel.setFont(new Font("Arial", Font.BOLD, 13));

        pnrField = new JTextField();
        pnrField.setFont(new Font("Arial", Font.PLAIN, 15));

        inputPanel.add(pnrLabel, BorderLayout.NORTH);
        inputPanel.add(pnrField, BorderLayout.CENTER);

        JButton searchButton = new JButton("SEARCH");
        searchButton.setBackground(new Color(20, 75, 140));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(new Font("Arial", Font.BOLD, 12));
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);

        searchButton.addActionListener(e -> searchTicket());

        searchPanel.add(inputPanel, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // TICKET DETAILS
        JPanel detailsPanel = new JPanel(new BorderLayout(0, 10));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 225, 235)
            ),
            new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel detailsHeading = new JLabel("Reservation Details");
        detailsHeading.setFont(new Font("Arial", Font.BOLD, 17));
        detailsHeading.setForeground(new Color(15, 35, 65));

        ticketDetails = new JTextArea();
        ticketDetails.setEditable(false);
        ticketDetails.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ticketDetails.setBackground(new Color(248, 249, 252));
        ticketDetails.setBorder(new EmptyBorder(12, 12, 12, 12));
        ticketDetails.setText(
            "Enter your PNR above and click SEARCH.\n\n"
            + "Your reservation details will appear here."
        );

        ticketDetails.setCaretPosition(0);

        detailsPanel.add(detailsHeading, BorderLayout.NORTH);
        detailsPanel.add(
            new JScrollPane(ticketDetails),
            BorderLayout.CENTER
        );

        // BUTTONS
        cancelButton = new JButton("CANCEL RESERVATION");
        cancelButton.setBackground(new Color(180, 55, 55));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 13));
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setEnabled(false);

        cancelButton.addActionListener(e -> cancelTicket());

        JButton closeButton = new JButton("CLOSE");
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        buttons.setBackground(new Color(245, 247, 250));

        buttons.add(closeButton);
        buttons.add(cancelButton);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(new Color(245, 247, 250));
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(detailsPanel, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void searchTicket() {

        String pnr = pnrField.getText().trim();

        if (pnr.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your PNR.",
                "Missing PNR",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            currentTicket = cancellationDAO.findTicket(
                username, pnr
            );

            if (currentTicket == null) {

                ticketDetails.setText(
                    "No reservation was found for this PNR "
                    + "under your account."
                );

                cancelButton.setEnabled(false);
                return;
            }

            displayTicket(currentTicket);

            cancelButton.setEnabled(
                "CONFIRMED".equalsIgnoreCase(currentTicket.status)
            );

            if (!cancelButton.isEnabled()) {

                ticketDetails.append(
                    "\n\nThis reservation cannot be cancelled "
                    + "because it is not confirmed."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not retrieve reservation: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void displayTicket(CancellationDAO.Ticket ticket) {

        String details = """
            ========================================
                  RAILCONNECT RESERVATION
            ========================================

            PNR              : %s
            Passenger Name   : %s
            Train Number     : %d
            Train Name       : %s

            Source           : %s
            Destination      : %s

            Travel Date      : %s
            Travel Class     : %s
            Booking Date     : %s
            Status           : %s

            ========================================
            """.formatted(
                ticket.pnr,
                ticket.passengerName,
                ticket.trainNumber,
                ticket.trainName,
                ticket.source,
                ticket.destination,
                ticket.travelDate,
                ticket.travelClass,
                ticket.bookingDate,
                ticket.status
            );

        ticketDetails.setText(details);
        ticketDetails.setCaretPosition(0);
    }

    private void cancelTicket() {

        if (currentTicket == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel this reservation?\n\n"
            + "PNR: " + currentTicket.pnr
            + "\nPassenger: " + currentTicket.passengerName
            + "\nTrain: " + currentTicket.trainName
            + "\n\nThis action will permanently delete the reservation.",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            cancellationDAO.cancelTicket(
                username,
                currentTicket.pnr
            );

            JOptionPane.showMessageDialog(
                this,
                "Your reservation has been cancelled successfully.\n"
                + "The train seat has been restored.",
                "Cancellation Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            currentTicket = null;
            pnrField.setText("");
            cancelButton.setEnabled(false);

            ticketDetails.setText(
                "Reservation cancelled successfully.\n\n"
                + "You can search for another reservation."
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Cancellation failed: " + e.getMessage(),
                "Cancellation Error",
                JOptionPane.ERROR_MESSAGE
            );

            // Refresh the ticket state in case it changed.
            searchTicket();
        }
    }
}
