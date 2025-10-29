package demo;

import exception.InsufficientBalanceException;
import exception.InsufficientSeatsException;
import exception.InvalidBookingException;
import model.Booking;
import service.TicketBookingService;

/**
 * Demonstrates concurrency, synchronization, and deadlock scenarios
 */
public class ConcurrencyDemo {

    public static void demonstrateConcurrency() {
        System.out.println("\n========== CONCURRENCY DEMONSTRATION ==========\n");

        TicketBookingService service = new TicketBookingService();

        // Setup: Add a train and passengers
        service.addTrain(new model.Train(201, "Fast Express", "City A", "City B", 10, 50.00));
        service.addPassenger(new model.Passenger(1, "Alice", 28, "alice@example.com", "111-1111", 500.00));
        service.addPassenger(new model.Passenger(2, "Bob", 32, "bob@example.com", "222-2222", 300.00));
        service.addPassenger(new model.Passenger(3, "Charlie", 35, "charlie@example.com", "333-3333", 400.00));

        System.out.println("Initial state: Train 201 has 10 seats available\n");

        // Create multiple threads trying to book tickets simultaneously
        Thread[] threads = new Thread[5];
        int[] passengerIds = { 1, 2, 3, 1, 2 };
        int[] ticketCounts = { 2, 3, 1, 2, 4 };

        for (int i = 0; i < threads.length; i++) {
            final int passengerId = passengerIds[i];
            final int ticketCount = ticketCounts[i];
            final int threadNum = i + 1;

            threads[i] = new Thread(() -> {
                try {
                    System.out.println("Thread " + threadNum + " attempting to book " +
                            ticketCount + " ticket(s) for passenger " + passengerId);

                    Booking booking = service.bookTicket(201, passengerId, ticketCount);

                    System.out.println("Thread " + threadNum + " SUCCESS: Booking ID " +
                            booking.getBookingId() + ", Amount: $" + booking.getTotalAmount());

                } catch (InvalidBookingException | InsufficientSeatsException | InsufficientBalanceException e) {
                    System.out.println("Thread " + threadNum + " FAILED: " + e.getMessage());
                }
            });
        }

        // Start all threads simultaneously
        System.out.println("Starting all booking threads...\n");
        for (Thread thread : threads) {
            thread.start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\nFinal state:");
        System.out.println("Available seats: " + service.getTrains().get(201).getAvailableSeats());
        System.out.println("Total bookings: " + service.getBookings().size());
        System.out.println("\nAll bookings:");
        service.getBookings().forEach(System.out::println);
    }

    public static void demonstrateDeadlockScenario() {
        System.out.println("\n\n========== DEADLOCK SCENARIO DEMONSTRATION ==========\n");

        TicketBookingService service = new TicketBookingService();
        service.addTrain(new model.Train(301, "Train A", "X", "Y", 5, 100.00));
        service.addTrain(new model.Train(302, "Train B", "Y", "X", 5, 100.00));
        service.addPassenger(new model.Passenger(10, "Agent 1", 30, "a1@example.com", "111", 1000.00));
        service.addPassenger(new model.Passenger(20, "Agent 2", 30, "a2@example.com", "222", 1000.00));

        System.out.println("Scenario: Two booking agents try to lock resources in opposite order");
        System.out.println("Agent 1: Locks Train 301, then Passenger 10");
        System.out.println("Agent 2: Locks Passenger 20, then Train 302");
        System.out.println("\nStarting deadlock-prone threads...\n");

        Thread agent1 = new Thread(() -> {
            try {
                System.out.println("Agent 1: Trying to lock Train 301, then Passenger 10...");
                service.bookTicketWithDeadlockRisk(301, 10, 1, false);
                System.out.println("Agent 1: Completed successfully");
            } catch (Exception e) {
                System.out.println("Agent 1: Error - " + e.getMessage());
            }
        });

        Thread agent2 = new Thread(() -> {
            try {
                System.out.println("Agent 2: Trying to lock Passenger 20, then Train 302...");
                service.bookTicketWithDeadlockRisk(302, 20, 1, true);
                System.out.println("Agent 2: Completed successfully");
            } catch (Exception e) {
                System.out.println("Agent 2: Error - " + e.getMessage());
            }
        });

        agent1.start();
        agent2.start();

        try {
            // Wait for both threads with a timeout
            agent1.join(3000);
            agent2.join(3000);

            if (agent1.isAlive() || agent2.isAlive()) {
                System.out.println("\n⚠ DEADLOCK DETECTED: One or more threads are still waiting (likely deadlocked)");
                System.out.println("This demonstrates the deadlock scenario.");
            } else {
                System.out.println("\nThreads completed (may have avoided deadlock due to timing)");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void demonstrateDeadlockResolution() {
        System.out.println("\n\n========== DEADLOCK RESOLUTION DEMONSTRATION ==========\n");

        TicketBookingService service = new TicketBookingService();
        service.addTrain(new model.Train(401, "Express", "Start", "End", 10, 50.00));
        service.addPassenger(new model.Passenger(1, "Passenger 1", 25, "p1@example.com", "111", 500.00));
        service.addPassenger(new model.Passenger(2, "Passenger 2", 30, "p2@example.com", "222", 500.00));

        System.out.println("Using tryLock with timeout to prevent deadlocks...\n");

        Thread thread1 = new Thread(() -> {
            System.out.println("Thread 1: Attempting booking with deadlock resolution...");
            boolean success = service.bookTicketWithDeadlockResolution(401, 1, 2, 2000);
            System.out.println("Thread 1: " + (success ? "Booking successful" : "Booking failed or timed out"));
        });

        Thread thread2 = new Thread(() -> {
            System.out.println("Thread 2: Attempting booking with deadlock resolution...");
            boolean success = service.bookTicketWithDeadlockResolution(401, 2, 2, 2000);
            System.out.println("Thread 2: " + (success ? "Booking successful" : "Booking failed or timed out"));
        });

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nFinal bookings count: " + service.getBookings().size());
        System.out.println("Remaining seats: " + service.getTrains().get(401).getAvailableSeats());
    }

    public static void demonstrateExceptionHandling() {
        System.out.println("\n\n========== EXCEPTION HANDLING DEMONSTRATION ==========\n");

        TicketBookingService service = new TicketBookingService();
        service.addTrain(new model.Train(501, "Test Train", "A", "B", 5, 100.00));
        service.addPassenger(new model.Passenger(1, "Test User", 25, "test@example.com", "111", 200.00));

        // Test 1: Zero tickets
        System.out.println("Test 1: Booking zero tickets (should throw InvalidBookingException)");
        try {
            service.bookTicket(501, 1, 0);
            System.out.println("ERROR: Exception should have been thrown!");
        } catch (InvalidBookingException e) {
            System.out.println("✓ Caught InvalidBookingException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected exception: " + e.getMessage());
        }

        // Test 2: Insufficient seats
        System.out.println("\nTest 2: Booking more tickets than available (should throw InsufficientSeatsException)");
        try {
            service.bookTicket(501, 1, 10);
            System.out.println("ERROR: Exception should have been thrown!");
        } catch (InsufficientSeatsException e) {
            System.out.println("✓ Caught InsufficientSeatsException: " + e.toString());
        } catch (Exception e) {
            System.out.println("Unexpected exception: " + e.getMessage());
        }

        // Test 3: Insufficient balance
        System.out.println("\nTest 3: Booking with insufficient balance (should throw InsufficientBalanceException)");
        try {
            service.bookTicket(501, 1, 3); // 3 * 100 = 300, but balance is only 200
            System.out.println("ERROR: Exception should have been thrown!");
        } catch (InsufficientBalanceException e) {
            System.out.println("✓ Caught InsufficientBalanceException: " + e.toString());
        } catch (Exception e) {
            System.out.println("Unexpected exception: " + e.getMessage());
        }

        // Test 4: Valid booking with finally block demonstration
        System.out.println("\nTest 4: Valid booking (demonstrating try-catch-finally)");
        try {
            Booking booking = service.bookTicket(501, 1, 1);
            System.out.println("✓ Booking successful: " + booking);
        } catch (InvalidBookingException | InsufficientSeatsException | InsufficientBalanceException e) {
            System.out.println("✗ Booking failed: " + e.getMessage());
        } finally {
            System.out.println("Finally block executed: Cleanup operations can be performed here");
        }
    }
}
