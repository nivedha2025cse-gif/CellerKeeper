/**
 * Represents a single sensor reading parsed from the CSV dataset.
 */
public class SensorReading {
    private String timestamp;
    private String zone;
    private double temperature;
    private double humidity;

    public SensorReading(String timestamp, String zone, double temperature, double humidity) {
        this.timestamp = timestamp;
        this.zone = zone;
        this.temperature = temperature;
        this.humidity = humidity;
    }

    public String getTimestamp() { return timestamp; }
    public String getZone() { return zone; }
    public double getTemperature() { return temperature; }
    public double getHumidity() { return humidity; }
}
