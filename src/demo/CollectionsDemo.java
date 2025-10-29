package demo;

import model.Train;
import model.Passenger;
import model.Booking;
import service.TicketBookingService;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Demonstrates usage of Collections with Generics and Lambda expressions
 */
public class CollectionsDemo {

    public static void demonstrateCollections() {
        System.out.println("\n========== COLLECTIONS DEMONSTRATION ==========\n");

        TicketBookingService service = new TicketBookingService();

        // Add sample data
        service.addTrain(new Train(101, "Express 101", "New York", "Boston", 50, 75.00));
        service.addTrain(new Train(102, "Express 102", "Boston", "New York", 50, 75.00));
        service.addTrain(new Train(103, "Local 103", "New York", "Philadelphia", 100, 45.00));
        service.addTrain(new Train(104, "Fast 104", "Boston", "Philadelphia", 30, 90.00));

        service.addPassenger(new Passenger(1, "John Doe", 30, "john@example.com", "123-456-7890", 500.00));
        service.addPassenger(new Passenger(2, "Jane Smith", 25, "jane@example.com", "987-654-3210", 300.00));

        // Make some bookings
        try {
            service.bookTicket(101, 1, 2);
            service.bookTicket(101, 2, 1);
            service.bookTicket(102, 1, 1);
            service.bookTicket(103, 2, 3);
        } catch (Exception e) {
            System.out.println("Error making bookings: " + e.getMessage());
        }

        System.out.println("1. Using Generics: List<Train> with filtering using Lambda expressions\n");
        List<Train> nyToBostonTrains = service.getAvailableTrains("New York", "Boston");
        System.out.println("Trains from New York to Boston:");
        nyToBostonTrains.forEach(train -> System.out.println("  - " + train.getTrainName() +
                " (Available seats: " + train.getAvailableSeats() + ")"));

        System.out.println("\n2. Using Generics: List<Booking> with Lambda expressions\n");
        List<Booking> passengerBookings = service.getBookingsByPassenger(1);
        System.out.println("Bookings for Passenger ID 1:");
        passengerBookings.stream()
                .map(booking -> "Booking ID: " + booking.getBookingId() +
                        ", Train: " + booking.getTrainId() +
                        ", Tickets: " + booking.getNumberOfTickets() +
                        ", Amount: $" + booking.getTotalAmount())
                .forEach(System.out::println);

        System.out.println("\n3. Using Generics: Map<Integer, Long> with groupingBy\n");
        Map<Integer, Long> bookingCountByTrain = service.getBookingCountByTrain();
        System.out.println("Booking count per train:");
        bookingCountByTrain
                .forEach((trainId, count) -> System.out.println("  Train " + trainId + ": " + count + " booking(s)"));

        System.out.println("\n4. Using Generics: Set<Integer> with distinct passenger IDs\n");
        Set<Integer> passengerIdsWithBookings = service.getPassengerIdsWithBookings();
        System.out.println("Passenger IDs who have made bookings:");
        passengerIdsWithBookings.forEach(id -> System.out.println("  Passenger ID: " + id));

        System.out.println("\n5. Using Lambda expressions with Stream API for filtering and mapping\n");
        System.out.println("Trains with available seats > 40:");
        service.getTrains().values().stream()
                .filter(train -> train.getAvailableSeats() > 40)
                .map(train -> train.getTrainName() + " - " + train.getAvailableSeats() + " seats")
                .forEach(System.out::println);
    }
}
