
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ReservationsFrame extends JFrame {

    private final String username;
    private final ReservationDAO reservationDAO;

    private JTable reservationsTable;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    public ReservationsFrame(String username) {

        this.username = username;
        this.reservationDAO = new ReservationDAO();

        setTitle("RailConnect | My Reservations");
        setSize(1150, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 500));

        buildInterface();
        loadReservations();
    }

    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));
        header.setBackground(new Color(245, 247, 250));

        JLabel heading = new JLabel("My Reservations");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(15, 35, 65));

        JLabel subtitle = new JLabel(
            "View and manage your train bookings."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        countLabel = new JLabel("Loading reservations...");
        countLabel.setFont(new Font("Arial", Font.BOLD, 13));
        countLabel.setForeground(new Color(20, 75, 140));

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(12));
        header.add(countLabel);

        // TABLE
        String[] columns = {
            "PNR",
            "Passenger",
            "Train No.",
            "Train Name",
            "Source",
            "Destination",
            "Travel Date",
            "Class",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationsTable = new JTable(tableModel);
        reservationsTable.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );
        reservationsTable.setRowHeight(32);
        reservationsTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        reservationsTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );
        reservationsTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );
        reservationsTable.getTableHeader().setBackground(
            new Color(15, 35, 65)
        );
        reservationsTable.getTableHeader().setForeground(
            Color.WHITE
        );
        reservationsTable.getTableHeader().setReorderingAllowed(false);

        int[] widths = {
            155, 150, 75, 155, 110, 120, 105, 100, 100
        };

        for (int i = 0; i < widths.length; i++) {
            reservationsTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(220, 225, 235)
            )
        );

        // BUTTONS
        JButton refreshButton = new JButton("REFRESH");
        refreshButton.setBackground(new Color(20, 75, 140));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);

        refreshButton.addActionListener(e -> loadReservations());

        JButton closeButton = new JButton("CLOSE");
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        buttonPanel.setBackground(new Color(245, 247, 250));

        buttonPanel.add(closeButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadReservations() {

        tableModel.setRowCount(0);

        try {

            List<ReservationDAO.Reservation> reservations =
                reservationDAO.getReservations(username);

            for (ReservationDAO.Reservation reservation : reservations) {

                tableModel.addRow(new Object[]{
                    reservation.pnr,
                    reservation.passengerName,
                    reservation.trainNumber,
                    reservation.trainName,
                    reservation.source,
                    reservation.destination,
                    reservation.travelDate,
                    reservation.travelClass,
                    reservation.status
                });
            }

            countLabel.setText(
                "Total reservations: " + reservations.size()
            );

            if (reservations.isEmpty()) {
                countLabel.setText("You currently have no reservations.");
            }

        } catch (SQLException e) {

            countLabel.setText("Unable to load reservations.");

            JOptionPane.showMessageDialog(
                this,
                "Could not retrieve reservations:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
