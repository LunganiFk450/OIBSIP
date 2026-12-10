
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingDAO {

    public static class TrainInfo {
        public int trainNumber;
        public String trainName;
        public String source;
        public String destination;
        public String departureTime;
        public String arrivalTime;
        public int availableSeats;

        public TrainInfo(
                int trainNumber,
                String trainName,
                String source,
                String destination,
                String departureTime,
                String arrivalTime,
                int availableSeats
        ) {
            this.trainNumber = trainNumber;
            this.trainName = trainName;
            this.source = source;
            this.destination = destination;
            this.departureTime = departureTime;
            this.arrivalTime = arrivalTime;
            this.availableSeats = availableSeats;
        }

        @Override
        public String toString() {
            return trainNumber + " - " + trainName;
        }
    }

    public List<TrainInfo> getAllTrains() throws SQLException {

        List<TrainInfo> trains = new ArrayList<>();

        String sql = """
            SELECT train_number, train_name, source, destination,
                   departure_time, arrival_time, available_seats
            FROM trains
            ORDER BY train_number
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                trains.add(new TrainInfo(
                        result.getInt("train_number"),
                        result.getString("train_name"),
                        result.getString("source"),
                        result.getString("destination"),
                        result.getString("departure_time"),
                        result.getString("arrival_time"),
                        result.getInt("available_seats")
                ));
            }
        }

        return trains;
    }

    public String bookTicket(
            String username,
            String passengerName,
            int trainNumber,
            String travelClass,
            LocalDate travelDate
    ) throws SQLException {

        if (travelDate.isBefore(LocalDate.now())) {
            throw new SQLException("Travel date cannot be in the past.");
        }

        String pnr = "ORS" +
                UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase();

        String source;
        String destination;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Get train details and check availability.
                String findTrain = """
                    SELECT source, destination
                    FROM trains
                    WHERE train_number = ?
                      AND available_seats > 0
                    """;

                try (PreparedStatement statement =
                             connection.prepareStatement(findTrain)) {

                    statement.setInt(1, trainNumber);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Train not found or no seats available."
                            );
                        }

                        source = result.getString("source");
                        destination = result.getString("destination");
                    }
                }

                // Reserve one seat safely.
                String updateSeats = """
                    UPDATE trains
                    SET available_seats = available_seats - 1
                    WHERE train_number = ?
                      AND available_seats > 0
                    """;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSeats)) {

                    statement.setInt(1, trainNumber);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "No seats are currently available."
                        );
                    }
                }

                // Insert reservation.
                String insertReservation = """
                    INSERT INTO reservations
                    (pnr, passenger_name, train_number, travel_class,
                     travel_date, source, destination, booking_date,
                     status, username)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertReservation)) {

                    statement.setString(1, pnr);
                    statement.setString(2, passengerName);
                    statement.setInt(3, trainNumber);
                    statement.setString(4, travelClass);
                    statement.setString(5, travelDate.toString());
                    statement.setString(6, source);
                    statement.setString(7, destination);
                    statement.setString(8, LocalDateTime.now().toString());
                    statement.setString(9, "CONFIRMED");
                    statement.setString(10, username);

                    statement.executeUpdate();
                }

                connection.commit();

                return pnr;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }
}
