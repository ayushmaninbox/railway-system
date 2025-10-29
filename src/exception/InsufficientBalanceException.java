package exception;

public class InsufficientBalanceException extends Exception {
    private static final long serialVersionUID = 1L;

    private final double requiredAmount;
    private final double availableBalance;

    public InsufficientBalanceException(String message, double requiredAmount, double availableBalance) {
        super(message);
        this.requiredAmount = requiredAmount;
        this.availableBalance = availableBalance;
    }

    public double getRequiredAmount() {
        return requiredAmount;
    }

    public double getAvailableBalance() {
        return availableBalance;
    }

    @Override
    public String toString() {
        return String.format("%s Required: $%.2f, Available: $%.2f",
                getMessage(), requiredAmount, availableBalance);
    }
}
