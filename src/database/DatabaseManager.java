package database;

import model.Passenger;
import model.Train;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DEFAULT_SQLITE_URL = "jdbc:sqlite:railway_reservation.db";
    private static final String DB_URL = System.getenv().getOrDefault("DB_URL", DEFAULT_SQLITE_URL);
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "");
    private static final String DB_PASS = System.getenv().getOrDefault("DB_PASS", "");
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            if (DB_URL.startsWith("jdbc:mariadb:")) {
                Class.forName("org.mariadb.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            } else if (DB_URL.startsWith("jdbc:mysql:")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            } else {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
            }
            createTables();
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void createTables() throws SQLException {
        String createTrainsTable = "CREATE TABLE IF NOT EXISTS trains (" +
                "train_id INT PRIMARY KEY, " +
                "train_name VARCHAR(255) NOT NULL, " +
                "source VARCHAR(255) NOT NULL, " +
                "destination VARCHAR(255) NOT NULL, " +
                "total_seats INT NOT NULL, " +
                "available_seats INT NOT NULL, " +
                "ticket_price DOUBLE NOT NULL)";

        String createPassengersTable = "CREATE TABLE IF NOT EXISTS passengers (" +
                "passenger_id INT PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "age INT NOT NULL, " +
                "email VARCHAR(255) NOT NULL, " +
                "phone VARCHAR(50) NOT NULL, " +
                "balance DOUBLE NOT NULL)";

        String createBookingsTable = (DB_URL.startsWith("jdbc:sqlite"))
                ? "CREATE TABLE IF NOT EXISTS bookings (" +
                        "booking_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "train_id INT NOT NULL, " +
                        "passenger_id INT NOT NULL, " +
                        "number_of_tickets INT NOT NULL, " +
                        "total_amount DOUBLE NOT NULL, " +
                        "booking_time TEXT NOT NULL, " +
                        "status VARCHAR(50) NOT NULL, " +
                        "FOREIGN KEY (train_id) REFERENCES trains(train_id), " +
                        "FOREIGN KEY (passenger_id) REFERENCES passengers(passenger_id))"
                : "CREATE TABLE IF NOT EXISTS bookings (" +
                        "booking_id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "train_id INT NOT NULL, " +
                        "passenger_id INT NOT NULL, " +
                        "number_of_tickets INT NOT NULL, " +
                        "total_amount DOUBLE NOT NULL, " +
                        "booking_time VARCHAR(64) NOT NULL, " +
                        "status VARCHAR(50) NOT NULL, " +
                        "FOREIGN KEY (train_id) REFERENCES trains(train_id), " +
                        "FOREIGN KEY (passenger_id) REFERENCES passengers(passenger_id))";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTrainsTable);
            stmt.execute(createPassengersTable);
            stmt.execute(createBookingsTable);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                if (DB_URL.startsWith("jdbc:mariadb:") || DB_URL.startsWith("jdbc:mysql:")) {
                    connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                } else {
                    connection = DriverManager.getConnection(DB_URL);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting connection: " + e.getMessage());
        }
        return connection;
    }

    // Insert train into database
    public void insertTrain(Train train) throws SQLException {
        String sql = (DB_URL.startsWith("jdbc:sqlite"))
                ? "INSERT OR REPLACE INTO trains (train_id, train_name, source, destination, total_seats, available_seats, ticket_price) VALUES (?, ?, ?, ?, ?, ?, ?)"
                : "REPLACE INTO trains (train_id, train_name, source, destination, total_seats, available_seats, ticket_price) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, train.getTrainId());
            pstmt.setString(2, train.getTrainName());
            pstmt.setString(3, train.getSource());
            pstmt.setString(4, train.getDestination());
            pstmt.setInt(5, train.getTotalSeats());
            pstmt.setInt(6, train.getAvailableSeats());
            pstmt.setDouble(7, train.getTicketPrice());
            pstmt.executeUpdate();
        }
    }

    // Insert passenger into database
    public void insertPassenger(Passenger passenger) throws SQLException {
        String sql = (DB_URL.startsWith("jdbc:sqlite"))
                ? "INSERT OR REPLACE INTO passengers (passenger_id, name, age, email, phone, balance) VALUES (?, ?, ?, ?, ?, ?)"
                : "REPLACE INTO passengers (passenger_id, name, age, email, phone, balance) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, passenger.getPassengerId());
            pstmt.setString(2, passenger.getName());
            pstmt.setInt(3, passenger.getAge());
            pstmt.setString(4, passenger.getEmail());
            pstmt.setString(5, passenger.getPhone());
            pstmt.setDouble(6, passenger.getBalance());
            pstmt.executeUpdate();
        }
    }

    // Fetch all trains from database
    public List<Train> fetchAllTrains() throws SQLException {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Train train = new Train(
                        rs.getInt("train_id"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("total_seats"),
                        rs.getDouble("ticket_price"));
                train.setAvailableSeats(rs.getInt("available_seats"));
                trains.add(train);
            }
        }

        return trains;
    }

    // Fetch all passengers from database
    public List<Passenger> fetchAllPassengers() throws SQLException {
        List<Passenger> passengers = new ArrayList<>();
        String sql = "SELECT * FROM passengers";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Passenger passenger = new Passenger(
                        rs.getInt("passenger_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getDouble("balance"));
                passengers.add(passenger);
            }
        }

        return passengers;
    }

    // Update train available seats
    public void updateTrainSeats(int trainId, int availableSeats) throws SQLException {
        String sql = "UPDATE trains SET available_seats = ? WHERE train_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, availableSeats);
            pstmt.setInt(2, trainId);
            pstmt.executeUpdate();
        }
    }

    // Update passenger balance
    public void updatePassengerBalance(int passengerId, double balance) throws SQLException {
        String sql = "UPDATE passengers SET balance = ? WHERE passenger_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, balance);
            pstmt.setInt(2, passengerId);
            pstmt.executeUpdate();
        }
    }

    // Insert booking into database and return generated booking ID
    public int insertBooking(model.Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (train_id, passenger_id, number_of_tickets, total_amount, booking_time, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, booking.getTrainId());
            pstmt.setInt(2, booking.getPassengerId());
            pstmt.setInt(3, booking.getNumberOfTickets());
            pstmt.setDouble(4, booking.getTotalAmount());
            pstmt.setString(5, booking.getBookingTime().toString());
            pstmt.setString(6, booking.getStatus());
            pstmt.executeUpdate();

            // Get the generated booking ID
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    booking.setBookingId(generatedId);
                    return generatedId;
                }
            }
        }
        // If no key was generated (shouldn't happen with auto-increment), return the
        // existing ID
        return booking.getBookingId();
    }

    // Fetch all bookings from database
    public List<model.Booking> fetchAllBookings() throws SQLException {
        List<model.Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_id DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.Booking booking = new model.Booking();
                booking.setBookingId(rs.getInt("booking_id"));
                booking.setTrainId(rs.getInt("train_id"));
                booking.setPassengerId(rs.getInt("passenger_id"));
                booking.setNumberOfTickets(rs.getInt("number_of_tickets"));
                booking.setTotalAmount(rs.getDouble("total_amount"));

                // Parse booking_time string back to LocalDateTime
                String timeStr = rs.getString("booking_time");
                if (timeStr != null && !timeStr.isEmpty()) {
                    try {
                        booking.setBookingTime(java.time.LocalDateTime.parse(timeStr.replace(' ', 'T')));
                    } catch (Exception e) {
                        booking.setBookingTime(java.time.LocalDateTime.now());
                    }
                } else {
                    booking.setBookingTime(java.time.LocalDateTime.now());
                }

                booking.setStatus(rs.getString("status"));
                bookings.add(booking);
            }
        }

        return bookings;
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
