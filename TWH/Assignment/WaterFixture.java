package TWH.Assignment;

public abstract class WaterFixture {
    // Variable in WaterFixture
    private String name;
    private double waterUsage;

    // Constructor, WaterFixture object creation with name
    public WaterFixture(String givenName, double givenWaterUsage) {
        setName(givenName);
        setWaterUsage(givenWaterUsage);
    }

    // Default Constructor, WaterFixture object creation with "Unknown"
    public WaterFixture() {
        name = "Unknown";
        waterUsage = 0.0;
    }

    // Object's method of getting water usage
    public double getWaterUsage() {
        return waterUsage;
    }

    // Object's method of setting water usage
    public void setWaterUsage(double givenWaterUsage) {
        if (givenWaterUsage <= 0) {
            throw new IllegalArgumentException("Water usage cannot be negative or zero");
        } else {
            waterUsage = givenWaterUsage;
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
        return waterUsage * amount;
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