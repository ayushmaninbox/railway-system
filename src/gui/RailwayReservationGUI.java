package gui;

import database.DatabaseManager;
import exception.InsufficientBalanceException;
import exception.InsufficientSeatsException;
import exception.InvalidBookingException;
import model.Booking;
import model.Passenger;
import model.Train;
import service.TicketBookingService;
import util.FileManager;
import util.CurrencyUtil;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class RailwayReservationGUI extends Application {

    private TicketBookingService bookingService;
    private DatabaseManager dbManager;
    private ObservableList<Train> availableTrains;
    private ObservableList<Booking> bookingHistory;

    private TableView<Train> trainTable;
    private TableView<Booking> bookingTable;
    private TextField passengerNameField, passengerAgeField, passengerEmailField;
    private TextField passengerPhoneField, passengerBalanceField, passengerIdField;
    private TextField ticketCountField, trainIdField;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        try {
            bookingService = new TicketBookingService();
            dbManager = DatabaseManager.getInstance();
            loadDataFromDatabase();

            primaryStage.setTitle("Railway Reservation System");

            // Create main layout
            BorderPane root = new BorderPane();

            // Top: Header
            VBox header = createHeader();
            header.getStyleClass().add("app-header");
            root.setTop(header);

            // Center: Main content with tabs
            TabPane tabPane = createTabPane();
            tabPane.getStyleClass().add("content");
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            root.setCenter(tabPane);

            // Bottom: Status bar
            statusLabel = new Label("Ready");
            statusLabel.getStyleClass().add("status-bar");
            root.setBottom(statusLabel);

            Scene scene = new Scene(root, 1000, 700);
            try {
                String css = getClass().getResource("styles.css") != null
                        ? getClass().getResource("styles.css").toExternalForm()
                        : new java.io.File("src/gui/styles.css").toURI().toString();
                scene.getStylesheets().add(css);
            } catch (Exception ignore) {
            }
            primaryStage.setScene(scene);
            primaryStage.show();

            updateTrainTable();

        } catch (Exception e) {
            showAlert("Error", "Failed to initialize application: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private VBox createHeader() {
        Label title = new Label("Railway Reservation System");
        title.getStyleClass().add("app-title");
        VBox header = new VBox(10, title);
        header.setAlignment(Pos.CENTER);
        return header;
    }

    private TabPane createTabPane() {
        TabPane tabPane = new TabPane();

        Tab viewTrainsTab = new Tab("View Trains", createViewTrainsPane());
        Tab bookingTab = new Tab("Book Tickets", createBookingPane());
        Tab bookingsTab = new Tab("Booking History", createBookingHistoryPane());
        Tab manageTrainsTab = new Tab("Manage Trains", createManageTrainsPane());

        tabPane.getTabs().addAll(viewTrainsTab, bookingTab, bookingsTab, manageTrainsTab);
        return tabPane;
    }

    private VBox createManageTrainsPane() {
        GridPane form = new GridPane();
        form.getStyleClass().add("form-grid");
        form.setPadding(new Insets(15));

        TextField trainId = new TextField();
        TextField trainName = new TextField();
        TextField source = new TextField();
        TextField destination = new TextField();
        TextField totalSeats = new TextField();
        TextField ticketPrice = new TextField();

        form.add(new Label("Train ID:"), 0, 0);
        form.add(trainId, 1, 0);
        form.add(new Label("Train Name:"), 0, 1);
        form.add(trainName, 1, 1);
        form.add(new Label("Source:"), 0, 2);
        form.add(source, 1, 2);
        form.add(new Label("Destination:"), 0, 3);
        form.add(destination, 1, 3);
        form.add(new Label("Total Seats:"), 0, 4);
        form.add(totalSeats, 1, 4);
        form.add(new Label("Ticket Price (INR):"), 0, 5);
        form.add(ticketPrice, 1, 5);

        Button addTrainBtn = new Button("Add/Update Train");
        addTrainBtn.getStyleClass().add("button-primary");
        addTrainBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(trainId.getText());
                String name = trainName.getText();
                String src = source.getText();
                String dest = destination.getText();
                int seats = Integer.parseInt(totalSeats.getText());
                double price = Double.parseDouble(ticketPrice.getText());

                Train train = new Train(id, name, src, dest, seats, price);
                bookingService.addTrain(train);
                dbManager.insertTrain(train);

                updateTrainTable();
                showAlert("Success", "Train added/updated successfully", Alert.AlertType.INFORMATION);

                trainId.clear();
                trainName.clear();
                source.clear();
                destination.clear();
                totalSeats.clear();
                ticketPrice.clear();
            } catch (NumberFormatException ex) {
                showAlert("Validation Error", "Please enter valid numeric values", Alert.AlertType.ERROR);
            } catch (Exception ex) {
                showAlert("Error", "Failed to save train: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        VBox pane = new VBox(10, form, addTrainBtn);
        pane.getStyleClass().add("card");
        pane.setPadding(new Insets(15));
        return pane;
    }

    private VBox createViewTrainsPane() {
        trainTable = new TableView<>();

        TableColumn<Train, Integer> idCol = new TableColumn<>("Train ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("trainId"));

        TableColumn<Train, String> nameCol = new TableColumn<>("Train Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("trainName"));

        TableColumn<Train, String> sourceCol = new TableColumn<>("Source");
        sourceCol.setCellValueFactory(new PropertyValueFactory<>("source"));

        TableColumn<Train, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(new PropertyValueFactory<>("destination"));

        TableColumn<Train, Integer> seatsCol = new TableColumn<>("Available Seats");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));

        TableColumn<Train, Double> priceCol = new TableColumn<>("Ticket Price (INR)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("ticketPrice"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(CurrencyUtil.formatINR(value));
                }
            }
        });

        trainTable.getColumns().addAll(idCol, nameCol, sourceCol, destCol, seatsCol, priceCol);
        trainTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshBtn = new Button("Refresh Trains");
        refreshBtn.getStyleClass().add("button-ghost");
        refreshBtn.setOnAction(e -> updateTrainTable());

        VBox pane = new VBox(10, trainTable, refreshBtn);
        pane.getStyleClass().add("card");
        pane.setPadding(new Insets(15));
        return pane;
    }

    private VBox createBookingPane() {
        GridPane form = new GridPane();
        form.getStyleClass().add("form-grid");
        form.setPadding(new Insets(15));

        // Passenger Details
        Label passengerLabel = new Label("Passenger Details:");
        passengerLabel.setStyle("-fx-font-weight: bold;");

        passengerIdField = new TextField();
        passengerIdField.setPromptText("e.g. 1001");
        passengerNameField = new TextField();
        passengerNameField.setPromptText("Full name");
        passengerAgeField = new TextField();
        passengerAgeField.setPromptText("Age");
        passengerEmailField = new TextField();
        passengerEmailField.setPromptText("name@example.com");
        passengerPhoneField = new TextField();
        passengerPhoneField.setPromptText("Phone number");
        passengerBalanceField = new TextField();
        passengerBalanceField.setPromptText("Balance (INR)");

        form.add(passengerLabel, 0, 0, 2, 1);
        form.add(new Label("Passenger ID:"), 0, 1);
        form.add(passengerIdField, 1, 1);
        form.add(new Label("Name:"), 0, 2);
        form.add(passengerNameField, 1, 2);
        form.add(new Label("Age:"), 0, 3);
        form.add(passengerAgeField, 1, 3);
        form.add(new Label("Email:"), 0, 4);
        form.add(passengerEmailField, 1, 4);
        form.add(new Label("Phone:"), 0, 5);
        form.add(passengerPhoneField, 1, 5);
        form.add(new Label("Balance:"), 0, 6);
        form.add(passengerBalanceField, 1, 6);

        // Booking Details
        Label bookingLabel = new Label("Booking Details:");
        bookingLabel.setStyle("-fx-font-weight: bold;");

        trainIdField = new TextField();
        trainIdField.setPromptText("Train ID");
        ticketCountField = new TextField();
        ticketCountField.setPromptText("Tickets");

        form.add(bookingLabel, 0, 7, 2, 1);
        form.add(new Label("Train ID:"), 0, 8);
        form.add(trainIdField, 1, 8);
        form.add(new Label("Number of Tickets:"), 0, 9);
        form.add(ticketCountField, 1, 9);

        // Buttons
        Button addPassengerBtn = new Button("Add/Update Passenger");
        addPassengerBtn.getStyleClass().add("button-ghost");
        addPassengerBtn.setOnAction(e -> addPassenger());

        Button bookTicketBtn = new Button("Book Ticket");
        bookTicketBtn.getStyleClass().add("button-primary");
        bookTicketBtn.setOnAction(e -> bookTicket());

        HBox buttonBox = new HBox(10, addPassengerBtn, bookTicketBtn);
        buttonBox.setPadding(new Insets(15));

        VBox pane = new VBox(10, form, buttonBox);
        pane.getStyleClass().add("card");
        return pane;
    }

    private VBox createBookingHistoryPane() {
        bookingTable = new TableView<>();

        TableColumn<Booking, Integer> bookingIdCol = new TableColumn<>("Booking ID");
        bookingIdCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<Booking, Integer> trainIdCol = new TableColumn<>("Train ID");
        trainIdCol.setCellValueFactory(new PropertyValueFactory<>("trainId"));

        TableColumn<Booking, Integer> passengerIdCol = new TableColumn<>("Passenger ID");
        passengerIdCol.setCellValueFactory(new PropertyValueFactory<>("passengerId"));

        TableColumn<Booking, Integer> ticketsCol = new TableColumn<>("Tickets");
        ticketsCol.setCellValueFactory(new PropertyValueFactory<>("numberOfTickets"));

        TableColumn<Booking, Double> amountCol = new TableColumn<>("Amount (INR)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(CurrencyUtil.formatINR(value));
                }
            }
        });

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        bookingTable.getColumns().addAll(bookingIdCol, trainIdCol, passengerIdCol, ticketsCol, amountCol, statusCol);
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshBtn = new Button("Refresh History");
        refreshBtn.getStyleClass().add("button-ghost");
        refreshBtn.setOnAction(e -> updateBookingHistory());

        VBox pane = new VBox(10, bookingTable, refreshBtn);
        pane.getStyleClass().add("card");
        pane.setPadding(new Insets(15));
        return pane;
    }

    private void loadDataFromDatabase() {
        try {
            // Load trains from database
            List<Train> trains = dbManager.fetchAllTrains();
            for (Train train : trains) {
                bookingService.addTrain(train);
            }

            // Load passengers from database
            List<Passenger> passengers = dbManager.fetchAllPassengers();
            for (Passenger passenger : passengers) {
                bookingService.addPassenger(passenger);
            }

            // Load bookings from database
            List<Booking> bookings = dbManager.fetchAllBookings();
            bookingService.getBookings().clear();
            bookingService.getBookings().addAll(bookings);

            // Bookings are now loaded from database with correct IDs
            // Database auto-increment will handle ID generation for new bookings

            // Removed hardcoded sample data to allow user-driven inputs only
        } catch (SQLException e) {
            System.err.println("Error loading data from database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateTrainTable() {
        // Reload trains from database to ensure synchronization
        try {
            List<Train> trainsFromDb = dbManager.fetchAllTrains();
            // Clear and reload service data
            bookingService.getTrains().clear();
            for (Train train : trainsFromDb) {
                bookingService.addTrain(train);
            }
            availableTrains = FXCollections.observableArrayList(bookingService.getTrains().values());
            trainTable.setItems(availableTrains);
            statusLabel.setText("Trains loaded successfully from database");
        } catch (SQLException e) {
            // Fallback to in-memory data if DB fetch fails
            availableTrains = FXCollections.observableArrayList(bookingService.getTrains().values());
            trainTable.setItems(availableTrains);
            statusLabel.setText("Warning: Could not reload from database, showing cached data");
            System.err.println("Error reloading trains from database: " + e.getMessage());
        }
    }

    private void updateBookingHistory() {
        // Reload bookings from database to ensure synchronization
        try {
            List<Booking> bookingsFromDb = dbManager.fetchAllBookings();
            // Clear and reload service bookings list
            bookingService.getBookings().clear();
            bookingService.getBookings().addAll(bookingsFromDb);
            bookingHistory = FXCollections.observableArrayList(bookingsFromDb);
            bookingTable.setItems(bookingHistory);
            statusLabel.setText("Booking history updated from database");
        } catch (SQLException e) {
            // Fallback to in-memory data if DB fetch fails
            bookingHistory = FXCollections.observableArrayList(bookingService.getBookings());
            bookingTable.setItems(bookingHistory);
            statusLabel.setText("Warning: Could not reload from database, showing cached data");
            System.err.println("Error reloading bookings from database: " + e.getMessage());
        }
    }

    private void addPassenger() {
        try {
            int id = Integer.parseInt(passengerIdField.getText());
            String name = passengerNameField.getText();
            int age = Integer.parseInt(passengerAgeField.getText());
            String email = passengerEmailField.getText();
            String phone = passengerPhoneField.getText();
            double balance = Double.parseDouble(passengerBalanceField.getText());

            Passenger passenger = new Passenger(id, name, age, email, phone, balance);
            bookingService.addPassenger(passenger);
            dbManager.insertPassenger(passenger);

            statusLabel.setText("Passenger added/updated successfully");
            showAlert("Success", "Passenger added/updated successfully", Alert.AlertType.INFORMATION);

        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numeric values", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to save passenger: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void bookTicket() {
        try {
            int trainId = Integer.parseInt(trainIdField.getText());
            int passengerId = Integer.parseInt(passengerIdField.getText());
            int numberOfTickets = Integer.parseInt(ticketCountField.getText());

            // Form validation using try-catch
            if (numberOfTickets <= 0) {
                throw new InvalidBookingException("Number of tickets must be greater than zero");
            }

            Booking booking = bookingService.bookTicket(trainId, passengerId, numberOfTickets);

            // Save to database (database will generate the booking ID)
            int dbBookingId = dbManager.insertBooking(booking);
            // Update the booking object with database-generated ID
            booking.setBookingId(dbBookingId);
            dbManager.updateTrainSeats(trainId, bookingService.getTrains().get(trainId).getAvailableSeats());
            dbManager.updatePassengerBalance(passengerId, bookingService.getPassengers().get(passengerId).getBalance());

            // Save to file using serialization
            FileManager.saveBooking(booking);
            FileManager.saveBookingConfirmation(booking,
                    String.format("Train: %s, Passenger: %s", trainId, passengerId));

            statusLabel.setText("Ticket booked successfully! Booking ID: " + booking.getBookingId());
            showAlert("Success",
                    String.format("Ticket booked successfully!\nBooking ID: %d\nAmount: %s",
                            booking.getBookingId(), CurrencyUtil.formatINR(booking.getTotalAmount())),
                    Alert.AlertType.INFORMATION);

            updateTrainTable();
            updateBookingHistory();

            // Clear form
            ticketCountField.clear();

        } catch (InvalidBookingException e) {
            statusLabel.setText("Booking failed: " + e.getMessage());
            showAlert("Invalid Booking", e.getMessage(), Alert.AlertType.ERROR);
        } catch (InsufficientSeatsException e) {
            statusLabel.setText("Booking failed: " + e.toString());
            showAlert("Insufficient Seats", e.toString(), Alert.AlertType.ERROR);
        } catch (InsufficientBalanceException e) {
            statusLabel.setText("Booking failed: " + e.toString());
            showAlert("Insufficient Balance", e.toString(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numeric values", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to save booking: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Error", "An unexpected error occurred: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        try {
            if (dbManager != null) {
                dbManager.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
