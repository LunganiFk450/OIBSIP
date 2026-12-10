import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RegisterFrame extends JFrame {

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    private final UserDAO userDAO;

    public RegisterFrame() {

        userDAO = new UserDAO();

        setTitle("RailConnect | Create Account");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT BRANDING PANEL
        JPanel brandingPanel = new JPanel();
        brandingPanel.setBackground(new Color(15, 35, 65));
        brandingPanel.setLayout(new BoxLayout(
                brandingPanel, BoxLayout.Y_AXIS
        ));
        brandingPanel.setBorder(new EmptyBorder(100, 35, 50, 35));

        JLabel logo = new JLabel("RAILCONNECT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel tagline = new JLabel(
                "<html>Create your account<br>"
                + "and start your journey.</html>"
        );
        tagline.setForeground(new Color(210, 220, 235));
        tagline.setFont(new Font("Arial", Font.PLAIN, 20));

        brandingPanel.add(logo);
        brandingPanel.add(Box.createVerticalStrut(25));
        brandingPanel.add(tagline);

        // REGISTRATION PANEL
        JPanel registerPanel = new JPanel();
        registerPanel.setBackground(Color.WHITE);
        registerPanel.setLayout(new BoxLayout(
                registerPanel, BoxLayout.Y_AXIS
        ));
        registerPanel.setBorder(new EmptyBorder(45, 40, 35, 40));

        JLabel heading = new JLabel("Create Account");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(25, 40, 65));

        JLabel subtitle = new JLabel(
                "Register to book your train tickets"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 13));

        emailField = new JTextField();
        styleField(emailField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));

        passwordField = new JPasswordField();
        styleField(passwordField);

        JLabel confirmLabel = new JLabel("Confirm Password");
        confirmLabel.setFont(new Font("Arial", Font.BOLD, 13));

        confirmPasswordField = new JPasswordField();
        styleField(confirmPasswordField);

        JLabel passwordHint = new JLabel(
                "Password must contain at least 8 characters."
        );
        passwordHint.setFont(new Font("Arial", Font.PLAIN, 11));
        passwordHint.setForeground(Color.GRAY);

        JButton registerButton = new JButton("CREATE ACCOUNT");
        registerButton.setBackground(new Color(20, 75, 140));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );
        registerButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JButton backButton = new JButton("BACK TO LOGIN");
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(new Color(20, 75, 140));
        backButton.setFont(new Font("Arial", Font.BOLD, 12));
        backButton.setFocusPainted(false);
        backButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );
        backButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        registerButton.addActionListener(e -> register());

        confirmPasswordField.addActionListener(e -> register());

        backButton.addActionListener(e -> {
            dispose();

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });

        registerPanel.add(heading);
        registerPanel.add(Box.createVerticalStrut(7));
        registerPanel.add(subtitle);
        registerPanel.add(Box.createVerticalStrut(25));

        registerPanel.add(emailLabel);
        registerPanel.add(Box.createVerticalStrut(7));
        registerPanel.add(emailField);
        registerPanel.add(Box.createVerticalStrut(15));

        registerPanel.add(passwordLabel);
        registerPanel.add(Box.createVerticalStrut(7));
        registerPanel.add(passwordField);
        registerPanel.add(Box.createVerticalStrut(5));
        registerPanel.add(passwordHint);
        registerPanel.add(Box.createVerticalStrut(15));

        registerPanel.add(confirmLabel);
        registerPanel.add(Box.createVerticalStrut(7));
        registerPanel.add(confirmPasswordField);
        registerPanel.add(Box.createVerticalStrut(25));

        registerPanel.add(registerButton);
        registerPanel.add(Box.createVerticalStrut(12));
        registerPanel.add(backButton);

        mainPanel.add(brandingPanel);
        mainPanel.add(registerPanel);

        add(mainPanel);
    }

    private void styleField(JTextField field) {

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        field.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    private void register() {

        String email = emailField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        String confirmPassword = new String(
                confirmPasswordField.getPassword()
        );

        // Check empty fields.
        if (email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            showMessage(
                    "Please complete all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate email.
        String emailPattern =
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(emailPattern)) {

            showMessage(
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate password length.
        if (password.length() < 8) {

            showMessage(
                    "Your password must contain at least 8 characters.",
                    "Weak Password",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Confirm passwords.
        if (!password.equals(confirmPassword)) {

            showMessage(
                    "Your passwords do not match.",
                    "Password Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            boolean created =
                    userDAO.createAccount(email, password);

            if (created) {

                JOptionPane.showMessageDialog(
                        this,
                        "Your RailConnect account has been created!"
                        + "\nYou can now sign in using your email address.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

                LoginFrame loginFrame = new LoginFrame(email);
                loginFrame.setVisible(true);

            } else {

                showMessage(
                        "An account with this email address already exists.",
                        "Email Already Registered",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException ex) {

            showMessage(
                    "Could not create your account: " + ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    }

    private void showMessage(
            String message,
            String title,
            int messageType) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                messageType
        );
    }
}