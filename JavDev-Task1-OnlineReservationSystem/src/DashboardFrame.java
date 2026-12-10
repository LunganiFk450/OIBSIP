
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DashboardFrame extends JFrame {

    private final String username;
    private JPanel contentPanel;

    private final Color navy = new Color(15, 35, 65);
    private final Color blue = new Color(20, 75, 140);
    private final Color background = new Color(245, 247, 250);

    public DashboardFrame(String username) {

        this.username = username;

        setTitle("RailConnect | Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(navy);
        sidebar.setLayout(new BoxLayout(
            sidebar, BoxLayout.Y_AXIS
        ));
        sidebar.setBorder(new EmptyBorder(30, 20, 25, 20));

        JLabel logo = new JLabel("RAILCONNECT");
        logo.setFont(new Font("Arial", Font.BOLD, 23));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setForeground(new Color(170, 190, 215));
        menuLabel.setFont(new Font("Arial", Font.BOLD, 11));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(55));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(20));

        addMenuButton(sidebar, "Dashboard", this::showDashboard);
        addMenuButton(sidebar, "Book a Ticket", this::openBooking);
        addMenuButton(sidebar, "My Reservations", this::openReservations);
        addMenuButton(sidebar, "Cancel Reservation", this::openCancellation);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("LOG OUT");
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );
        logoutButton.setBackground(new Color(180, 55, 55));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 13));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);

        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        // CONTENT AREA
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(background);
        contentPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);

        showDashboard();
    }

    private void addMenuButton(
        JPanel sidebar,
        String text,
        Runnable action
    ) {

        JButton button = new JButton(text);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(navy);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> action.run());

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private void showDashboard() {

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(0, 25));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));
        header.setBackground(background);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 29));
        heading.setForeground(navy);

        JLabel welcome = new JLabel("Welcome back, " + username);
        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(Color.GRAY);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(welcome);

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setBackground(background);

        cards.add(createCard(
            "BOOK TICKETS",
            "Reserve your next journey",
            "Book Now",
            this::openBooking
        ));

        cards.add(createCard(
            "MY RESERVATIONS",
            "View your booked journeys",
            "View Bookings",
            this::openReservations
        ));

        cards.add(createCard(
            "CANCEL TICKET",
            "Cancel using your PNR",
            "Cancel Ticket",
            this::openCancellation
        ));

        JPanel center = new JPanel(new BorderLayout(0, 25));
        center.setBackground(background);
        center.add(header, BorderLayout.NORTH);
        center.add(cards, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 230, 238)
            ),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel footerText = new JLabel(
            "RAILCONNECT | Train Reservation System"
        );
        footerText.setFont(new Font("Arial", Font.BOLD, 13));
        footerText.setForeground(navy);

        JLabel footerSubtext = new JLabel(
            "Manage your train journeys in one place."
        );
        footerSubtext.setForeground(Color.GRAY);

        JPanel footerContent = new JPanel();
        footerContent.setLayout(new BoxLayout(
            footerContent, BoxLayout.Y_AXIS
        ));
        footerContent.setBackground(Color.WHITE);

        footerContent.add(footerText);
        footerContent.add(Box.createVerticalStrut(8));
        footerContent.add(footerSubtext);

        footer.add(footerContent, BorderLayout.CENTER);

        contentPanel.add(center, BorderLayout.CENTER);
        contentPanel.add(footer, BorderLayout.SOUTH);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createCard(
        String title,
        String description,
        String buttonText,
        Runnable action
    ) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(
            card, BoxLayout.Y_AXIS
        ));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 230, 238)
            ),
            new EmptyBorder(22, 18, 22, 18)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(navy);

        JLabel descriptionLabel = new JLabel(
            "<html>" + description + "</html>"
        );
        descriptionLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );
        descriptionLabel.setForeground(Color.GRAY);

        JButton actionButton = new JButton(buttonText);
        actionButton.setBackground(blue);
        actionButton.setForeground(Color.WHITE);
        actionButton.setFocusPainted(false);
        actionButton.setBorderPainted(false);
        actionButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        actionButton.addActionListener(e -> action.run());

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(descriptionLabel);
        card.add(Box.createVerticalStrut(25));
        card.add(actionButton);

        return card;
    }

    private void openBooking() {

        BookingFrame frame = new BookingFrame(username);
        frame.setVisible(true);
    }

    private void openReservations() {

        ReservationsFrame frame = new ReservationsFrame(username);
        frame.setVisible(true);
    }

    private void openCancellation() {

        CancellationFrame frame = new CancellationFrame(username);
        frame.setVisible(true);
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }
}
