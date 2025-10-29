package service;

import exception.InsufficientBalanceException;
import exception.InsufficientSeatsException;
import exception.InvalidBookingException;
import model.Booking;
import model.Passenger;
import model.Train;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class TicketBookingService {
    // Using ConcurrentHashMap for thread-safe operations
    private final Map<Integer, Train> trains;
    private final Map<Integer, Passenger> passengers;
    private final List<Booking> bookings;
    private final Lock bookingLock; // For synchronizing booking operations

    // For deadlock demonstration
    private final Map<Integer, Lock> trainLocks;
    private final Map<Integer, Lock> paymentLocks;

    private int nextBookingId = 1;

    public TicketBookingService() {
        this.trains = new ConcurrentHashMap<>();
        this.passengers = new ConcurrentHashMap<>();
        this.bookings = Collections.synchronizedList(new ArrayList<>());
        this.bookingLock = new ReentrantLock();
        this.trainLocks = new ConcurrentHashMap<>();
        this.paymentLocks = new ConcurrentHashMap<>();
    }

    public void addTrain(Train train) {
        trains.put(train.getTrainId(), train);
        trainLocks.put(train.getTrainId(), new ReentrantLock());
    }

    public void addPassenger(Passenger passenger) {
        passengers.put(passenger.getPassengerId(), passenger);
        paymentLocks.put(passenger.getPassengerId(), new ReentrantLock());
    }

    // Thread-safe booking with proper synchronization
    public Booking bookTicket(int trainId, int passengerId, int numberOfTickets)
            throws InvalidBookingException, InsufficientSeatsException, InsufficientBalanceException {

        // Exception handling: Validate number of tickets
        if (numberOfTickets <= 0) {
            throw new InvalidBookingException(
                    "Cannot book zero or negative tickets. Number of tickets must be at least 1.");
        }

        bookingLock.lock();
        try {
            Train train = trains.get(trainId);
            Passenger passenger = passengers.get(passengerId);

            if (train == null) {
                throw new InvalidBookingException("Train with ID " + trainId + " not found.");
            }

            if (passenger == null) {
                throw new InvalidBookingException("Passenger with ID " + passengerId + " not found.");
            }

            // Check available seats
            if (train.getAvailableSeats() < numberOfTickets) {
                throw new InsufficientSeatsException(
                        "Not enough seats available for train " + trainId,
                        numberOfTickets,
                        train.getAvailableSeats());
            }

            double totalAmount = train.getTicketPrice() * numberOfTickets;

            // Check passenger balance
            if (passenger.getBalance() < totalAmount) {
                throw new InsufficientBalanceException(
                        "Insufficient balance for passenger " + passengerId,
                        totalAmount,
                        passenger.getBalance());
            }

            // Perform booking operations atomically
            train.setAvailableSeats(train.getAvailableSeats() - numberOfTickets);
            passenger.setBalance(passenger.getBalance() - totalAmount);

            Booking booking = new Booking(nextBookingId++, trainId, passengerId,
                    numberOfTickets, totalAmount);
            bookings.add(booking);

            return booking;

        } finally {
            bookingLock.unlock();
        }
    }

    // Deadlock scenario: Two booking agents lock resources in opposite order
    public void bookTicketWithDeadlockRisk(int trainId, int passengerId, int numberOfTickets,
            boolean reverseOrder) throws Exception {

        Lock trainLock = trainLocks.computeIfAbsent(trainId, _ -> new ReentrantLock());
        Lock paymentLock = paymentLocks.computeIfAbsent(passengerId, _ -> new ReentrantLock());

        // Different agents acquire locks in different order (causes deadlock)
        if (reverseOrder) {
            // Agent 2: First payment, then train
            paymentLock.lock();
            try {
                Thread.sleep(100); // Simulate processing time
                trainLock.lock();
                try {
                    // Simulate booking
                    Thread.sleep(50);
                } finally {
                    trainLock.unlock();
                }
            } finally {
                paymentLock.unlock();
            }
        } else {
            // Agent 1: First train, then payment
            trainLock.lock();
            try {
                Thread.sleep(100); // Simulate processing time
                paymentLock.lock();
                try {
                    // Simulate booking
                    Thread.sleep(50);
                } finally {
                    paymentLock.unlock();
                }
            } finally {
                trainLock.unlock();
            }
        }
    }

    // Deadlock resolution: Use tryLock with timeout
    public boolean bookTicketWithDeadlockResolution(int trainId, int passengerId,
            int numberOfTickets, long timeoutMillis) {
        Lock trainLock = trainLocks.computeIfAbsent(trainId, _ -> new ReentrantLock());
        Lock paymentLock = paymentLocks.computeIfAbsent(passengerId, _ -> new ReentrantLock());

        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            boolean trainLockAcquired = trainLock.tryLock();
            if (trainLockAcquired) {
                try {
                    boolean paymentLockAcquired = paymentLock.tryLock();
                    if (paymentLockAcquired) {
                        try {
                            // Both locks acquired - perform booking
                            Train train = trains.get(trainId);
                            Passenger passenger = passengers.get(passengerId);

                            if (train != null && passenger != null &&
                                    train.getAvailableSeats() >= numberOfTickets &&
                                    passenger.getBalance() >= train.getTicketPrice() * numberOfTickets) {

                                train.setAvailableSeats(train.getAvailableSeats() - numberOfTickets);
                                passenger.setBalance(passenger.getBalance() - train.getTicketPrice() * numberOfTickets);

                                Booking booking = new Booking(nextBookingId++, trainId, passengerId,
                                        numberOfTickets,
                                        train.getTicketPrice() * numberOfTickets);
                                bookings.add(booking);
                                return true;
                            }
                        } finally {
                            paymentLock.unlock();
                        }
                    }
                } finally {
                    trainLock.unlock();
                }
            }

            // Try reverse order if first order failed
            boolean paymentLockAcquired = paymentLock.tryLock();
            if (paymentLockAcquired) {
                try {
                    boolean trainLockAcquired2 = trainLock.tryLock();
                    if (trainLockAcquired2) {
                        try {
                            // Both locks acquired - perform booking
                            Train train = trains.get(trainId);
                            Passenger passenger = passengers.get(passengerId);

                            if (train != null && passenger != null &&
                                    train.getAvailableSeats() >= numberOfTickets &&
                                    passenger.getBalance() >= train.getTicketPrice() * numberOfTickets) {

                                train.setAvailableSeats(train.getAvailableSeats() - numberOfTickets);
                                passenger.setBalance(passenger.getBalance() - train.getTicketPrice() * numberOfTickets);

                                Booking booking = new Booking(nextBookingId++, trainId, passengerId,
                                        numberOfTickets,
                                        train.getTicketPrice() * numberOfTickets);
                                bookings.add(booking);
                                return true;
                            }
                        } finally {
                            trainLock.unlock();
                        }
                    }
                } finally {
                    paymentLock.unlock();
                }
            }

            try {
                Thread.sleep(10); // Brief pause before retry
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        return false; // Timeout reached
    }

    // Using Collections with Generics and Lambda expressions
    public List<Train> getAvailableTrains(String source, String destination) {
        return trains.values().stream()
                .filter(train -> train.getSource().equalsIgnoreCase(source) &&
                        train.getDestination().equalsIgnoreCase(destination) &&
                        train.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByPassenger(int passengerId) {
        return bookings.stream()
                .filter(booking -> booking.getPassengerId() == passengerId)
                .collect(Collectors.toList());
    }

    public Map<Integer, Long> getBookingCountByTrain() {
        return bookings.stream()
                .collect(Collectors.groupingBy(Booking::getTrainId, Collectors.counting()));
    }

    public Set<Integer> getPassengerIdsWithBookings() {
        return bookings.stream()
                .map(Booking::getPassengerId)
                .collect(Collectors.toSet());
    }

    // Getters
    public Map<Integer, Train> getTrains() {
        return trains;
    }

    public Map<Integer, Passenger> getPassengers() {
        return passengers;
    }

    public List<Booking> getBookings() {
        return bookings;
    }
}
