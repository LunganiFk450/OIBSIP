
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public static class Reservation {

        public String pnr;
        public String passengerName;
        public int trainNumber;
        public String trainName;
        public String source;
        public String destination;
        public String travelDate;
        public String travelClass;
        public String status;

        public Reservation(
                String pnr,
                String passengerName,
                int trainNumber,
                String trainName,
                String source,
                String destination,
                String travelDate,
                String travelClass,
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
            this.status = status;
        }
    }

    public List<Reservation> getReservations(String username)throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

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
                r.status
            FROM reservations r
            LEFT JOIN trains t
                ON r.train_number = t.train_number
            WHERE r.username = ?
            ORDER BY r.booking_date DESC, r.id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    reservations.add(new Reservation(
                        result.getString("pnr"),
                        result.getString("passenger_name"),
                        result.getInt("train_number"),
                        result.getString("train_name"),
                        result.getString("source"),
                        result.getString("destination"),
                        result.getString("travel_date"),
                        result.getString("travel_class"),
                        result.getString("status")
                    ));
                }
            }
        }

        return reservations;
    }
}
