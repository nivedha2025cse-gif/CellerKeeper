import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and parses the warehouse sensor dataset (CSV) into SensorReading objects.
 */
public class DataReader {

    public List<SensorReading> readData(String filePath) {
        List<SensorReading> readings = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // skip header row
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = line.split(",");
                    String timestamp = parts[0].trim();
                    String zone = parts[1].trim();
                    double temperature = Double.parseDouble(parts[2].trim());
                    double humidity = Double.parseDouble(parts[3].trim());

                    readings.add(new SensorReading(timestamp, zone, temperature, humidity));
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                    System.out.println("⚠️  Skipping malformed row: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading dataset file: " + e.getMessage());
        }

        return readings;
    }
}
