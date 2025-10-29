package demo;

/**
 * Main demonstration class that showcases all features of the Railway
 * Reservation System
 */
public class MainDemo {

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║      RAILWAY RESERVATION SYSTEM - DEMONSTRATION                ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");

        // 1. Exception Handling Demonstration
        ConcurrencyDemo.demonstrateExceptionHandling();

        // 2. Collections with Generics and Lambda expressions
        CollectionsDemo.demonstrateCollections();

        // 3. Concurrency and Synchronization
        ConcurrencyDemo.demonstrateConcurrency();

        // 4. Deadlock Scenario
        ConcurrencyDemo.demonstrateDeadlockScenario();

        // 5. Deadlock Resolution
        ConcurrencyDemo.demonstrateDeadlockResolution();

        System.out.println("\n\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║           DEMONSTRATION COMPLETE                                  ║");
        System.out.println("║                                                                  ║");
        System.out.println("║  To run the GUI application, execute:                            ║");
        System.out.println("║  gui.RailwayReservationGUI                                       ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }
}
