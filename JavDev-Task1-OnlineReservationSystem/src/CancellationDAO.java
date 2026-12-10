
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CancellationDAO {

    public static class Ticket {

        public String pnr;
        public String passengerName;
        public int trainNumber;
        public String trainName;
        public String source;
        public String destination;
        public String travelDate;
        public String travelClass;
        public String bookingDate;
        public String status;

        public Ticket(
                String pnr,
                String passengerName,
                int trainNumber,
                String trainName,
                String source,
                String destination,
                String travelDate,
                String travelClass,
                String bookingDate,
                String status
        ) {
            this.pnr = pnr;
            this.passengerName = passengerName;
            this.trainNumber = trainNumber;
            this.trainName = trainName;
            this.source = source;
            this.destination = destination;
            this.travelDate = travelDate;
            this.travelClass = travelClass;
            this.bookingDate = bookingDate;
            this.status = status;
        }
    }

    public Ticket findTicket(String username, String pnr)
            throws SQLException {

        String sql = """
            SELECT
                r.pnr,
                r.passenger_name,
                r.train_number,
                COALESCE(t.train_name, 'Unknown Train') AS train_name,
                r.source,
                r.destination,
                r.travel_date,
                r.travel_class,
                r.booking_date,
                r.status
            FROM reservations r
            LEFT JOIN trains t
                ON r.train_number = t.train_number
            WHERE r.pnr = ?
              AND r.username = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, pnr.trim());
            statement.setString(2, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new Ticket(
                        result.getString("pnr"),
                        result.getString("passenger_name"),
                        result.getInt("train_number"),
                        result.getString("train_name"),
                        result.getString("source"),
                        result.getString("destination"),
                        result.getString("travel_date"),
                        result.getString("travel_class"),
                        result.getString("booking_date"),
                        result.getString("status")
                    );
                }
            }
        }

        return null;
    }

    public void cancelTicket(String username, String pnr)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int trainNumber;
                String status;

                // Verify that this reservation belongs to the user.
                String findSql = """
                    SELECT train_number, status
                    FROM reservations
                    WHERE pnr = ?
                      AND username = ?
                    """;

                try (PreparedStatement statement =
                        connection.prepareStatement(findSql)) {

                    statement.setString(1, pnr.trim());
                    statement.setString(2, username);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                "Reservation not found for your account."
                            );
                        }

                        trainNumber = result.getInt("train_number");
                        status = result.getString("status");
                    }
                }

                if (!"CONFIRMED".equalsIgnoreCase(status)) {
                    throw new SQLException(
                        "This reservation is not confirmed or has already been cancelled."
                    );
                }

                // Delete the reservation.
                String deleteSql = """
                    DELETE FROM reservations
                    WHERE pnr = ?
                      AND username = ?
                      AND status = 'CONFIRMED'
                    """;

                try (PreparedStatement statement =connection.prepareStatement(deleteSql)) {

                    statement.setString(1, pnr.trim());
                    statement.setString(2, username);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "The reservation could not be deleted."
                        );
                    }
                }

                // Restore the available train seat.
                String restoreSql = """
                    UPDATE trains
                    SET available_seats = available_seats + 1
                    WHERE train_number = ?
                    """;

                try (PreparedStatement statement =
                        connection.prepareStatement(restoreSql)) {

                    statement.setInt(1, trainNumber);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "Could not restore the train seat."
                        );
                    }
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }
}
