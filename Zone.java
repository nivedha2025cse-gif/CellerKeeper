/**
 * Represents a single warehouse zone and its current climate state.
 */
public class Zone {
    private String name;
    private ThresholdRule rule;
    private boolean hvacOn;

    public Zone(String name, ThresholdRule rule) {
        this.name = name;
        this.rule = rule;
        this.hvacOn = false;
    }

    public String getName() { return name; }

    public boolean updateState(double temperature) {
        boolean breach = rule.isBreach(temperature);
        this.hvacOn = rule.isHvacOn(temperature);
        return breach;
    }

    public boolean isHvacOn() { return hvacOn; }

    public double getThreshold() { return rule.getMaxTemperature(); }

    public void setThreshold(double newThreshold) { rule.setMaxTemperature(newThreshold); }
}
