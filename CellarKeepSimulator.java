import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * CellarKeep - Automated Cold-Chain & Warehouse Climate Monitoring System
 * Menu-driven console application: reads dataset, simulates a live stream,
 * applies threshold logic, prints a console dashboard, logs an audit trail,
 * and lets the user configure thresholds / review history interactively.
 */
public class CellarKeepSimulator {

    private static final String DATA_FILE = "warehouse_data.csv";
    private static final String LOG_FILE = "audit_log.txt";
    private static int delayMs = 1000; // simulated live delay between readings (adjustable via menu)

    private static Map<String, Zone> zones = new LinkedHashMap<>();
    private static DataReader reader = new DataReader();
    private static Logger logger = new Logger(LOG_FILE);
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Zone-specific default thresholds (e.g., frozen goods run much colder than dairy/vaccines)
        zones.put("ZoneA", new Zone("ZoneA", new ThresholdRule(8.0)));   // vaccines
        zones.put("ZoneB", new Zone("ZoneB", new ThresholdRule(8.0)));   // dairy
        zones.put("ZoneC", new Zone("ZoneC", new ThresholdRule(-15.0))); // frozen goods

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    runSimulation();
                    break;
                case "2":
                    viewThresholds();
                    break;
                case "3":
                    updateThreshold();
                    break;
                case "4":
                    viewAuditLog();
                    break;
                case "5":
                    setSimulationSpeed();
                    break;
                case "6":
                    running = false;
                    System.out.println("\nExiting CellarKeep. Stay cool. ❄️");
                    break;
                default:
                    System.out.println("\n⚠️  Invalid option. Please choose 1-6.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n====================================");
        System.out.println(" CELLARKEEP - MAIN MENU");
        System.out.println("====================================");
        System.out.println("1. Start Live Monitoring Simulation");
        System.out.println("2. View Zone Threshold Configuration");
        System.out.println("3. Update Zone Threshold");
        System.out.println("4. View Audit Log");
        System.out.println("5. Set Simulation Speed");
        System.out.println("6. Exit");
        System.out.print("Enter choice: ");
    }

    // ---------------- Option 1: Run the live simulation ----------------
    private static void runSimulation() {
        List<SensorReading> readings = reader.readData(DATA_FILE);

        if (readings.isEmpty()) {
            System.out.println("❌ No data found. Check that " + DATA_FILE + " exists and is formatted correctly.");
            return;
        }

        System.out.println("\n====================================");
        System.out.println(" CELLARKEEP LIVE DATASTREAM");
        System.out.println("====================================");

        String currentTime = "";
        int breachCount = 0;

        for (SensorReading reading : readings) {
            if (!reading.getTimestamp().equals(currentTime)) {
                currentTime = reading.getTimestamp();
                System.out.println("\nTime: " + currentTime);
            }

            Zone zone = zones.get(reading.getZone());
            if (zone == null) {
                System.out.println("⚠️  Unknown zone in dataset: " + reading.getZone());
                continue;
            }

            boolean breach = zone.updateState(reading.getTemperature());
            String hvacStatus = zone.isHvacOn() ? "ON" : "OFF";

            String line = String.format("%s | Temp: %.1f°C | Humidity: %.0f%% | HVAC: %s",
                    zone.getName(), reading.getTemperature(), reading.getHumidity(), hvacStatus);
            System.out.println(line);
            logger.log(currentTime + " | " + line);

            if (breach) {
                breachCount++;
                System.out.println("⚠️ ALERT: Threshold Breach!");
                System.out.println("Action: Cooling Activated");
                logger.log(currentTime + " | ⚠️ ALERT: " + zone.getName() + " breached threshold. Cooling Activated.");
            }

            sleep(delayMs);
        }

        System.out.println("\n====================================");
        System.out.println(" SIMULATION COMPLETE");
        System.out.println(" Total Breaches Detected: " + breachCount);
        System.out.println(" Audit log saved to " + LOG_FILE);
        System.out.println("====================================");
    }

    // ---------------- Option 2: View current thresholds ----------------
    private static void viewThresholds() {
        System.out.println("\n---- Current Zone Threshold Configuration ----");
        for (Zone zone : zones.values()) {
            System.out.printf("%s | Max Allowed Temp: %.1f°C%n", zone.getName(), zone.getThreshold());
        }
    }

    // ---------------- Option 3: Update a threshold ----------------
    private static void updateThreshold() {
        System.out.println("\nAvailable zones: " + String.join(", ", zones.keySet()));
        System.out.print("Enter zone name to update (e.g. ZoneA): ");
        String zoneName = scanner.nextLine().trim();

        Zone zone = zones.get(zoneName);
        if (zone == null) {
            System.out.println("⚠️  Zone not found.");
            return;
        }

        System.out.print("Enter new max allowed temperature (°C): ");
        String input = scanner.nextLine().trim();

        try {
            double newThreshold = Double.parseDouble(input);
            zone.setThreshold(newThreshold);
            System.out.println("✅ " + zoneName + " threshold updated to " + newThreshold + "°C");
        } catch (NumberFormatException e) {
            System.out.println("⚠️  Invalid number entered. Threshold not changed.");
        }
    }

    // ---------------- Option 4: View audit log ----------------
    private static void viewAuditLog() {
        System.out.println("\n---- Audit Log (" + LOG_FILE + ") ----");
        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("(No audit log yet. Run the simulation first.)");
            return;
        }

        if (lines.isEmpty()) {
            System.out.println("(Audit log is empty.)");
            return;
        }

        int start = Math.max(0, lines.size() - 20); // show last 20 entries
        if (start > 0) {
            System.out.println("... (" + start + " earlier entries not shown) ...");
        }
        for (int i = start; i < lines.size(); i++) {
            System.out.println(lines.get(i));
        }
    }

    // ---------------- Option 5: Adjust simulation speed ----------------
    private static void setSimulationSpeed() {
        System.out.print("\nEnter delay between readings in milliseconds (current: " + delayMs + "ms): ");
        String input = scanner.nextLine().trim();
        try {
            int newDelay = Integer.parseInt(input);
            if (newDelay < 0) throw new NumberFormatException();
            delayMs = newDelay;
            System.out.println("✅ Simulation speed set to " + delayMs + "ms per reading.");
        } catch (NumberFormatException e) {
            System.out.println("⚠️  Invalid number. Speed not changed.");
        }
    }

    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("❌ Simulation interrupted: " + e.getMessage());
        }
    }
}
