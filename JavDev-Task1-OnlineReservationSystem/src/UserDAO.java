import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserDAO {

    private static final int ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final String HASH_PREFIX = "PBKDF2$";

    // Authenticate existing and newly registered users.
    public boolean authenticate(String username, String password)
            throws SQLException {

        String sql = "SELECT password FROM users WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username.trim());

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return false;
                }

                String storedPassword = result.getString("password");

                // New accounts use hashed passwords.
                if (storedPassword.startsWith(HASH_PREFIX)) {
                    return verifyPassword(password, storedPassword);
                }

                // Existing accounts use plaintext passwords.
                if (storedPassword.equals(password)) {

                    // Upgrade the existing password to a secure hash.
                    String newHash = hashPassword(password);

                    String updateSql =
                            "UPDATE users SET password = ? WHERE username = ?";

                    try (PreparedStatement update =
                                 connection.prepareStatement(updateSql)) {

                        update.setString(1, newHash);
                        update.setString(2, username.trim());
                        update.executeUpdate();
                    }

                    return true;
                }

                return false;
            }
        }
    }

    // Register a new account using an email address.
    public boolean createAccount(String email, String password)
            throws SQLException {

        String normalizedEmail = email.trim().toLowerCase();

        String checkSql =
                "SELECT id FROM users WHERE LOWER(username) = LOWER(?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement check =
                     connection.prepareStatement(checkSql)) {

            check.setString(1, normalizedEmail);

            try (ResultSet result = check.executeQuery()) {
                if (result.next()) {
                    return false;
                }
            }

            String insertSql =
                    "INSERT INTO users (username, password) VALUES (?, ?)";

            try (PreparedStatement insert =
                         connection.prepareStatement(insertSql)) {

                insert.setString(1, normalizedEmail);
                insert.setString(2, hashPassword(password));

                insert.executeUpdate();
                return true;
            }
        }
    }

    // Generate a secure password hash.
    private String hashPassword(String password) {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt, ITERATIONS);

        return HASH_PREFIX
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verify a password against its stored hash.
    private boolean verifyPassword(String password, String storedHash) {

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            byte[] actualHash =
                    generateHash(password, salt, iterations);

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }

    // PBKDF2 hashing using Java's built-in security library.
    private byte[] generateHash(
            String password,
            byte[] salt,
            int iterations) {

        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(specification).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not secure the password.", e
            );

        } finally {
            specification.clearPassword();
        }
    }
}