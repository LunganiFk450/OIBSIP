import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;

    private final UserDAO userDAO;

    public LoginFrame() {
        this("");
    }

    public LoginFrame(String email) {

        userDAO = new UserDAO();

        setTitle("RailConnect | Login");
        setSize(850, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT PANEL
        JPanel brandingPanel = new JPanel();
        brandingPanel.setBackground(new Color(15, 35, 65));
        brandingPanel.setLayout(new BoxLayout(
                brandingPanel, BoxLayout.Y_AXIS
        ));
        brandingPanel.setBorder(new EmptyBorder(80, 35, 50, 35));

        JLabel logo = new JLabel("RAILCONNECT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel tagline = new JLabel(
                "<html>Your journey,<br>our responsibility.</html>"
        );
        tagline.setForeground(new Color(210, 220, 235));
        tagline.setFont(new Font("Arial", Font.PLAIN, 20));

        brandingPanel.add(logo);
        brandingPanel.add(Box.createVerticalStrut(25));
        brandingPanel.add(tagline);

        // RIGHT PANEL
        JPanel loginPanel = new JPanel();
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setLayout(new BoxLayout(
                loginPanel, BoxLayout.Y_AXIS
        ));
        loginPanel.setBorder(new EmptyBorder(55, 45, 35, 45));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(25, 40, 65));

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JLabel usernameLabel = new JLabel("Username / Email");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 13));

        usernameField = new JTextField(email);
        usernameField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );
        usernameField.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton loginButton = new JButton("SIGN IN");
        loginButton.setBackground(new Color(20, 75, 140));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );
        loginButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JButton registerButton = new JButton("CREATE ACCOUNT");
        registerButton.setBackground(Color.WHITE);
        registerButton.setForeground(new Color(20, 75, 140));
        registerButton.setFont(new Font("Arial", Font.BOLD, 13));
        registerButton.setFocusPainted(false);
        registerButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );
        registerButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        loginButton.addActionListener(e -> login());

        passwordField.addActionListener(e -> login());

        registerButton.addActionListener(e -> {
            dispose();

            RegisterFrame registerFrame = new RegisterFrame();
            registerFrame.setVisible(true);
        });

        loginPanel.add(heading);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(subtitle);
        loginPanel.add(Box.createVerticalStrut(30));

        loginPanel.add(usernameLabel);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(usernameField);
        loginPanel.add(Box.createVerticalStrut(18));

        loginPanel.add(passwordLabel);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(passwordField);
        loginPanel.add(Box.createVerticalStrut(25));

        loginPanel.add(loginButton);
        loginPanel.add(Box.createVerticalStrut(15));

        JLabel accountLabel = new JLabel("New to RailConnect?");
        accountLabel.setForeground(Color.GRAY);
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        accountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginPanel.add(accountLabel);
        loginPanel.add(Box.createVerticalStrut(5));
        loginPanel.add(registerButton);

        mainPanel.add(brandingPanel);
        mainPanel.add(loginPanel);

        add(mainPanel);
    }

    private void login() {

        String username = usernameField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            boolean authenticated =
                    userDAO.authenticate(username, password);

            if (authenticated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome to RailConnect!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

                DashboardFrame dashboard =
                        new DashboardFrame(username);

                dashboard.setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Access denied. Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    }
}