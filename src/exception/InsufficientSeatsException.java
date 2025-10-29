package exception;

public class InsufficientSeatsException extends Exception {
    private static final long serialVersionUID = 1L;

    private final int requestedSeats;
    private final int availableSeats;

    public InsufficientSeatsException(String message, int requestedSeats, int availableSeats) {
        super(message);
        this.requestedSeats = requestedSeats;
        this.availableSeats = availableSeats;
    }

    public int getRequestedSeats() {
        return requestedSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    @Override
    public String toString() {
        return String.format("%s Requested: %d, Available: %d",
                getMessage(), requestedSeats, availableSeats);
    }
}
