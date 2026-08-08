/**
 * Encapsulates the temperature threshold logic used to decide
 * HVAC state and whether a reading counts as a breach.
 */
public class ThresholdRule {
    private double maxTemperature;

    public ThresholdRule(double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }

    public boolean isHvacOn(double temperature) {
        return temperature > maxTemperature;
    }

    public boolean isBreach(double temperature) {
        return temperature > maxTemperature;
    }

    public double getMaxTemperature() {
        return maxTemperature;
    }

    public void setMaxTemperature(double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }
}
