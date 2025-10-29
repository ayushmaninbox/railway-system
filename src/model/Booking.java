package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int bookingId;
    private int trainId;
    private int passengerId;
    private int numberOfTickets;
    private double totalAmount;
    private LocalDateTime bookingTime;
    private String status; // CONFIRMED, CANCELLED, PENDING

    public Booking() {
    }

    public Booking(int bookingId, int trainId, int passengerId, int numberOfTickets,
            double totalAmount) {
        this.bookingId = bookingId;
        this.trainId = trainId;
        this.passengerId = passengerId;
        this.numberOfTickets = numberOfTickets;
        this.totalAmount = totalAmount;
        this.bookingTime = LocalDateTime.now();
        this.status = "CONFIRMED";
    }

    // Getters and Setters
    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getTrainId() {
        return trainId;
    }

    public void setTrainId(int trainId) {
        this.trainId = trainId;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public int getNumberOfTickets() {
        return numberOfTickets;
    }

    public void setNumberOfTickets(int numberOfTickets) {
        this.numberOfTickets = numberOfTickets;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format(
                "Booking [ID: %d, TrainID: %d, PassengerID: %d, Tickets: %d, Amount: $%.2f, Time: %s, Status: %s]",
                bookingId, trainId, passengerId, numberOfTickets, totalAmount,
                bookingTime.format(formatter), status);
    }
}
