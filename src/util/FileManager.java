package util;

import model.Booking;
import util.CurrencyUtil;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String BOOKINGS_FILE = "bookings.ser";
    private static final String PASSENGERS_FILE = "passengers.dat";
    private static final String BOOKINGS_HISTORY_FILE = "booking_history.txt";

    // Serialization: Save booking objects
    public static void saveBooking(Booking booking) throws IOException {
        List<Booking> bookings = loadAllBookings();
        bookings.add(booking);

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(BOOKINGS_FILE))) {
            oos.writeObject(bookings);
        }
    }

    // Deserialization: Load booking objects
    @SuppressWarnings("unchecked")
    public static List<Booking> loadAllBookings() {
        List<Booking> bookings = new ArrayList<>();

        File file = new File(BOOKINGS_FILE);
        if (file.exists() && file.length() > 0) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(BOOKINGS_FILE))) {
                Object obj = ois.readObject();
                if (obj instanceof List) {
                    bookings = (List<Booking>) obj;
                }
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading bookings: " + e.getMessage());
            }
        }

        return bookings;
    }

    // Save booking confirmation to text file
    public static void saveBookingConfirmation(Booking booking, String details) throws IOException {
        try (FileWriter fw = new FileWriter(BOOKINGS_HISTORY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw);
                PrintWriter pw = new PrintWriter(bw)) {

            pw.println("==========================================");
            pw.println("Booking ID: " + booking.getBookingId());
            pw.println("Train ID: " + booking.getTrainId());
            pw.println("Passenger ID: " + booking.getPassengerId());
            pw.println("Number of Tickets: " + booking.getNumberOfTickets());
            pw.println("Total Amount: " + CurrencyUtil.formatINR(booking.getTotalAmount()));
            pw.println("Booking Time: " + booking.getBookingTime());
            pw.println("Status: " + booking.getStatus());
            pw.println("Details: " + details);
            pw.println("==========================================");
            pw.println();
        }
    }

    // Save passenger details to file
    public static void savePassengerDetails(String details) throws IOException {
        try (FileWriter fw = new FileWriter(PASSENGERS_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw);
                PrintWriter pw = new PrintWriter(bw)) {
            pw.println(details);
        }
    }

    // Read booking history from text file
    public static List<String> readBookingHistory() throws IOException {
        List<String> history = new ArrayList<>();

        File file = new File(BOOKINGS_HISTORY_FILE);
        if (file.exists()) {
            try (FileReader fr = new FileReader(BOOKINGS_HISTORY_FILE);
                    BufferedReader br = new BufferedReader(fr)) {

                String line;
                while ((line = br.readLine()) != null) {
                    history.add(line);
                }
            }
        }

        return history;
    }
}
