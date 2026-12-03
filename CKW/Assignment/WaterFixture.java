package CKW.Assignment;

public abstract class WaterFixture {
    // Variable in WaterFixture
    private String name;
    private double waterUsageRate;

    // Constructor, WaterFixture object creation with name
    public WaterFixture(String givenName, double givenWaterUsageRate) {
        setName(givenName);
        setWaterUsageRate(givenWaterUsageRate);
    }

    // Default Constructor, WaterFixture object creation with "Unknown"
    public WaterFixture() {
        name = "Unknown";
        waterUsageRate = 0.0;
    }

    // Object's method of getting water usage rate
    public double getWaterUsageRate() {
        return waterUsageRate;
    }

    // Object's method of setting water usage rate
    public void setWaterUsageRate(double givenWaterUsageRate) {
        if (givenWaterUsageRate <= 0) {
            throw new IllegalArgumentException("Water usage rate cannot be negative or zero");
        } else {
            waterUsageRate = givenWaterUsageRate;
        }
    }

    // Object's method of getting a name
    public String getName() {
        return name;
    }

    // Ensure valid names are entered
    public void setName(String enteredName) {
        if (enteredName == null || enteredName.isBlank()) {
            throw new IllegalArgumentException("Fixture name cannot be empty");
        } else {
            name = enteredName;
        }
    }

    // Water usage calculation
    public double calculateWaterUsage(double amount) {
        return waterUsageRate * amount;
    };

    // Whole number requirement for calculateWaterUsage method
    public abstract boolean requiresWholeNumber();

    // Saving tips
    public abstract String savingTips();

    // Get the unit of water usage
    public abstract String getUnit();

    // Get the unit of amount
    public abstract String getAmountLabel();
}